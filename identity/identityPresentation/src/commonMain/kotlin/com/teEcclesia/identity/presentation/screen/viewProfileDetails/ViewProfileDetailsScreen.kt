package com.teEcclesia.identity.presentation.screen.viewProfileDetails

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.createClipEntry
import com.teEcclesia.shared.domain.utils.formatWithEgyptCountryCode
import kotlinx.coroutines.launch
import com.teEcclesia.designsystem.components.dialog.ImageViewerDialog
import com.teEcclesia.designsystem.components.dialog.PdfViewerDialog
import com.teEcclesia.identity.domain.model.UserSummary
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.indicator.LinearProgressIndicator
import com.teEcclesia.designsystem.components.indicator.PullToRefresh
import com.teEcclesia.designsystem.components.navigation.BackHandler
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.identity.presentation.screen.reviewRequest.components.ReviewAndEditRequestShimmer
import com.teEcclesia.identity.presentation.screen.viewProfileDetails.components.ViewProfileDetailsStep1Content
import com.teEcclesia.identity.presentation.screen.viewProfileDetails.components.ViewProfileDetailsStep2Content
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.ic_arrow_back
import teecclesia.designsystem.generated.resources.profile_details
import teecclesia.designsystem.generated.resources.step_1_of_2
import teecclesia.designsystem.generated.resources.step_2_of_2

@Composable
fun ViewProfileDetailsScreen(
    userId: String? = null,
    viewModel: ViewProfileDetailsViewModel = koinViewModel(parameters = { parametersOf(userId) })
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ViewProfileDetailsContent(
        state = state,
        listener = viewModel
    )
}

@Composable
private fun ViewProfileDetailsContent(
    state: ViewProfileDetailsUiState,
    listener: ViewProfileDetailsInteractionListener
) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    val onCopyPhoneNumber: (String, Boolean) -> Unit = { phone, isMobile ->
        val textToCopy = if (isMobile) phone.formatWithEgyptCountryCode() else phone
        scope.launch {
            clipboard.setClipEntry(
                clipEntry = createClipEntry(
                    text = textToCopy,
                    label = "Phone Number"
                )
            )
        }
    }

    BackHandler(enabled = state.canGoPrevious) {
        listener.onPreviousStep()
    }

    ImageViewerDialog(
        isVisible = state.isImageViewerVisible,
        model = state.activeImageViewerModel ?: state.imageUrl,
        onDismiss = listener::onDismissImageViewer
    )

    PdfViewerDialog(
        isVisible = state.isPdfViewerVisible,
        pdf = state.activePdfBytes,
        isLoading = state.isPdfViewerLoading,
        isError = state.isPdfViewerError,
        onRetry = listener::onRetryPdfViewer,
        onDismiss = listener::onDismissPdfViewer
    )

    PullToRefresh(
        isRefreshing = state.isRefreshing,
        onRefresh = listener::onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Theme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            if (state.isLoading) {
                ReviewAndEditRequestShimmer()
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_arrow_back),
                        contentDescription = "Back",
                        tint = Theme.colorScheme.onBackground,
                        modifier = Modifier
                            .clickableNoRipple(onClick = listener::onClickBack)
                            .padding(end = 16.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(Res.string.profile_details),
                            style = Theme.typography.headlineMedium,
                            color = Theme.colorScheme.onBackground
                        )
                        Text(
                            text = if (state.currentStep == 1) {
                                stringResource(Res.string.step_1_of_2)
                            } else {
                                stringResource(Res.string.step_2_of_2)
                            },
                            style = Theme.typography.bodySmall,
                            color = Theme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { if (state.currentStep == 1) 0.5f else 1f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .padding(horizontal = 16.dp),
                    color = Theme.colorScheme.primary,
                    trackColor = Theme.colorScheme.surfaceContainerHighest
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    AnimatedContent(
                        targetState = state.currentStep,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "ProfileDetailsStepTransition"
                    ) { step ->
                        when (step) {
                            1 -> ViewProfileDetailsStep1Content(
                                state = state,
                                listener = listener,
                                onCopyPhoneNumber = onCopyPhoneNumber
                            )
                            2 -> ViewProfileDetailsStep2Content(
                                state = state,
                                listener = listener,
                                onCopyPhoneNumber = onCopyPhoneNumber
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
@PreviewLightDark
private fun ViewProfileDetailsScreenPreview() = Theme {
    val state = ViewProfileDetailsUiState(
        isLoading = false
    )
    val listener = object : ViewProfileDetailsInteractionListener {
        override fun onClickBack() {}
        override fun onNextStep() {}
        override fun onPreviousStep() {}
        override fun onRefresh() {}
        override fun onClickProfileImage() {}
        override fun onClickIdentityCertificate() {}
        override fun onClickOrdinationCertificate() {}
        override fun onDismissImageViewer() {}
        override fun onDismissPdfViewer() {}
        override fun onRetryPdfViewer() {}
        override fun onClickChild(child: UserSummary) {}
        override fun onClickPartner(partner: UserSummary) {}
    }
    ViewProfileDetailsContent(state = state, listener = listener)
}
