package com.teEcclesia.identity.presentation.screen.login.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.button.AppSegmentedControl
import com.teEcclesia.designsystem.components.checkbox.Checkbox
import com.teEcclesia.designsystem.components.text.MultiHighlightedClickableText
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.text.TextSegment
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.asString
import com.teEcclesia.identity.domain.util.AppLanguage
import com.teEcclesia.identity.domain.util.AppTheme
import com.teEcclesia.identity.presentation.screen.login.LoginInteractionListener
import com.teEcclesia.identity.presentation.screen.login.LoginScreenState
import com.teEcclesia.identity.presentation.screen.login.getName
import com.teEcclesia.shared.domain.utils.AppUrls
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.age_confirmation_checkbox_title
import teecclesia.designsystem.generated.resources.continue_text
import teecclesia.designsystem.generated.resources.download_kids_version_action
import teecclesia.designsystem.generated.resources.download_main_version_action
import teecclesia.designsystem.generated.resources.enable_notifications
import teecclesia.designsystem.generated.resources.over_13_download_adult_hint
import teecclesia.designsystem.generated.resources.select_language
import teecclesia.designsystem.generated.resources.select_theme
import teecclesia.designsystem.generated.resources.under_13_download_kids_hint

@Composable
fun OnboardingContent(
    state: LoginScreenState,
    interactionListener: LoginInteractionListener
) {
    val uriHandler = LocalUriHandler.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(Res.string.select_language),
            style = Theme.typography.titleMedium,
            color = Theme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )
        AppSegmentedControl(
            options = listOf(AppLanguage.ENGLISH, AppLanguage.ARABIC),
            selectedOption = state.selectedLanguage,
            onOptionSelected = interactionListener::onLanguageSelected,
            getName = { this.getName() },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(Res.string.select_theme),
            style = Theme.typography.titleMedium,
            color = Theme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )
        AppSegmentedControl(
            options = listOf(AppTheme.LIGHT, AppTheme.DARK),
            selectedOption = if (Theme.isDarkTheme) AppTheme.DARK else AppTheme.LIGHT,
            onOptionSelected = interactionListener::onThemeSelected,
            getName = { this.getName() },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        if (!state.isNotificationPermissionGranted) {
            AppButton(
                type = AppButtonType.Secondary,
                onClick = interactionListener::onEnableNotificationsClicked,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                text = stringResource(Res.string.enable_notifications),
                enableSecondaryBackgroundColor = Theme.colorScheme.error.copy(alpha = 0.12f)
            )
        }

        if (!state.isKidsVersion) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickableNoRipple {
                        interactionListener.onAgeConfirmationChange(!state.isAgeOver13Confirmed)
                    }
                    .padding(bottom = if (state.ageConfirmationError != null) 4.dp else 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Checkbox(
                    checked = state.isAgeOver13Confirmed,
                    onCheckedChange = interactionListener::onAgeConfirmationChange
                )
                Text(
                    text = stringResource(Res.string.age_confirmation_checkbox_title),
                    style = Theme.typography.bodyMedium,
                    color = Theme.colorScheme.onBackground
                )
            }

            if (state.ageConfirmationError != null) {
                Text(
                    text = state.ageConfirmationError.asString(),
                    style = Theme.typography.bodySmall,
                    color = Theme.colorScheme.error,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, bottom = 16.dp)
                )
            }
        }

        AppButton(
            type = AppButtonType.Primary,
            onClick = interactionListener::onContinueClicked,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            text = stringResource(Res.string.continue_text)
        )

        val hintText = if (state.isKidsVersion) {
            stringResource(Res.string.over_13_download_adult_hint)
        } else {
            stringResource(Res.string.under_13_download_kids_hint)
        }
        val linkActionText = if (state.isKidsVersion) {
            stringResource(Res.string.download_main_version_action)
        } else {
            stringResource(Res.string.download_kids_version_action)
        }
        val targetUrl = if (state.isKidsVersion) AppUrls.MAIN_APP else AppUrls.KIDS_APP

        if (targetUrl.isNotBlank()) {
            MultiHighlightedClickableText(
                segments = listOf(
                    TextSegment.Normal(hintText),
                    TextSegment.Highlighted(
                        text = linkActionText,
                        onClick = { uriHandler.openUri(targetUrl) }
                    )
                ),
                textStyle = Theme.typography.bodySmall,
                underlineHighlight = true,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            )
        }
    }
}

@Preview
@Composable
fun OnboardingContentPreview() = Theme {
    OnboardingContent(
        state = LoginScreenState(
            selectedLanguage = AppLanguage.ENGLISH,
            isNotificationPermissionGranted = false
        ),
        interactionListener = object : LoginInteractionListener {
            override fun onLoginClicked() {}
            override fun onSignUpClicked() {}
            override fun onForgotPasswordClicked() {}
            override fun onUsernameChange(newUsername: String) {}
            override fun onPasswordChange(newPassword: String) {}
            override fun onTogglePasswordVisibility() {}
            override fun onLanguageSelected(language: AppLanguage) {}
            override fun onThemeSelected(theme: AppTheme) {}
            override fun onContinueClicked() {}
            override fun onEnableNotificationsClicked() {}
            override fun onAgeConfirmationChange(isConfirmed: Boolean) {}
            override fun onBackPressed() {}
        }
    )
}


