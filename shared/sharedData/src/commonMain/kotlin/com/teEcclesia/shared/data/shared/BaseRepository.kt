package com.teEcclesia.shared.data.shared

import com.teEcclesia.shared.data.dataSource.remote.dto.ApiErrorStatus
import com.teEcclesia.shared.data.dataSource.remote.dto.ErrorResponse
import com.teEcclesia.shared.data.dataSource.remote.dto.ForceUpdateErrorResponse
import com.teEcclesia.shared.data.dataSource.remote.dto.IncompleteProfileResponse
import com.teEcclesia.shared.domain.exception.AccountDeletedException
import com.teEcclesia.shared.domain.exception.AccountPendingApprovalException
import com.teEcclesia.shared.domain.exception.EmailNotVerifiedException
import com.teEcclesia.shared.domain.exception.ForceUpdateException
import com.teEcclesia.shared.domain.exception.IncompleteProfileException
import com.teEcclesia.shared.domain.exception.InternetException
import com.teEcclesia.shared.domain.exception.InvalidCredentialsException
import com.teEcclesia.shared.domain.exception.InvalidRequestException
import com.teEcclesia.shared.domain.exception.NoNetworkException
import com.teEcclesia.shared.domain.exception.PaymentRequiredException
import com.teEcclesia.shared.domain.exception.PermissionDeniedException
import com.teEcclesia.shared.domain.exception.PhoneNotVerifiedException
import com.teEcclesia.shared.domain.exception.ServerErrorException
import com.teEcclesia.shared.domain.exception.TooManyRequestsException
import com.teEcclesia.shared.domain.exception.UnAuthorizedException
import com.teEcclesia.shared.domain.exception.UnknownErrorException
import com.teEcclesia.shared.domain.exception.UserIsBlockedException
import com.teEcclesia.shared.domain.exception.UsernameOrPhoneNumberAlreadyExistsException
import com.teEcclesia.shared.domain.manager.SessionManager
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

abstract class BaseRepository(val client: HttpClient) : KoinComponent {

    val sessionManager: SessionManager by inject()

    @Suppress("TooGenericExceptionCaught", "SwallowedException")
    suspend inline fun <reified T> tryToExecute(finally: () -> Unit = {}, method: HttpClient.() -> HttpResponse): T {
        try {
            return client.method().body()
        } catch (e: ResponseException) {
            val status = e.response.status
            val errorResponse = runCatching { e.response.body<ErrorResponse>() }.getOrNull()
            val serverMessage = errorResponse?.message?.takeIf { it.isNotBlank() }
            val path = e.response.call.request.url.encodedPath.removePrefix("/")
            if (status == HttpStatusCode.UpgradeRequired) {
                val forceUpdateBody = runCatching { e.response.body<ForceUpdateErrorResponse>() }.getOrNull()
                val updateMessage = forceUpdateBody?.message?.takeIf { it.isNotBlank() } ?: serverMessage
                sessionManager.onForceUpdateRequired(
                    minVersion = forceUpdateBody?.minVersion,
                    message = updateMessage
                )
                throw ForceUpdateException(
                    minVersion = forceUpdateBody?.minVersion,
                    message = updateMessage
                )
            }
            val isAuthEndpoint = path.startsWith("api/v1/identity/auth/login") ||
                    path.startsWith("api/v1/identity/auth/signup") ||
                    path.startsWith("api/v1/identity/auth/forgot-password") ||
                    path.startsWith("api/v1/identity/auth/verify-otp") ||
                    path.startsWith("api/v1/identity/auth/reset-password") ||
                    path.startsWith("api/v1/identity/auth/reactivate") ||
                    path.startsWith("api/v1/identity/auth/refresh")

            if (!isAuthEndpoint) {
                if (status == HttpStatusCode.Unauthorized) {
                    sessionManager.onSessionExpired(serverMessage)
                } else if (status == HttpStatusCode.Forbidden && errorResponse?.status == ApiErrorStatus.ACCOUNT_BLOCKED) {
                    sessionManager.onUserBlocked(serverMessage)
                }
            }

            throw when {
                status == HttpStatusCode.PreconditionRequired -> {
                    val body = runCatching { e.response.body<IncompleteProfileResponse>() }.getOrNull()
                    IncompleteProfileException(token = body?.token, refreshToken = body?.refreshToken, message = serverMessage)
                }
                status == HttpStatusCode.PreconditionFailed -> {
                    val body = runCatching { e.response.body<IncompleteProfileResponse>() }.getOrNull()
                    PhoneNotVerifiedException(token = body?.token, refreshToken = body?.refreshToken, message = serverMessage)
                }
                status == HttpStatusCode.Locked -> {
                    val body = runCatching { e.response.body<IncompleteProfileResponse>() }.getOrNull()
                    AccountPendingApprovalException(token = body?.token, refreshToken = body?.refreshToken, message = serverMessage)
                }
                status == HttpStatusCode.Gone -> AccountDeletedException(serverMessage)
                status == HttpStatusCode.UnprocessableEntity -> EmailNotVerifiedException(message = serverMessage)
                status == HttpStatusCode.PaymentRequired -> PaymentRequiredException(message = serverMessage)
                status == HttpStatusCode.Unauthorized -> UnAuthorizedException(message = serverMessage)
                status == HttpStatusCode.NotFound -> InvalidCredentialsException(message = serverMessage)
                status == HttpStatusCode.Forbidden -> {
                    if (errorResponse?.status == ApiErrorStatus.ACCOUNT_BLOCKED) {
                        UserIsBlockedException(message = serverMessage)
                    } else {
                        PermissionDeniedException(message = serverMessage)
                    }
                }
                status == HttpStatusCode.TooManyRequests -> TooManyRequestsException(message = serverMessage)
                status == HttpStatusCode.Conflict -> UsernameOrPhoneNumberAlreadyExistsException(message = serverMessage)
                status == HttpStatusCode.BadRequest -> InvalidRequestException(serverMessage)
                status.value in 400..499 -> InvalidRequestException(serverMessage)
                status.value in 500..599 -> ServerErrorException(serverMessage)
                else -> UnknownErrorException(serverMessage ?: "خطأ غير معروف")
            }

        } catch (e: InternetException.NoInternetException) {
            throw e
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            when (e) {
                is UnresolvedAddressException,
                is HttpRequestTimeoutException,
                is IOException -> throw NoNetworkException(null)
                else -> throw UnknownErrorException(e.message.toString())
            }
        } finally {
            finally()
        }
    }
}

val HttpStatusCode.Companion.PreconditionRequired
    get() = HttpStatusCode(428, "Precondition Required")

val HttpStatusCode.Companion.Locked
    get() = HttpStatusCode(423, "Locked")
