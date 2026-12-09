package com.teEcclesia.identity.presentation.screen.reviewRequest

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
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.createClipEntry
import com.teEcclesia.shared.domain.utils.formatWithEgyptCountryCode
import kotlinx.coroutines.launch
import com.teEcclesia.designsystem.components.dialog.ImageViewerDialog
import com.teEcclesia.designsystem.components.dialog.PdfViewerDialog
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.indicator.LinearProgressIndicator
import com.teEcclesia.designsystem.components.indicator.PullToRefresh
import com.teEcclesia.designsystem.components.navigation.BackHandler
import com.teEcclesia.designsystem.components.scanner.DocumentScannerLauncher
import com.teEcclesia.designsystem.components.scanner.QrScannerBottomSheet
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.Preview
import com.teEcclesia.identity.domain.model.Priest
import com.teEcclesia.identity.domain.model.ShamamsaStudyStatus
import com.teEcclesia.identity.domain.model.UserSummary
import com.teEcclesia.identity.presentation.screen.register.UploadTarget
import com.teEcclesia.identity.presentation.screen.register.components.FilePickOption
import com.teEcclesia.identity.presentation.screen.register.components.FilePickerBottomSheet
import com.teEcclesia.identity.presentation.screen.reviewRequest.components.ReviewAndEditRequestShimmer
import com.teEcclesia.identity.presentation.screen.reviewRequest.components.ReviewStep1Content
import com.teEcclesia.identity.presentation.screen.reviewRequest.components.ReviewStep2Content
import com.teEcclesia.identity.domain.model.DeaconsSchoolStatus
import com.teEcclesia.shared.domain.model.SafeByteArray
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.shared.domain.model.UserRole
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.add_new_user
import teecclesia.designsystem.generated.resources.ic_arrow_back
import teecclesia.designsystem.generated.resources.review_and_edit_request
import teecclesia.designsystem.generated.resources.step_1_of_2
import teecclesia.designsystem.generated.resources.step_2_of_2

@Composable
fun ReviewAndEditRequestScreen(
    userId: String? = null,
    isFromSearch: Boolean = false,
    viewModel: ReviewAndEditRequestViewModel = koinViewModel(parameters = { parametersOf(userId, isFromSearch) })
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ReviewAndEditRequestContent(
        state = state,
        listener = viewModel
    )
}

@Composable
private fun ReviewAndEditRequestContent(
    state: ReviewAndEditRequestUiState,
    listener: ReviewAndEditRequestInteractionListener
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

    DocumentScannerLauncher(
        shouldOpen = state.shouldOpenDocumentScanner,
        onScannerOpened = listener::onDocumentScannerOpened,
        onResult = listener::onDocumentScanned
    )

    FilePickerBottomSheet(
        isVisible = state.isUploadBottomSheetVisible,
        target = state.activeUploadTarget,
        canViewPhoto = state.activeUploadTarget == UploadTarget.PROFILE_PHOTO && (state.imageBytes != null || !state.imageUrl.isNullOrBlank()),
        onDismiss = listener::onDismissUploadBottomSheet,
        onOptionSelected = listener::onFileOptionPicked
    )

    ImageViewerDialog(
        isVisible = state.isImageViewerVisible,
        model = state.activeImageViewerModel ?: state.imageBytes ?: state.imageUrl,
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

    QrScannerBottomSheet(
        isVisible = state.isQrScannerVisible,
        onDismissRequest = listener::onDismissQrScanner,
        onQrCodeScanned = listener::onQrCodeScanned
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
                            .clickableNoRipple(onClick = listener::onPreviousStep)
                            .padding(end = 16.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (state.userId.isNotBlank()) stringResource(Res.string.review_and_edit_request) else stringResource(Res.string.add_new_user),
                            style = Theme.typography.headlineMedium,
                            color = Theme.colorScheme.onBackground
                        )
                        Text(
                            text = if (state.currentStep == 1) stringResource(Res.string.step_1_of_2) else stringResource(Res.string.step_2_of_2),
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
                    label = "StepTransition"
                ) { step ->
                    when (step) {
                        1 -> ReviewStep1Content(
                            state = state,
                            listener = listener,
                            onFileClickIdentityCertificate = listener::onClickIdentityCertificate,
                            onCopyPhoneNumber = onCopyPhoneNumber
                        )
                        2 -> ReviewStep2Content(
                            state = state,
                            listener = listener,
                            onFileClickOrdinationCertificate = listener::onClickOrdinationCertificate,
                            onCopyPhoneNumber = onCopyPhoneNumber
                        )
                    }
                }
                }
            }
        }
    }
}


@PreviewLightDark
@Composable
private fun ReviewAndEditRequestScreenPreview() {
    val state = ReviewAndEditRequestUiState(
        userId = "123",
        isLoading = false
    )
    val listener = object : ReviewAndEditRequestInteractionListener {
        override fun onClickBack() {}
        override fun onNextStep() {}
        override fun onPreviousStep() {}
        override fun onStepClicked(step: Int) {}
        override fun onApproveRequest() {}
        override fun onRejectRequest(reason: String) {}
        override fun onToggleRejectDialog(isVisible: Boolean) {}
        override fun onRefresh() {}
        override fun onClickViewAttendanceHistory() {}
        override fun onDocumentScannerOpened() {}
        override fun onDocumentScanned(bytes: ByteArray?) {}
        override fun onClickUpload(target: UploadTarget) {}
        override fun onDismissUploadBottomSheet() {}
        override fun onDismissImageViewer() {}
        override fun onDismissPdfViewer() {}
        override fun onRetryPdfViewer() {}
        override fun onClickOrdinationCertificate() {}
        override fun onClickIdentityCertificate() {}

        override fun onCodeChanged(value: String) {}
        override fun onFirstNameChanged(value: String) {}
        override fun onSecondNameChanged(value: String) {}
        override fun onThirdNameChanged(value: String) {}
        override fun onLastNameChanged(value: String) {}
        override fun onDisplayNameChanged(value: String) {}
        override fun onNationalIdChanged(value: String) {}
        override fun onJobChanged(value: String) {}
        override fun onIsFromAnotherChurchChanged(value: Boolean) {}
        override fun onConfessionPriestIdChanged(value: String?) {}
        override fun onConfessionPriestNameChanged(value: String) {}
        override fun onConfessionPriestChurchChanged(value: String) {}
        override fun onConfessionPriestPhoneChanged(value: String) {}
        override fun onPhoneChanged(value: String) {}
        override fun onHomePhoneChanged(value: String) {}
        override fun onEmailChanged(email: String) {}
        override fun onPasswordChanged(password: String) {}
        override fun onTogglePasswordVisibility() {}
        override fun onBuildingNoChanged(value: String) {}
        override fun onStreetChanged(value: String) {}
        override fun onStreetBranchChanged(value: String) {}
        override fun onAreaChanged(value: String) {}
        override fun onFloorChanged(value: String) {}
        override fun onApartmentChanged(value: String) {}
        override fun onSpecialMarkChanged(value: String) {}
        override fun onSelectArea(area: String) {}
        override fun onToggleAreaSheet(visible: Boolean) {}
        override fun onSelectConfessionPriest(priest: Priest?) {}
        override fun onSelectFromAnotherChurch() {}
        override fun onTogglePriestSheet(visible: Boolean) {}
        override fun onLoadNextPriests() {}
        override fun onFileOptionPicked(option: FilePickOption) {}

        override fun onSelectImageBytes(
            target: UploadTarget?,
            bytes: SafeByteArray?,
            fileName: String?
        ) {
        }

        override fun onRoleSelected(role: UserRole) {}
        override fun onToggleRoleSheet(visible: Boolean) {}
        override fun onShamamsaStatusSelected(status: ShamamsaStudyStatus) {}
        override fun onToggleOrdained(ordained: Boolean) {}
        override fun onSelectRank(rank: LookupResponse) {}
        override fun onToggleRankSheet(visible: Boolean) {}
        override fun onToggleOrdainedInThisChurch(inThisChurch: Boolean) {}
        override fun onOrdinationYearChange(value: String) {}
        override fun onBishopNameChange(value: String) {}
        override fun onOrdinationPlaceChange(value: String) {}
        override fun onSelectEducationalStage(stage: LookupResponse) {}
        override fun onToggleStageSheet(visible: Boolean) {}
        override fun onSelectEducationalYear(year: LookupResponse) {}
        override fun onToggleYearSheet(visible: Boolean) {}
        override fun onToggleFatherDeceased(deceased: Boolean) {}
        override fun onFatherPhoneChange(value: String) {}
        override fun onFatherWhatsappChange(value: String) {}
        override fun onToggleFatherWhatsappSameAsPhone(isSame: Boolean) {}
        override fun onToggleMotherDeceased(deceased: Boolean) {}
        override fun onMotherPhoneChange(value: String) {}
        override fun onMotherWhatsappChange(value: String) {}
        override fun onToggleMotherWhatsappSameAsPhone(isSame: Boolean) {}

        override fun onToggleServantStageSelection(stage: LookupResponse) {}
        override fun onToggleServantStageSheet(visible: Boolean) {}
        override fun onToggleServantYearSelection(year: LookupResponse) {}
        override fun onToggleServantYearSheet(visible: Boolean) {}
        override fun onToggleCanApproveNewRequests(canApprove: Boolean) {}
        override fun onToggleCanManageExams(canManage: Boolean) {}
        override fun onToggleCanManageAllExamLevels(allLevels: Boolean) {}
        override fun onToggleExamLevelSelection(level: LookupResponse) {}
        override fun onToggleExamLevelsSheet(visible: Boolean) {}
        override fun onToggleResponsibleStageSelection(stage: LookupResponse) {}
        override fun onToggleResponsibleStageSheet(visible: Boolean) {}
        override fun onToggleResponsibleYearSelection(year: LookupResponse) {}
        override fun onToggleResponsibleYearSheet(visible: Boolean) {}

        override fun onPartnerQueryChange(query: String) {}
        override fun onSearchPartner() {}
        override fun onRemovePartner() {}
        override fun onChildQueryChange(query: String) {}
        override fun onSearchChild() {}
        override fun onRemoveChild(child: UserSummary) {}
        override fun onToggleAlsoParent(enabled: Boolean) {}
        override fun onClickScanPartnerQr() {}
        override fun onClickScanChildQr() {}
        override fun onDismissQrScanner() {}
        override fun onQrCodeScanned(code: String) {}

        override fun onToggleEducationalStageSelection(stage: LookupResponse) {}
        override fun onToggleStagesSheet(visible: Boolean) {}
        override fun onLoadNextEducationalStages() {}
        override fun onRetryLoadEducationalStages() {}
        override fun onLoadNextRanks() {}
        override fun onRetryLoadRanks() {}
        override fun onRetryLoadPriests() {}
        override fun onRetryLoadAreas() {}

        override fun onNotesChanged(value: String) {}
        override fun onToggleEnrolledInDeaconSchool(enrolled: Boolean) {}
        override fun onToggleDeaconSchoolPaid(isPaid: Boolean) {}
        override fun onDeaconSchoolPaidAmountChange(amount: String) {}
        override fun onDeaconSchoolStatusSelected(status: DeaconsSchoolStatus) {}
        override fun onToggleDeaconSchoolStatusSheet(visible: Boolean) {}
        override fun onSelectDeaconsSchoolLevel(level: LookupResponse) {}
        override fun onClearDeaconsSchoolLevel() {}
        override fun onToggleDeaconsSchoolLevelSheet(visible: Boolean) {}
        override fun onDeaconsLevelsSearchQueryChanged(query: String) {}
        override fun onLoadNextDeaconsLevels() {}
        override fun onRetryLoadDeaconsLevels() {}
        override fun onSelectDeaconsSchoolYear(year: LookupResponse) {}
        override fun onClearDeaconsSchoolYear() {}
        override fun onToggleDeaconsSchoolYearSheet(visible: Boolean) {}
        override fun onDeaconsYearsSearchQueryChanged(query: String) {}
        override fun onLoadNextDeaconsYears() {}
        override fun onRetryLoadDeaconsYears() {}
        override fun onIncrementDeaconsYearsCounter() {}
        override fun onDecrementDeaconsYearsCounter() {}
        override fun onClickChild(child: UserSummary) {}
        override fun onClickPartner(partner: UserSummary) {}
    }

    Preview(darkTheme = Theme.isDarkTheme) {
        ReviewAndEditRequestContent(
            state = state,
            listener = listener
        )
    }
}
