package com.teEcclesia.identity.presentation.screen.viewProfileDetails

import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.identity.api.ViewProfileDetailsRoute
import com.teEcclesia.identity.domain.model.ProfileResponse
import com.teEcclesia.identity.domain.model.UserSummary
import com.teEcclesia.identity.domain.repository.ProfileRepository
import com.teEcclesia.shared.domain.config.AppFlavorConfig
import com.teEcclesia.shared.domain.model.toSafeByteArray
import com.teEcclesia.shared.domain.utils.removeEgyptCountryCode
import kotlinx.coroutines.Job
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_load_request

class ViewProfileDetailsViewModel(
    private val userId: String? = null,
    private val profileRepository: ProfileRepository,
    private val appFlavorConfig: AppFlavorConfig
) : BaseViewModel<ViewProfileDetailsUiState>(
    ViewProfileDetailsUiState(
        userId = userId ?: "",
        isIdentityDocumentUploadEnabled = appFlavorConfig.isIdentityDocumentUploadEnabled
    )
),
    ViewProfileDetailsInteractionListener {

    private var downloadPdfJob: Job? = null
    private var lastClickedPdfUrl: String? = null

    init {
        loadDetails()
    }

    private fun loadDetails() {
        updateState { it.copy(isLoading = !it.isRefreshing) }
        tryToCall(
            block = {
                if (userId.isNullOrBlank()) {
                    profileRepository.getRegistrationProfile()
                } else {
                    profileRepository.getUserProfile(userId)
                }
            },
            onSuccess = { profile ->
                mapProfileToState(profile)
            },
            onError = { throwable ->
                updateState { it.copy(isLoading = false, isRefreshing = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_request),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    private fun mapProfileToState(profile: ProfileResponse) {
        val cleanedPhone = profile.phone.removeEgyptCountryCode()
        val cleanedExternalPriestPhone = profile.externalConfessionPhone.removeEgyptCountryCode()
        val preloadedFatherPhone = profile.makhdoomProfile?.fatherPhone?.removeEgyptCountryCode() ?: ""
        val preloadedFatherWhatsapp = profile.makhdoomProfile?.fatherWhatsapp?.removeEgyptCountryCode() ?: ""
        val preloadedMotherPhone = profile.makhdoomProfile?.motherPhone?.removeEgyptCountryCode() ?: ""
        val preloadedMotherWhatsapp = profile.makhdoomProfile?.motherWhatsapp?.removeEgyptCountryCode() ?: ""

        updateState {
            it.copy(
                isLoading = false,
                isRefreshing = false,
                imageUrl = profile.imageUrl,
                userCode = profile.code,
                firstName = profile.firstName,
                secondName = profile.secondName,
                thirdName = profile.thirdName,
                lastName = profile.lastName,
                displayName = profile.displayName,
                nationalId = profile.nationalId,
                job = profile.job,
                phone = cleanedPhone,
                homePhone = profile.homePhone.removePrefix("02"),
                email = profile.email,
                isFromAnotherChurch = profile.confessionPriest == null && profile.externalConfessionPriestName.isNotBlank(),
                confessionPriestName = profile.confessionPriest?.name ?: profile.externalConfessionPriestName,
                confessionPriestChurch = profile.externalConfessionChurch,
                confessionPriestPhone = cleanedExternalPriestPhone,
                buildingNo = profile.buildingNo,
                street = profile.street,
                streetBranch = profile.streetBranch,
                area = profile.area,
                floor = profile.floor,
                apartment = profile.apartment,
                specialMark = profile.specialMark,
                identityDocumentFileName = profile.identityDocumentImageUrl,
                selectedRole = profile.role,

                // Makhdoom
                studentEducationalStageName = profile.makhdoomProfile?.educationalStage?.name ?: "",
                studentEducationalYearName = profile.makhdoomProfile?.educationalYear?.name ?: "",
                shamamsaStatus = profile.makhdoomProfile?.shamamsaStudyStatus ?: it.shamamsaStatus,
                fatherPhone = preloadedFatherPhone,
                fatherWhatsapp = preloadedFatherWhatsapp,
                isFatherDeceased = profile.makhdoomProfile?.isFatherDeceased ?: false,
                motherPhone = preloadedMotherPhone,
                motherWhatsapp = preloadedMotherWhatsapp,
                isMotherDeceased = profile.makhdoomProfile?.isMotherDeceased ?: false,

                // Khadem
                servantEducationalStageName = profile.khademProfile?.educationalStage?.name ?: "",
                servantEducationalYearName = profile.khademProfile?.educationalYear?.name ?: "",
                canApproveNewRequests = profile.khademProfile?.canApproveRequests ?: false,
                responsibleStagesNames = profile.khademProfile?.responsibleStages?.map { stage -> stage.name } ?: emptyList(),
                responsibleYearsNames = profile.khademProfile?.responsibleYears?.map { year -> year.name } ?: emptyList(),

                // Parent
                selectedPartner = profile.parentProfile?.partner,
                selectedChildren = profile.parentProfile?.children ?: emptyList(),
                isAlsoParent = (profile.role == com.teEcclesia.shared.domain.model.UserRole.KHADEM || profile.role == com.teEcclesia.shared.domain.model.UserRole.KAHEN) && profile.parentProfile != null,

                // Kahen
                kahenEducationalStagesNames = profile.kahenProfile?.educationalStages?.map { stage -> stage.name } ?: emptyList(),

                // Ordination
                isOrdained = profile.ordinationProfile != null,
                ordinationRankName = profile.ordinationProfile?.rank?.name ?: "",
                ordinationYear = profile.ordinationProfile?.ordinationYear?.toString() ?: "",
                bishopName = profile.ordinationProfile?.bishopName ?: "",
                ordinationPlace = profile.ordinationProfile?.ordinationPlace ?: "",
                ordinationCertificateFileName = profile.ordinationProfile?.certificateImageUrl,

                // Deacon School
                isEnrolledInDeaconSchool = profile.deaconsSchoolRecord?.enrolled ?: false,
                isDeaconSchoolPaid = profile.deaconsSchoolRecord?.paid ?: false,
                deaconSchoolPaidAmount = profile.deaconsSchoolRecord?.paidAmount?.toString() ?: "",
                deaconSchoolStatus = profile.deaconsSchoolRecord?.status,
                deaconsSchoolLevelName = profile.deaconsSchoolLevel?.name.orEmpty(),
                deaconsSchoolYearName = profile.deaconsSchoolYear?.name.orEmpty(),
                deaconsYearsCounter = profile.deaconsYearsCounter
            )
        }
    }

    override fun onClickBack() {
        if (state.value.canGoPrevious) {
            onPreviousStep()
        } else {
            popBackStack()
        }
    }

    override fun onNextStep() {
        updateState { current ->
            if (current.currentStep < current.totalSteps) {
                current.copy(currentStep = current.currentStep + 1)
            } else {
                current
            }
        }
    }

    override fun onPreviousStep() {
        updateState { current ->
            if (current.currentStep > 1) {
                current.copy(currentStep = current.currentStep - 1)
            } else {
                current
            }
        }
    }

    override fun onRefresh() {
        updateState { it.copy(isRefreshing = true) }
        loadDetails()
    }

    override fun onClickProfileImage() {
        val image = state.value.imageUrl
        if (!image.isNullOrBlank()) {
            updateState { it.copy(isImageViewerVisible = true, activeImageViewerModel = image) }
        }
    }

    override fun onClickIdentityCertificate() {
        val fileName = state.value.identityDocumentFileName
        val bytes = state.value.identityDocumentBytes
        val isPdf = fileName?.endsWith(".pdf", ignoreCase = true) == true
        if (bytes != null) {
            if (isPdf) {
                updateState {
                    it.copy(
                        isPdfViewerVisible = true,
                        isPdfViewerLoading = false,
                        isPdfViewerError = false,
                        activePdfBytes = bytes
                    )
                }
            } else {
                updateState { it.copy(isImageViewerVisible = true, activeImageViewerModel = bytes) }
            }
        } else if (!fileName.isNullOrBlank()) {
            if (isPdf) {
                lastClickedPdfUrl = fileName
                downloadPdf(fileName)
            } else {
                updateState { it.copy(isImageViewerVisible = true, activeImageViewerModel = fileName) }
            }
        }
    }

    override fun onClickOrdinationCertificate() {
        val fileName = state.value.ordinationCertificateFileName
        val bytes = state.value.ordinationCertificateBytes
        val isPdf = fileName?.endsWith(".pdf", ignoreCase = true) == true
        if (bytes != null) {
            if (isPdf) {
                updateState {
                    it.copy(
                        isPdfViewerVisible = true,
                        isPdfViewerLoading = false,
                        isPdfViewerError = false,
                        activePdfBytes = bytes
                    )
                }
            } else {
                updateState { it.copy(isImageViewerVisible = true, activeImageViewerModel = bytes) }
            }
        } else if (!fileName.isNullOrBlank()) {
            if (isPdf) {
                lastClickedPdfUrl = fileName
                downloadPdf(fileName)
            } else {
                updateState { it.copy(isImageViewerVisible = true, activeImageViewerModel = fileName) }
            }
        }
    }

    private fun downloadPdf(url: String) {
        downloadPdfJob?.cancel()
        downloadPdfJob = tryToCall(
            onStart = {
                updateState {
                    it.copy(
                        isPdfViewerVisible = true,
                        isPdfViewerLoading = true,
                        isPdfViewerError = false,
                        activePdfBytes = null
                    )
                }
            },
            block = { profileRepository.downloadFile(url) },
            onSuccess = { downloadedBytes ->
                val safeBytes = downloadedBytes.toSafeByteArray()
                updateState {
                    it.copy(
                        isPdfViewerVisible = true,
                        isPdfViewerLoading = false,
                        isPdfViewerError = false,
                        activePdfBytes = safeBytes
                    )
                }
            },
            onError = {
                updateState {
                    it.copy(
                        isPdfViewerVisible = true,
                        isPdfViewerLoading = false,
                        isPdfViewerError = true,
                        activePdfBytes = null
                    )
                }
            }
        )
    }

    override fun onDismissImageViewer() {
        updateState { it.copy(isImageViewerVisible = false, activeImageViewerModel = null) }
    }

    override fun onDismissPdfViewer() {
        downloadPdfJob?.cancel()
        updateState {
            it.copy(
                isPdfViewerVisible = false,
                isPdfViewerLoading = false,
                isPdfViewerError = false,
                activePdfBytes = null
            )
        }
    }

    override fun onRetryPdfViewer() {
        lastClickedPdfUrl?.let { downloadPdf(it) }
    }

    override fun onClickChild(child: UserSummary) {
        if (child.id.isNotBlank()) {
            navigate(ViewProfileDetailsRoute(userId = child.id))
        }
    }

    override fun onClickPartner(partner: UserSummary) {
        if (partner.id.isNotBlank()) {
            navigate(ViewProfileDetailsRoute(userId = partner.id))
        }
    }
}
