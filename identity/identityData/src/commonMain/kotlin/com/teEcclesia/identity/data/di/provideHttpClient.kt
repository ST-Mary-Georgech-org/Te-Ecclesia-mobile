package com.teEcclesia.identity.data.di

import com.teEcclesia.identity.data.repository.AuthenticationRepositoryImpl.Companion.LOGIN_ENDPOINT
import com.teEcclesia.identity.data.repository.AuthenticationRepositoryImpl.Companion.REFRESH_ENDPOINT
import com.teEcclesia.identity.data.repository.RegisterRepositoryImpl.Companion.REGISTER
import com.teEcclesia.identity.data.repository.ResetPasswordRepositoryImpl.Companion.RESET_PASSWORD
import com.teEcclesia.identity.data.repository.ResetPasswordRepositoryImpl.Companion.RESET_PASSWORD_REQUEST_OTP
import com.teEcclesia.identity.data.repository.ResetPasswordRepositoryImpl.Companion.RESET_PASSWORD_VERIFY_OTP
import com.teEcclesia.identity.domain.repository.SettingsRepository
import com.teEcclesia.identity.domain.service.AuthorizationService
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.accept
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.http.encodedPath
import io.ktor.serialization.kotlinx.json.json
import com.teEcclesia.shared.domain.exception.ForceUpdateException
import com.teEcclesia.shared.domain.exception.UnAuthorizedException
import com.teEcclesia.shared.domain.exception.UserIsBlockedException
import kotlinx.serialization.json.Json

internal fun provideHttpClient(
    baseUrl: String,
    authorizationService: suspend () -> AuthorizationService,
    settingsRepository: () -> SettingsRepository,
    appVersion: String,
    isKidsVersion: Boolean,
    isDebug: Boolean = false
): HttpClient {

    val prettyJson = Json {
        prettyPrint = true
        isLenient = true
    }

    return createHttpClient {
        expectSuccess = true

        defaultRequest {
            url(baseUrl)
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            header("X-App-Version", appVersion)
            header("X-App-Type", if (isKidsVersion) "KIDS" else "ADULTS")
        }

        install(languageThemeInterceptor(settingsRepository))

        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    prettyPrint = true
                    isLenient = true
                }
            )
        }

        if (isDebug) {
            install(Logging) {
                level = LogLevel.ALL
                logger = object : Logger {
                    override fun log(message: String) {
                        // Find where the JSON structural markers actually begin and end
                        val firstBrace = message.indexOfAny(charArrayOf('{', '['))
                        val lastBrace = message.lastIndexOfAny(charArrayOf('}', ']'))

                        val formattedMessage = if (firstBrace != -1 && lastBrace != -1 && lastBrace > firstBrace) {
                            try {
                                // Extract only the raw JSON payload hidden inside the message strings
                                val rawJson = message.substring(firstBrace, lastBrace + 1)

                                // Parse and format it cleanly
                                val jsonElement = prettyJson.parseToJsonElement(rawJson)
                                val prettyJsonString = prettyJson.encodeToString(jsonElement)

                                // Re-assemble the log message, swapping out the flat line for the beautiful block
                                message.substring(0, firstBrace) + prettyJsonString + message.substring(lastBrace + 1)
                            } catch (_: Exception) {
                                message // Fallback to raw text if it wasn't valid JSON after all
                            }
                        } else {
                            message // Standard headers/URLs flow right through untouched
                        }

                        println("Identity Client:\n$formattedMessage")
                    }
                }
            }
        }

        install(Auth) {
            bearer {
                loadTokens {
                    BearerTokens(
                        accessToken = authorizationService().getAccessToken(),
                        refreshToken = authorizationService().getRefreshToken(),
                    )
                }
                refreshTokens {
                    val currentRefreshToken = authorizationService().getRefreshToken()
                    if (currentRefreshToken.isBlank()) {
                        return@refreshTokens null
                    }

                    return@refreshTokens try {
                        val newAccessToken = if (authorizationService().isRegistrationPending()) {
                            authorizationService().getNewRegistrationToken()
                        } else {
                            authorizationService().getNewAccessToken()
                        }
                        val newRefreshToken = authorizationService().getRefreshToken()
                        BearerTokens(
                            accessToken = newAccessToken,
                            refreshToken = newRefreshToken.ifBlank { currentRefreshToken },
                        )
                    } catch (_: UnAuthorizedException) {
                        null
                    } catch (_: UserIsBlockedException) {
                        null
                    } catch (_: ForceUpdateException) {
                        null
                    }
                }
                sendWithoutRequest { request ->
                    val path = request.url.encodedPath.removePrefix("/")
                    path !in whiteListEndPoints
                }
            }
        }
        install(HttpTimeout) {
            connectTimeoutMillis = NETWORK_TIMEOUT_MS
            requestTimeoutMillis = NETWORK_TIMEOUT_MS
            socketTimeoutMillis = NETWORK_TIMEOUT_MS
        }
        install(HttpRequestRetry) {
            maxRetries = 2
            retryOnExceptionIf(maxRetries = 2) { request, cause ->
                shouldRetryRequest(request, cause)
            }
            exponentialDelay()
        }
    }
}

internal fun provideCoilClient(): HttpClient {
    return createHttpClient {
        install(HttpTimeout) {
            connectTimeoutMillis = NETWORK_TIMEOUT_MS
            requestTimeoutMillis = NETWORK_TIMEOUT_MS
            socketTimeoutMillis = NETWORK_TIMEOUT_MS
        }
        install(HttpRequestRetry) {
            maxRetries = 2
            retryOnExceptionIf(maxRetries = 2) { request, cause ->
                shouldRetryRequest(request, cause)
            }
            exponentialDelay()
        }
    }
}

private fun shouldRetryRequest(request: HttpRequestBuilder, cause: Throwable): Boolean {
    val isForceUpdate = (cause is ResponseException && cause.response.status.value == 426) ||
        cause is ForceUpdateException
    return !isForceUpdate && request.method in listOf(HttpMethod.Get, HttpMethod.Head, HttpMethod.Options)
}

const val NETWORK_TIMEOUT_MS = 30_000L
private val whiteListEndPoints = listOf(
    LOGIN_ENDPOINT,
    REFRESH_ENDPOINT,
    RESET_PASSWORD_REQUEST_OTP,
    RESET_PASSWORD_VERIFY_OTP,
    RESET_PASSWORD,
    REGISTER
)
