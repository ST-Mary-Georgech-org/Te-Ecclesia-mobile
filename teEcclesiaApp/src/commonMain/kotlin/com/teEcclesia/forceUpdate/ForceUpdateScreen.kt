package com.teEcclesia.forceUpdate

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.force_update_action
import teecclesia.designsystem.generated.resources.force_update_current_version
import teecclesia.designsystem.generated.resources.force_update_description
import teecclesia.designsystem.generated.resources.force_update_required_version
import teecclesia.designsystem.generated.resources.force_update_title
import teecclesia.designsystem.generated.resources.logo

@Composable
fun ForceUpdateScreen(
    minVersion: String?,
    viewModel: ForceUpdateViewModel = koinViewModel(
        parameters = { parametersOf(minVersion) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current

    ForceUpdateContent(
        state = state,
        listener = object : ForceUpdateInteractionListener {
            override fun onClickUpdate() {
                if (state.storeUrl.isNotBlank()) {
                    runCatching { uriHandler.openUri(state.storeUrl) }
                }
            }
        }
    )
}

@Composable
private fun ForceUpdateContent(
    state: ForceUpdateUiState,
    listener: ForceUpdateInteractionListener
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(112.dp)
                .clip(CircleShape)
                .background(Theme.colorScheme.primary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(Res.drawable.logo),
                contentDescription = null,
                modifier = Modifier.size(72.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(Res.string.force_update_title),
            style = Theme.typography.headlineSmall,
            color = Theme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(Res.string.force_update_description),
            style = Theme.typography.bodyMedium,
            color = Theme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Theme.colorScheme.surfaceVariant)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(Res.string.force_update_current_version, state.currentVersion),
                style = Theme.typography.bodyMedium,
                color = Theme.colorScheme.onSurfaceVariant
            )

            val minVersion = state.minVersion
            if (!minVersion.isNullOrBlank()) {
                Text(
                    text = stringResource(Res.string.force_update_required_version, minVersion),
                    style = Theme.typography.titleSmall,
                    color = Theme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        AppButton(
            type = AppButtonType.Primary,
            text = stringResource(Res.string.force_update_action),
            onClick = listener::onClickUpdate,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview
@Composable
private fun ForceUpdateScreenPreview() {
    Theme {
        ForceUpdateContent(
            state = ForceUpdateUiState(
                currentVersion = "1.4.30",
                minVersion = "1.4.31",
                storeUrl = "https://play.google.com/store/apps/details?id=com.teEcclesia"
            ),
            listener = object : ForceUpdateInteractionListener {
                override fun onClickUpdate() = Unit
            }
        )
    }
}
