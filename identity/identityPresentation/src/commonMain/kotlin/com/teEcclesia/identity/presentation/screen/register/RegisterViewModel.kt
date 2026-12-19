package com.teEcclesia.identity.presentation.screen.register

import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.identity.api.ForgotPasswordRoute
import com.teEcclesia.identity.api.LoginRoute
import com.teEcclesia.identity.api.PendingApprovalRoute
import com.teEcclesia.identity.api.ProfileRoute
import com.teEcclesia.shared.domain.exception.AccountDeletedException
import com.teEcclesia.identity.domain.model.CompleteProfileRequest
import com.teEcclesia.identity.domain.model.KahenProfileRequest
import com.teEcclesia.identity.domain.model.KhademProfileRequest
import com.teEcclesia.identity.domain.model.MakhdoomProfileRequest
import com.teEcclesia.identity.domain.model.OrdinationProfileRequest
import com.teEcclesia.identity.domain.model.ParentProfileRequest
import com.teEcclesia.identity.domain.model.Priest
import com.teEcclesia.identity.domain.model.RegisterRequest
import com.teEcclesia.identity.domain.model.ShamamsaStudyStatus
import com.teEcclesia.shared.domain.model.UserRole
import com.teEcclesia.shared.domain.model.SafeByteArray
import com.teEcclesia.shared.domain.model.toSafeByteArray
import com.teEcclesia.shared.domain.utils.removeEgyptCountryCode
import com.teEcclesia.identity.domain.model.UserStatus
import com.teEcclesia.identity.domain.model.UserSummary
import com.teEcclesia.identity.domain.repository.AuthenticationRepository
import com.teEcclesia.identity.domain.repository.ProfileRepository
import com.teEcclesia.identity.domain.repository.RegisterRepository
import com.teEcclesia.identity.domain.service.AuthorizationService
import com.teEcclesia.identity.presentation.shared.model.FamilyScanTarget
import com.teEcclesia.identity.presentation.screen.register.components.FilePickOption
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.identity.presentation.util.toPagedData
import com.teEcclesia.identity.presentation.util.toUiText
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.lookups.domain.repository.LookupRepository
import com.teEcclesia.shared.domain.utils.PageQuery
import com.teEcclesia.shared.domain.utils.validation.getPasswordValidationError
import com.teEcclesia.shared.domain.utils.validation.getNationalIdValidationError
import com.teEcclesia.shared.domain.utils.validation.isMaleFromEgyptianNationalId
import com.teEcclesia.shared.domain.utils.validation.isUnderAgeFromEgyptianNationalId
import com.teEcclesia.shared.domain.utils.validation.isValidApartmentInput
import com.teEcclesia.shared.domain.utils.validation.isValidBuildingNoInput
import com.teEcclesia.shared.domain.utils.validation.isValidEmailInput
import com.teEcclesia.shared.domain.utils.validation.isValidFloorInput
import com.teEcclesia.shared.domain.utils.validation.isValidFinalEmail
import com.teEcclesia.shared.domain.utils.validation.isValidNationalIdInput
import com.teEcclesia.shared.domain.utils.validation.isValidPhoneInput
import com.teEcclesia.shared.domain.utils.validation.validateArabicName
import com.teEcclesia.shared.domain.utils.validation.validatePhone
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitCameraType
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openCameraPicker
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import com.teEcclesia.designsystem.utils.compressImage
import com.teEcclesia.identity.presentation.util.generateScannedFileName
import com.teEcclesia.shared.domain.utils.validation.validateFileSizes
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.account_reactivated_successfully
import teecclesia.designsystem.generated.resources.birth_certificate_required
import teecclesia.designsystem.generated.resources.error_child_already_added
import teecclesia.designsystem.generated.resources.error_forgot_to_click_plus_child
import teecclesia.designsystem.generated.resources.error_forgot_to_click_plus_partner
import teecclesia.designsystem.generated.resources.error_occurred
import teecclesia.designsystem.generated.resources.failed_to_complete_profile
import teecclesia.designsystem.generated.resources.failed_to_reactivate_account
import teecclesia.designsystem.generated.resources.failed_to_register
import teecclesia.designsystem.generated.resources.file_size_exceeded_limit
import teecclesia.designsystem.generated.resources.failed_to_search_child
import teecclesia.designsystem.generated.resources.failed_to_search_partner
import teecclesia.designsystem.generated.resources.failed_to_verify_whatsapp
import teecclesia.designsystem.generated.resources.field_required
import teecclesia.designsystem.generated.resources.invalid_arabic_name
import teecclesia.designsystem.generated.resources.invalid_email_format
import teecclesia.designsystem.generated.resources.invalid_home_phone_format
import teecclesia.designsystem.generated.resources.invalid_phone_format
import teecclesia.designsystem.generated.resources.invalid_year_format
import kotlinx.coroutines.Job
import teecclesia.designsystem.generated.resources.national_id_card_required
import teecclesia.designsystem.generated.resources.parent_consent_required
import teecclesia.designsystem.generated.resources.error_kids_app_age_restriction
import teecclesia.designsystem.generated.resources.error_full_app_age_restriction
import com.teEcclesia.shared.domain.config.AppFlavorConfig

class RegisterViewModel(
    private val isEditMode: Boolean,
    private val registerRepository: RegisterRepository,
    private val lookupRepository: LookupRepository,
    private val authenticationRepository: AuthenticationRepository,
    private val authorizationService: AuthorizationService,
    private val profileRepository: ProfileRepository,
    private val appFlavorConfig: AppFlavorConfig
) : BaseViewModel<RegisterScreenState>(RegisterScreenState()), RegisterInteractionListener {

    private var downloadPdfJob: Job? = null
    private var lastClickedPdfTarget: UploadTarget? = null

    private var whatsappToken: String? = null

    private val priestsPaginator = createPaginator(
        loadPage = { page ->
            registerRepository.getConfessionPriests(PageQuery(page = page, size = 20)).toPagedData()
        },
        onSuccess = { items ->
            updateState {
                copy(
                    confessionPriests = confessionPriests + items.data,
                    isPriestEndReached = items.isLastPage,
                    isPriestLoadFailed = false
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { copy(isPriestLoading = loading) }
        },
        onReset = {
            updateState { copy(confessionPriests = emptyList(), isPriestEndReached = false, isPriestLoadFailed = false) }
        },
        onError = { _ ->
            updateState { copy(isPriestLoadFailed = true) }
        }
    )

    private val ranksPaginator = createPaginator(
        loadPage = { page ->
            lookupRepository.getRanks(PageQuery(page = page, size = 20)).toPagedData()
        },
        onSuccess = { items ->
            updateState {
                copy(
                    ranks = ranks + items.data,
                    isRankEndReached = items.isLastPage,
                    isRankLoadFailed = false
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { copy(isRankLoading = loading) }
        },
        onReset = {
            updateState { copy(ranks = emptyList(), isRankEndReached = false, isRankLoadFailed = false) }
        },
        onError = { _ ->
            updateState { copy(isRankLoadFailed = true) }
        }
    )

    private val stagesPaginator = createPaginator(
        loadPage = { page ->
            lookupRepository.getEducationalStages(
                pageQuery = PageQuery(page = page, size = 20),
                forRole = state.value.selectedRole
            ).toPagedData()
        },
        onSuccess = { items ->
            updateState {
                copy(
                    educationalStages = educationalStages + items.data,
                    isStageEndReached = items.isLastPage,
                    isStageLoadFailed = false
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { copy(isStageLoading = loading) }
        },
        onReset = {
            updateState { copy(educationalStages = emptyList(), isStageEndReached = false, isStageLoadFailed = false) }
        },
        onError = { _ ->
            updateState { copy(isStageLoadFailed = true) }
        }
    )

    init {
        updateState {
            copy(
                isKidsVersion = appFlavorConfig.isKidsVersion,
                isCameraSupported = appFlavorConfig.isCameraSupported,
                isIdentityDocumentUploadEnabled = appFlavorConfig.isIdentityDocumentUploadEnabled,
                selectedRole = if (appFlavorConfig.isKidsVersion) UserRole.MAKHDOOM else selectedRole,
                isUnder13 = if (appFlavorConfig.isKidsVersion) true else isUnder13
            )
        }
        checkAndLoadPendingRegistration()
        onLoadNextPriests()
        onLoadNextRanks()
    }

    private fun checkAndLoadPendingRegistration() {
        tryToCall(
            block = {
                if (isEditMode || authorizationService.isRegistrationPending()) {
                    val profile = profileRepository.getRegistrationProfile()
                    if (profile.status == UserStatus.PENDING_APPROVAL && !isEditMode) {
                        resetTo(PendingApprovalRoute)
                        return@tryToCall
                    }
                    val hasSelectedSpecificRole = profile.role in setOf(
                        UserRole.KHADEM,
                        UserRole.MAKHDOOM,
                        UserRole.PARENT,
                        UserRole.KAHEN
                    )
                    val isChildUnder13 = profile.nationalId.length == 14 && isUnderAgeFromEgyptianNationalId(profile.nationalId, 13)
                    val targetStep = if (isEditMode) 4 else when {
                        profile.isPhoneVerified -> 5
                        profile.role == UserRole.KHADEM && profile.khademProfile != null -> 5
                        profile.role == UserRole.PARENT && profile.parentProfile != null -> 5
                        profile.role == UserRole.KAHEN && profile.kahenProfile != null -> 5
                        profile.role == UserRole.MAKHDOOM && profile.makhdoomProfile != null -> 5
                        profile.phone.isNotBlank() && profile.buildingNo.isNotBlank() -> if (hasSelectedSpecificRole || isChildUnder13) 4 else 3
                        profile.firstName.isNotBlank() && profile.lastName.isNotBlank() -> 2
                        else -> 1
                    }
                    val cleanedPhone = profile.phone.removeEgyptCountryCode()
                    val cleanedHomePhone = profile.homePhone.removePrefix("02")
                    val cleanedExternalPriestPhone = profile.externalConfessionPhone.removeEgyptCountryCode()
                    val makhdoom = profile.makhdoomProfile
                    val ordination = profile.ordinationProfile
                    val khadem = profile.khademProfile
                    val preloadedFatherPhone = makhdoom?.fatherPhone?.removeEgyptCountryCode() ?: ""
                    val preloadedFatherWhatsapp = makhdoom?.fatherWhatsapp?.removeEgyptCountryCode() ?: ""
                    val isFatherSame = preloadedFatherWhatsapp.isBlank() || preloadedFatherWhatsapp == preloadedFatherPhone

                    val preloadedMotherPhone = makhdoom?.motherPhone?.removeEgyptCountryCode() ?: ""
                    val preloadedMotherWhatsapp = makhdoom?.motherWhatsapp?.removeEgyptCountryCode() ?: ""
                    val isMotherSame = preloadedMotherWhatsapp.isBlank() || preloadedMotherWhatsapp == preloadedMotherPhone
                    updateState {
                        copy(
                            firstName = profile.firstName,
                            secondName = profile.secondName,
                            thirdName = profile.thirdName,
                            lastName = profile.lastName,
                            displayName = profile.displayName,
                            nationalId = profile.nationalId,
                            isUnder13 = isChildUnder13,
                            isParentConsentAgreed = isChildUnder13,
                            job = profile.job,
                            isMale = isMaleFromEgyptianNationalId(profile.nationalId),
                            selectedConfessionPriest = profile.confessionPriest,
                            isFromAnotherChurch = profile.confessionPriest == null && profile.externalConfessionPriestName.isNotBlank(),
                            externalPriestName = profile.externalConfessionPriestName,
                            externalPriestChurch = profile.externalConfessionChurch,
                            externalPriestPhone = cleanedExternalPriestPhone,
                            phone = cleanedPhone,
                            homePhone = cleanedHomePhone,
                            email = profile.email,
                            imageUrl = profile.imageUrl,
                            buildingNo = profile.buildingNo,
                            street = profile.street,
                            streetBranch = profile.streetBranch,
                            selectedArea = profile.area,
                            floor = profile.floor,
                            apartment = profile.apartment,
                            specialMark = profile.specialMark,
                            selectedRole = if (isChildUnder13) UserRole.MAKHDOOM else (if (hasSelectedSpecificRole) profile.role else null),

                            // Makhdoom / Student fields
                            isFatherDeceased = makhdoom?.isFatherDeceased ?: false,
                            fatherPhone = preloadedFatherPhone,
                            fatherWhatsapp = if (makhdoom != null && isFatherSame && preloadedFatherWhatsapp.isBlank()) preloadedFatherPhone else preloadedFatherWhatsapp,
                            isFatherWhatsappSameAsPhone = if (makhdoom != null) isFatherSame else true,
                            isMotherDeceased = makhdoom?.isMotherDeceased ?: false,
                            motherPhone = preloadedMotherPhone,
                            motherWhatsapp = if (makhdoom != null && isMotherSame && preloadedMotherWhatsapp.isBlank()) preloadedMotherPhone else preloadedMotherWhatsapp,
                            isMotherWhatsappSameAsPhone = if (makhdoom != null) isMotherSame else true,
                            shamamsaStatus = makhdoom?.shamamsaStudyStatus
                                ?: ShamamsaStudyStatus.YES,
                            studentEducationalStage = makhdoom?.educationalStage,
                            studentEducationalYear = makhdoom?.educationalYear,

                            // Servant fields
                            servantEducationalStage = khadem?.educationalStage,
                            servantEducationalYear = khadem?.educationalYear,

                            // Ordination fields
                            isOrdained = ordination != null,
                            selectedRank = ordination?.rank,
                            isOrdainedInThisChurch = ordination?.isOrdinationInAnotherChurch?.not()
                                ?: true,
                            ordinationYear = ordination?.ordinationYear?.toString() ?: "",
                            bishopName = ordination?.bishopName ?: "",
                            ordinationPlace = ordination?.ordinationPlace ?: "",
                            ordinationCertificateFileName = ordination?.certificateImageUrl,
                            identityCertificateFileName = profile.identityDocumentImageUrl,

                            kahenEducationalStages = profile.kahenProfile?.educationalStages
                                ?: emptyList(),
                            isAlsoParent = (profile.role == UserRole.KHADEM || profile.role == UserRole.KAHEN) && profile.parentProfile != null,
                            selectedPartner = profile.parentProfile?.partner,
                            selectedChildren = profile.parentProfile?.children ?: emptyList(),
                            currentStep = targetStep
                        )
                    }
                    if (state.value.currentStep == 5) {
                        initiateWhatsAppStep5()
                    }
                }
            },
            onStart = { updateState { copy(isLoading = true) } },
            onSuccess = {},
            onError = { /* Ignore error on pending profile fetch */ },
            onEnd = {
                updateState { copy(isLoading = false, isRefreshing = false) }
                onLoadNextEducationalStages()
            }
        )
    }

    override fun onLoadNextPriests() {
        if (!state.value.isPriestEndReached && !state.value.isPriestLoading) {
            updateState { copy(isPriestLoadFailed = false) }
            priestsPaginator.loadNextItems()
        }
    }

    override fun onRetryLoadPriests() {
        updateState { copy(isPriestLoadFailed = false) }
        priestsPaginator.reset()
    }

    override fun onRetryLoadAreas() {
        updateState { copy(isAreaLoadFailed = false) }
        searchAreas(state.value.selectedArea ?: "")
    }

    override fun onLoadNextRanks() {
        if (!state.value.isRankEndReached && !state.value.isRankLoading) {
            updateState { copy(isRankLoadFailed = false) }
            ranksPaginator.loadNextItems()
        }
    }

    override fun onRetryLoadRanks() {
        updateState { copy(isRankLoadFailed = false) }
        ranksPaginator.reset()
    }

    override fun onLoadNextEducationalStages() {
        if (!state.value.isStageEndReached && !state.value.isStageLoading) {
            updateState { copy(isStageLoadFailed = false) }
            stagesPaginator.loadNextItems()
        }
    }

    override fun onRetryLoadEducationalStages() {
        updateState { copy(isStageLoadFailed = false) }
        stagesPaginator.reset()
    }

    override fun onClickNextStep() {
        when (state.value.currentStep) {
            1 -> validateAndAdvanceStep1()
            2 -> validateAndSubmitRegisterStep2()
            3 -> advanceStep3()
            4 -> submitCompleteProfileStep4()
        }
    }

    override fun onClickPreviousStep() {
        if (state.value.currentStep > 1) {
            val prevStep =
                if (state.value.currentStep == 5 && state.value.selectedRole == UserRole.KAHEN) {
                    3
                } else if (state.value.currentStep == 4 && (appFlavorConfig.isKidsVersion || state.value.isUnder13)) {
                    2
                } else {
                    state.value.currentStep - 1
                }
            updateState { copy(currentStep = prevStep) }
        } else {
            popBackStack()
        }
    }

    override fun onClickLogin() {
        resetTo(LoginRoute)
    }

    // Step 1 logic
    private fun validateAndAdvanceStep1() {
        val s = state.value
        val firstNameError = if (s.firstName.isBlank()) {
            UiText.StringRes(Res.string.field_required)
        } else if (!validateArabicName(s.firstName)) {
            UiText.StringRes(Res.string.invalid_arabic_name)
        } else null

        val secondNameError = if (s.secondName.isBlank()) {
            UiText.StringRes(Res.string.field_required)
        } else if (!validateArabicName(s.secondName)) {
            UiText.StringRes(Res.string.invalid_arabic_name)
        } else null

        val thirdNameError = if (s.thirdName.isBlank()) {
            UiText.StringRes(Res.string.field_required)
        } else if (!validateArabicName(s.thirdName)) {
            UiText.StringRes(Res.string.invalid_arabic_name)
        } else null

        val lastNameError = if (s.lastName.isBlank()) {
            UiText.StringRes(Res.string.field_required)
        } else if (!validateArabicName(s.lastName)) {
            UiText.StringRes(Res.string.invalid_arabic_name)
        } else null

        val displayNameError = if (s.displayName.isBlank()) {
            UiText.StringRes(Res.string.field_required)
        } else null

        val nationalIdValidationError = getNationalIdValidationError(s.nationalId)?.toUiText()
        val isMale = isMaleFromEgyptianNationalId(s.nationalId)
        val isCalculatedUnder13 = if (s.nationalId.length == 14 && nationalIdValidationError == null) {
            isUnderAgeFromEgyptianNationalId(s.nationalId, 13)
        } else {
            null
        }
        val isUnder13 = if (appFlavorConfig.isKidsVersion) {
            isCalculatedUnder13 ?: true
        } else {
            isCalculatedUnder13 ?: false
        }
        val flavorAgeError = if (s.nationalId.length == 14 && nationalIdValidationError == null) {
            if (appFlavorConfig.isKidsVersion && isCalculatedUnder13 == false) {
                UiText.StringRes(Res.string.error_kids_app_age_restriction)
            } else if (!appFlavorConfig.isKidsVersion && isCalculatedUnder13 == true) {
                UiText.StringRes(Res.string.error_full_app_age_restriction)
            } else {
                null
            }
        } else {
            null
        }
        val nationalIdError = nationalIdValidationError ?: flavorAgeError

        val confessionPriestErr =
            if (!s.isFromAnotherChurch && s.selectedConfessionPriest == null) UiText.StringRes(Res.string.field_required) else null
        val externalNameErr =
            if (s.isFromAnotherChurch && s.externalPriestName.isBlank()) UiText.StringRes(Res.string.field_required) else null
        val externalChurchErr =
            if (s.isFromAnotherChurch && s.externalPriestChurch.isBlank()) UiText.StringRes(Res.string.field_required) else null
        val externalPhoneErr =
            if (s.isFromAnotherChurch && !validatePhone(s.externalPriestPhone)) UiText.StringRes(Res.string.invalid_phone_format) else null

        val parentConsentErr = if (isUnder13 && !s.isParentConsentAgreed) {
            UiText.StringRes(Res.string.parent_consent_required)
        } else null

        val identityCertificateError = if (appFlavorConfig.isIdentityDocumentUploadEnabled && s.identityCertificateBytes == null && s.identityCertificateFileName.isNullOrBlank()) {
            if (isUnder13) {
                if (s.isParentConsentAgreed) {
                    UiText.StringRes(Res.string.birth_certificate_required)
                } else null
            } else {
                UiText.StringRes(Res.string.national_id_card_required)
            }
        } else null

        val hasError = listOfNotNull(
            firstNameError,
            secondNameError,
            thirdNameError,
            lastNameError,
            displayNameError,
            nationalIdError,
            parentConsentErr,
            identityCertificateError,
            confessionPriestErr,
            externalNameErr,
            externalChurchErr,
            externalPhoneErr
        ).isNotEmpty()

        updateState {
            copy(
                firstNameError = firstNameError,
                secondNameError = secondNameError,
                thirdNameError = thirdNameError,
                lastNameError = lastNameError,
                displayNameError = displayNameError,
                nationalIdError = nationalIdError,
                isNationalIdAgeMismatch = flavorAgeError != null,
                parentConsentError = parentConsentErr,
                identityCertificateError = identityCertificateError,
                isMale = isMale,
                confessionPriestError = confessionPriestErr,
                externalPriestNameError = externalNameErr,
                externalPriestChurchError = externalChurchErr,
                externalPriestPhoneError = externalPhoneErr
            )
        }

        if (!hasError) {
            updateState { copy(currentStep = 2) }
        }
    }

    override fun onFirstNameChange(value: String) {
        val value = value.trim()
        if (value.isEmpty() || validateArabicName(name = value)) updateState {
            copy(
                firstName = value,
                firstNameError = null
            )
        }
    }

    override fun onSecondNameChange(value: String) {
        val value = value.trim()
        if (value.isEmpty() || validateArabicName(name = value)) updateState {
            copy(
                secondName = value,
                secondNameError = null
            )
        }
    }

    override fun onThirdNameChange(value: String) {
        val value = value.trim()
        if (value.isEmpty() || validateArabicName(name = value)) updateState {
            copy(
                thirdName = value,
                thirdNameError = null
            )
        }
    }

    override fun onLastNameChange(value: String) {
        val value = value.trim()
        if (value.isEmpty() || validateArabicName(name = value)) updateState {
            copy(
                lastName = value,
                lastNameError = null
            )
        }
    }

    override fun onDisplayNameChange(value: String) {
        updateState { copy(displayName = value, displayNameError = null) }
    }

    override fun onNationalIdChange(value: String) {
        val value = value.trim()
        if (value.isEmpty() || isValidNationalIdInput(value)) {
            val validationError = if (value.length == 14) {
                getNationalIdValidationError(value)?.toUiText()
            } else {
                null
            }
            val isMale = isMaleFromEgyptianNationalId(value)
            val isCalculatedUnder13 = if (value.length == 14 && validationError == null) {
                isUnderAgeFromEgyptianNationalId(value, 13)
            } else {
                null
            }
            val isUnder13 = if (appFlavorConfig.isKidsVersion) {
                isCalculatedUnder13 ?: true
            } else {
                isCalculatedUnder13 ?: false
            }
            val flavorAgeError = if (value.length == 14 && validationError == null) {
                if (appFlavorConfig.isKidsVersion && isCalculatedUnder13 == false) {
                    UiText.StringRes(Res.string.error_kids_app_age_restriction)
                } else if (!appFlavorConfig.isKidsVersion && isCalculatedUnder13 == true) {
                    UiText.StringRes(Res.string.error_full_app_age_restriction)
                } else {
                    null
                }
            } else {
                null
            }
            val error = validationError ?: flavorAgeError

            updateState {
                val newConsentAgreed = if (appFlavorConfig.isKidsVersion) {
                    this.isParentConsentAgreed
                } else if (isUnder13) {
                    if (this.isUnder13) this.isParentConsentAgreed else false
                } else {
                    false
                }
                copy(
                    nationalId = value,
                    nationalIdError = error,
                    isNationalIdAgeMismatch = flavorAgeError != null,
                    isMale = isMale,
                    isUnder13 = isUnder13,
                    isParentConsentAgreed = newConsentAgreed,
                    parentConsentError = null,
                    selectedRole = if (appFlavorConfig.isKidsVersion || isUnder13) UserRole.MAKHDOOM else selectedRole
                )
            }
        }
    }

    override fun onParentConsentAgreedChange(isAgreed: Boolean) {
        updateState {
            copy(
                isParentConsentAgreed = isAgreed,
                parentConsentError = null
            )
        }
    }

    override fun onJobChange(value: String) {
        updateState { copy(job = value) }
    }

    override fun onSelectConfessionPriest(priest: Priest?) {
        updateState {
            copy(
                selectedConfessionPriest = priest,
                isFromAnotherChurch = false,
                confessionPriestError = null
            )
        }
    }

    override fun onSelectFromAnotherChurch() {
        updateState {
            copy(
                isFromAnotherChurch = true,
                selectedConfessionPriest = null,
                confessionPriestError = null
            )
        }
    }

    override fun onExternalPriestNameChange(value: String) {
        updateState { copy(externalPriestName = value, externalPriestNameError = null) }
    }

    override fun onExternalPriestChurchChange(value: String) {
        updateState { copy(externalPriestChurch = value, externalPriestChurchError = null) }
    }

    override fun onExternalPriestPhoneChange(value: String) {
        if (value.isEmpty() || isValidPhoneInput(value)) {
            updateState { copy(externalPriestPhone = value, externalPriestPhoneError = null) }
        }
    }

    override fun onTogglePriestSheet(visible: Boolean) {
        if (visible && state.value.confessionPriests.isEmpty() && !state.value.isPriestLoading && !state.value.isPriestLoadFailed) {
            onLoadNextPriests()
        }
        updateState { copy(isPriestSheetVisible = visible) }
    }

    // Step 2 logic
    private fun validateAndSubmitRegisterStep2() {
        val s = state.value
        val phoneErr =
            if (validatePhone(s.phone)) null else UiText.StringRes(Res.string.invalid_phone_format)
        val homePhoneErr =
            if (s.homePhone.isBlank() || s.homePhone.length == 8) null else UiText.StringRes(Res.string.invalid_home_phone_format)
        val emailErr =
            if (s.email.isNotBlank() && isValidFinalEmail(s.email) || s.email.isBlank()) null else UiText.StringRes(
                Res.string.invalid_email_format
            )
        val passErr =
            getPasswordValidationError(s.password)?.toUiText()
        val buildingErr =
            if (s.buildingNo.isNotBlank()) null else UiText.StringRes(Res.string.field_required)
        val streetErr =
            if (s.street.isNotBlank()) null else UiText.StringRes(Res.string.field_required)
        val areaErr =
            if (!s.selectedArea.isNullOrBlank()) null else UiText.StringRes(Res.string.field_required)
        val floorErr =
            if (s.floor.isNotBlank()) null else UiText.StringRes(Res.string.field_required)
        val markErr =
            if (s.specialMark.isNotBlank()) null else UiText.StringRes(Res.string.field_required)

        val hasError = listOfNotNull(
            phoneErr,
            homePhoneErr,
            emailErr,
            passErr,
            buildingErr,
            streetErr,
            areaErr,
            floorErr,
            markErr
        ).isNotEmpty()

        updateState {
            copy(
                phoneError = phoneErr,
                homePhoneError = homePhoneErr,
                emailError = emailErr,
                passwordError = passErr,
                buildingNoError = buildingErr,
                streetError = streetErr,
                areaError = areaErr,
                floorError = floorErr,
                specialMarkError = markErr
            )
        }

        if (!hasError) {
            val registerRequest = RegisterRequest(
                firstName = s.firstName,
                secondName = s.secondName,
                thirdName = s.thirdName,
                lastName = s.lastName,
                displayName = s.displayName,
                nationalId = s.nationalId,
                job = s.job,
                confessionPriestId = s.selectedConfessionPriest?.id,
                externalConfessionPriestName = if (s.isFromAnotherChurch) s.externalPriestName else null,
                externalConfessionChurch = if (s.isFromAnotherChurch) s.externalPriestChurch else null,
                externalConfessionPhone = if (s.isFromAnotherChurch) s.externalPriestPhone else null,
                phone = s.phone,
                homePhone = s.homePhone,
                email = s.email.ifBlank { null },
                password = s.password,
                imageUrl = null,
                identityDocumentImageUrl = s.identityCertificateFileName,
                buildingNo = s.buildingNo,
                street = s.street,
                streetBranch = s.streetBranch.ifBlank { null },
                area = s.selectedArea ?: "",
                floor = s.floor,
                apartment = s.apartment.ifBlank { null },
                specialMark = s.specialMark,
                role = null,
                ordinationProfile = null,
                makhdoomProfile = null,
                parentProfile = null
            )

            tryToCall(
                block = {
                    val tokenResponse = registerRepository.register(
                        request = registerRequest,
                        imageBytes = s.imageBytes?.bytes,
                        identityDocumentBytes = s.identityCertificateBytes?.bytes,
                        certificateImageBytes = null
                    )
                    authenticationRepository.saveRegistrationToken(
                        tokenResponse.token,
                        tokenResponse.refreshToken ?: "",
                        syncDeviceToken = false
                    )
                },
                onStart = { updateState { copy(isLoading = true, actionButtonState = AppButtonState.Loading) } },
                onSuccess = {
                    if (appFlavorConfig.isKidsVersion || s.isUnder13) {
                        updateState { copy(currentStep = 4, selectedRole = UserRole.MAKHDOOM) }
                    } else {
                        updateState { copy(currentStep = 3) }
                    }
                },
                onError = { throwable ->
                    if (throwable is AccountDeletedException) {
                        updateState {
                            copy(
                                isReactivateSheetVisible = true,
                                reactivatePassword = "",
                                reactivateButtonState = AppButtonState.Enabled
                            )
                        }
                    } else {
                        showSnackBar(
                            title = UiText.StringRes(Res.string.failed_to_register),
                            message = getLocalizedErrorMessage(throwable),
                            isSuccess = false
                        )
                    }
                },
                onEnd = { updateState { copy(isLoading = false, actionButtonState = AppButtonState.Enabled) } }
            )
        }
    }

    override fun onPhoneChange(value: String) {
        if (value.isEmpty() || isValidPhoneInput(value)) {
            updateState { copy(phone = value, phoneError = null) }
        }
    }

    override fun onHomePhoneChange(value: String) {
        if (value.isEmpty() || value.length <= 8) {
            updateState { copy(homePhone = value, homePhoneError = null) }
        }
    }

    override fun onEmailChange(value: String) {
        if (value.isEmpty() || isValidEmailInput(value)) {
            updateState { copy(email = value, emailError = null) }
        }
    }

    override fun onPasswordChange(value: String) {
        val error = getPasswordValidationError(value)
        updateState { copy(password = value, passwordError = error?.toUiText()) }
    }

    override fun onTogglePasswordVisibility() {
        updateState { copy(isPasswordVisible = !isPasswordVisible) }
    }

    override fun onBuildingNoChange(value: String) {
        if (isValidBuildingNoInput(value)) {
            updateState { copy(buildingNo = value, buildingNoError = null) }
        }
    }

    override fun onStreetChange(value: String) {
        updateState { copy(street = value, streetError = null) }
    }

    override fun onStreetBranchChange(value: String) {
        updateState { copy(streetBranch = value) }
    }

    override fun onAreaChange(value: String) {
        updateState {
            copy(
                selectedArea = value,
                areaError = null,
                isAreaSheetVisible = false,
                areas = emptyList(),
                isAreaLoadFailed = false
            )
        }
        searchAreas(value)
    }

    private fun searchAreas(query: String) {
        tryToCall(
            block = {
                lookupRepository.getAreas(query = query, pageQuery = PageQuery(page = 0, size = 20))
                    .toPagedData()
            },
            onStart = { updateState { copy(isAreaLoading = true, isAreaLoadFailed = false) } },
            onSuccess = { items ->
                updateState {
                    copy(areas = items.data, isAreaSheetVisible = true, isAreaLoadFailed = false)
                }
            },
            onError = { _ ->
                updateState { copy(isAreaLoadFailed = true, isAreaSheetVisible = true) }
            },
            onEnd = { updateState { copy(isAreaLoading = false) } }
        )
    }

    override fun onSelectArea(area: String) {
        updateState { copy(selectedArea = area, areaError = null, isAreaSheetVisible = false) }
    }

    override fun onToggleAreaSheet(visible: Boolean) {
        updateState { copy(isAreaSheetVisible = visible) }
    }

    override fun onFloorChange(value: String) {
        if (isValidFloorInput(value)) {
            updateState { copy(floor = value, floorError = null) }
        }
    }

    override fun onApartmentChange(value: String) {
        if (isValidApartmentInput(value)) {
            updateState { copy(apartment = value) }
        }
    }

    override fun onSpecialMarkChange(value: String) {
        updateState { copy(specialMark = value, specialMarkError = null) }
    }

    // Step 3 logic
    private fun advanceStep3() {
        if (state.value.selectedRole != null) {
            updateState { copy(currentStep = 4) }
        }
    }

    override fun onRoleSelected(role: UserRole) {
        if (state.value.isUnder13 && role != UserRole.MAKHDOOM) return
        if (state.value.selectedRole != role) {
            updateState {
                copy(
                    selectedRole = role,
                    studentEducationalStage = null,
                    studentEducationalYear = null,
                    servantEducationalStage = null,
                    servantEducationalYear = null,
                    kahenEducationalStages = emptyList()
                )
            }
            stagesPaginator.reset()
        }
    }

    // Step 4 logic
    private fun submitCompleteProfileStep4() {
        val s = state.value
        val role = s.selectedRole ?: return

        val rankErr =
            if (s.isMale != false && s.isOrdained && s.selectedRank == null) UiText.StringRes(Res.string.field_required) else null
        val bishopNameErr =
            if (s.isMale != false && s.isOrdained && s.bishopName.isBlank()) UiText.StringRes(Res.string.field_required) else null
        val ordinationPlaceErr =
            if (s.isMale != false && s.isOrdained && !s.isOrdainedInThisChurch && s.ordinationPlace.isBlank()) UiText.StringRes(Res.string.field_required) else null
        val ordinationYearErr = if (s.isMale != false && s.isOrdained && s.ordinationYear.isNotBlank()) {
            if (s.ordinationYear.length != 4 || !s.ordinationYear.all { it.isDigit() }) {
                UiText.StringRes(Res.string.invalid_year_format)
            } else null
        } else null

        when (role) {
            UserRole.KHADEM -> {
                val stageErr =
                    if (s.servantEducationalStage == null) UiText.StringRes(Res.string.field_required) else null
                val yearErr =
                    if (!s.servantEducationalStage?.subItems.isNullOrEmpty() && s.servantEducationalYear == null) {
                        UiText.StringRes(Res.string.field_required)
                    } else null

                val hasError = listOfNotNull(
                    stageErr, yearErr,
                    rankErr, bishopNameErr, ordinationPlaceErr, ordinationYearErr
                ).isNotEmpty()
                updateState {
                    copy(
                        stageError = stageErr,
                        yearError = yearErr,
                        rankError = rankErr,
                        bishopNameError = bishopNameErr,
                        ordinationPlaceError = ordinationPlaceErr,
                        ordinationYearError = ordinationYearErr
                    )
                }
                if (hasError) return
            }

            UserRole.MAKHDOOM -> {
                val stageErr =
                    if (s.studentEducationalStage == null) UiText.StringRes(Res.string.field_required) else null
                val yearErr =
                    if (!s.studentEducationalStage?.subItems.isNullOrEmpty() && s.studentEducationalYear == null) {
                        UiText.StringRes(Res.string.field_required)
                    } else null

                val fatherPhoneErr = if (!s.isFatherDeceased) {
                    if (s.fatherPhone.isBlank()) {
                        UiText.StringRes(Res.string.field_required)
                    } else if (!validatePhone(s.fatherPhone)) {
                        UiText.StringRes(Res.string.invalid_phone_format)
                    } else null
                } else null

                val fatherWhatsappErr = if (!s.isFatherDeceased && !s.isFatherWhatsappSameAsPhone) {
                    if (s.fatherWhatsapp.isBlank()) {
                        UiText.StringRes(Res.string.field_required)
                    } else if (!validatePhone(s.fatherWhatsapp)) {
                        UiText.StringRes(Res.string.invalid_phone_format)
                    } else null
                } else null

                val motherPhoneErr = if (!s.isMotherDeceased) {
                    if (s.motherPhone.isBlank()) {
                        UiText.StringRes(Res.string.field_required)
                    } else if (!validatePhone(s.motherPhone)) {
                        UiText.StringRes(Res.string.invalid_phone_format)
                    } else null
                } else null

                val motherWhatsappErr = if (!s.isMotherDeceased && !s.isMotherWhatsappSameAsPhone) {
                    if (s.motherWhatsapp.isBlank()) {
                        UiText.StringRes(Res.string.field_required)
                    } else if (!validatePhone(s.motherWhatsapp)) {
                        UiText.StringRes(Res.string.invalid_phone_format)
                    } else null
                } else null

                val hasError = listOfNotNull(
                    rankErr, bishopNameErr, ordinationPlaceErr, stageErr, yearErr, ordinationYearErr,
                    fatherPhoneErr, fatherWhatsappErr, motherPhoneErr, motherWhatsappErr
                ).isNotEmpty()
                updateState {
                    copy(
                        rankError = rankErr,
                        bishopNameError = bishopNameErr,
                        ordinationPlaceError = ordinationPlaceErr,
                        stageError = stageErr,
                        yearError = yearErr,
                        ordinationYearError = ordinationYearErr,
                        fatherPhoneError = fatherPhoneErr,
                        fatherWhatsappError = fatherWhatsappErr,
                        motherPhoneError = motherPhoneErr,
                        motherWhatsappError = motherWhatsappErr
                    )
                }
                if (hasError) return
            }

            UserRole.PARENT -> {
                val hasOrdinationError = listOfNotNull(
                    rankErr, bishopNameErr, ordinationPlaceErr, ordinationYearErr
                ).isNotEmpty()
                updateState {
                    copy(
                        rankError = rankErr,
                        bishopNameError = bishopNameErr,
                        ordinationPlaceError = ordinationPlaceErr,
                        ordinationYearError = ordinationYearErr
                    )
                }
                if (hasOrdinationError) return

                if (s.isPartnerLoading || s.isChildLoading) return
                if (s.partnerQuery.isNotBlank() && s.selectedPartner == null) {
                    showSnackBar(
                        title = UiText.StringRes(Res.string.error_forgot_to_click_plus_partner),
                        message = UiText.StringRes(Res.string.error_forgot_to_click_plus_partner),
                        isSuccess = false
                    )
                    return
                }
                if (s.childQuery.isNotBlank()) {
                    showSnackBar(
                        title = UiText.StringRes(Res.string.error_forgot_to_click_plus_child),
                        message = UiText.StringRes(Res.string.error_forgot_to_click_plus_child),
                        isSuccess = false
                    )
                    return
                }
            }

            UserRole.KAHEN -> {
                val stageErr = if (s.kahenEducationalStages.isEmpty()) {
                    UiText.StringRes(Res.string.field_required)
                } else null
                if (stageErr != null) {
                    updateState { copy(stageError = stageErr) }
                    return
                }
            }

            else -> {}
        }

        if ((role == UserRole.KHADEM || role == UserRole.KAHEN) && s.isAlsoParent) {
            if (s.isPartnerLoading || s.isChildLoading) return
            if (s.partnerQuery.isNotBlank() && s.selectedPartner == null) {
                showSnackBar(
                    title = UiText.StringRes(Res.string.error_forgot_to_click_plus_partner),
                    message = UiText.StringRes(Res.string.error_forgot_to_click_plus_partner),
                    isSuccess = false
                )
                return
            }
            if (s.childQuery.isNotBlank()) {
                showSnackBar(
                    title = UiText.StringRes(Res.string.error_forgot_to_click_plus_child),
                    message = UiText.StringRes(Res.string.error_forgot_to_click_plus_child),
                    isSuccess = false
                )
                return
            }
        }

        val request = CompleteProfileRequest(
            role = role,
            identityDocumentImageUrl = s.identityCertificateFileName,
            khademProfile = if (role == UserRole.KHADEM) KhademProfileRequest(
                educationalStageId = s.servantEducationalStage?.id ?: 1L,
                educationalYearId = s.servantEducationalYear?.id,
                canApproveRequests = false,
                responsibleStageIds = emptyList(),
                responsibleYearIds = emptyList()
            ) else null,
            kahenProfile = if (role == UserRole.KAHEN) KahenProfileRequest(
                educationalStageIds = s.kahenEducationalStages.map { it.id }
            ) else null,
            ordinationProfile = if (s.isMale != false && role != UserRole.KAHEN && s.isOrdained) OrdinationProfileRequest(
                rankId = s.selectedRank?.id ?: 1L,
                isOrdinationInAnotherChurch = !s.isOrdainedInThisChurch,
                ordinationYear = s.ordinationYear.toIntOrNull(),
                bishopName = s.bishopName.ifBlank { null },
                ordinationPlace = if (s.isOrdainedInThisChurch) null else s.ordinationPlace.ifBlank { null }
            ) else null,
            makhdoomProfile = if (role == UserRole.MAKHDOOM) MakhdoomProfileRequest(
                shamamsaStudyStatus = s.shamamsaStatus,
                educationalStageId = s.studentEducationalStage?.id ?: 1L,
                educationalYearId = s.studentEducationalYear?.id,
                isFatherDeceased = s.isFatherDeceased,
                fatherPhone = s.fatherPhone.ifBlank { null },
                fatherWhatsapp = (if (s.isFatherWhatsappSameAsPhone) s.fatherPhone else s.fatherWhatsapp).ifBlank { null },
                isMotherDeceased = s.isMotherDeceased,
                motherPhone = s.motherPhone.ifBlank { null },
                motherWhatsapp = (if (s.isMotherWhatsappSameAsPhone) s.motherPhone else s.motherWhatsapp).ifBlank { null }
            ) else null,
            parentProfile = if (role == UserRole.PARENT || ((role == UserRole.KHADEM || role == UserRole.KAHEN) && s.isAlsoParent)) ParentProfileRequest(
                partnerCode = s.selectedPartner?.code,
                childrenCodes = s.selectedChildren.mapNotNull { it.code }
            ) else null
        )

        tryToCall(
            block = {
                registerRepository.completeProfile(
                    request = request,
                    ordinationCertificateBytes = if (s.isMale != false) s.ordinationCertificateBytes?.bytes else null,
                )
            },
            onStart = { updateState { copy(isLoading = true, actionButtonState = AppButtonState.Loading) } },
            onSuccess = { res ->
                whatsappToken = res.token
                updateState { copy(whatsAppDeepLink = res.whatsappDeepLink, currentStep = 5) }
            },
            onError = { throwable ->
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_complete_profile),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            },
            onEnd = { updateState { copy(isLoading = false, actionButtonState = AppButtonState.Enabled) } }
        )
    }

    override fun onToggleOrdained(ordained: Boolean) {
        updateState {
            copy(
                isOrdained = ordained,
                ordinationYearError = if (!ordained) null else ordinationYearError,
                rankError = if (!ordained) null else rankError,
                bishopNameError = if (!ordained) null else bishopNameError,
                ordinationPlaceError = if (!ordained) null else ordinationPlaceError
            )
        }
    }

    override fun onSelectRank(rank: LookupResponse) {
        updateState { copy(selectedRank = rank, rankError = null) }
    }

    override fun onToggleRankSheet(visible: Boolean) {
        if (visible && state.value.ranks.isEmpty() && !state.value.isRankLoading && !state.value.isRankLoadFailed) {
            onLoadNextRanks()
        }
        updateState { copy(isRankSheetVisible = visible) }
    }

    override fun onToggleOrdainedInThisChurch(inThisChurch: Boolean) {
        updateState {
            copy(
                isOrdainedInThisChurch = inThisChurch,
                ordinationPlaceError = if (inThisChurch) null else ordinationPlaceError
            )
        }
    }

    override fun onOrdinationYearChange(value: String) {
        if (value.isEmpty() || (value.all { it.isDigit() } && value.length <= 4)) {
            updateState { copy(ordinationYear = value, ordinationYearError = null) }
        }
    }

    override fun onBishopNameChange(value: String) {
        updateState { copy(bishopName = value, bishopNameError = null) }
    }

    override fun onOrdinationPlaceChange(value: String) {
        updateState { copy(ordinationPlace = value, ordinationPlaceError = null) }
    }

    override fun onShamamsaStatusSelected(status: ShamamsaStudyStatus) {
        updateState { copy(shamamsaStatus = status) }
    }

    override fun onSelectEducationalStage(stage: LookupResponse) {
        updateState {
            val role = selectedRole
            copy(
                studentEducationalStage = if (role == UserRole.MAKHDOOM) stage else studentEducationalStage,
                studentEducationalYear = if (role == UserRole.MAKHDOOM) null else studentEducationalYear,
                servantEducationalStage = if (role == UserRole.KHADEM) stage else servantEducationalStage,
                servantEducationalYear = if (role == UserRole.KHADEM) null else servantEducationalYear,
                stageError = null,
                yearError = null
            )
        }
    }

    override fun onToggleEducationalStageSelection(stage: LookupResponse) {
        updateState {
            val currentList = kahenEducationalStages
            val newList = if (currentList.any { it.id == stage.id }) {
                currentList.filterNot { it.id == stage.id }
            } else {
                currentList + stage
            }
            copy(
                kahenEducationalStages = if (selectedRole == UserRole.KAHEN) newList else kahenEducationalStages,
                stageError = null,
                stagesError = null
            )
        }
    }

    override fun onToggleStagesSheet(visible: Boolean) {
        if (visible && state.value.educationalStages.isEmpty()) {
            onLoadNextEducationalStages()
        }
        updateState { copy(isStagesSheetVisible = visible) }
    }

    override fun onToggleStageSheet(visible: Boolean) {
        if (visible && state.value.educationalStages.isEmpty()) {
            onLoadNextEducationalStages()
        }
        updateState { copy(isStageSheetVisible = visible) }
    }

    override fun onSelectEducationalYear(year: LookupResponse) {
        updateState {
            val role = selectedRole
            copy(
                studentEducationalYear = if (role == UserRole.MAKHDOOM) year else studentEducationalYear,
                servantEducationalYear = if (role == UserRole.KHADEM) year else servantEducationalYear,
                yearError = null
            )
        }
    }

    override fun onToggleYearSheet(visible: Boolean) {
        updateState { copy(isYearSheetVisible = visible) }
    }

    override fun onToggleFatherDeceased(deceased: Boolean) {
        updateState {
            copy(
                isFatherDeceased = deceased,
                fatherPhoneError = if (deceased) null else fatherPhoneError,
                fatherWhatsappError = if (deceased) null else fatherWhatsappError
            )
        }
    }

    override fun onFatherPhoneChange(value: String) {
        if (value.isEmpty() || isValidPhoneInput(value)) {
            updateState {
                copy(
                    fatherPhone = value,
                    fatherPhoneError = null,
                    fatherWhatsapp = if (isFatherWhatsappSameAsPhone) value else fatherWhatsapp,
                    fatherWhatsappError = if (isFatherWhatsappSameAsPhone) null else fatherWhatsappError
                )
            }
        }
    }

    override fun onFatherWhatsappChange(value: String) {
        if (value.isEmpty() || isValidPhoneInput(value)) {
            updateState { copy(fatherWhatsapp = value, fatherWhatsappError = null) }
        }
    }

    override fun onToggleFatherWhatsappSameAsPhone(isSame: Boolean) {
        updateState {
            copy(
                isFatherWhatsappSameAsPhone = isSame,
                fatherWhatsapp = if (isSame) fatherPhone else fatherWhatsapp.ifEmpty { fatherPhone },
                fatherWhatsappError = if (isSame) null else fatherWhatsappError
            )
        }
    }

    override fun onToggleMotherDeceased(deceased: Boolean) {
        updateState {
            copy(
                isMotherDeceased = deceased,
                motherPhoneError = if (deceased) null else motherPhoneError,
                motherWhatsappError = if (deceased) null else motherWhatsappError
            )
        }
    }

    override fun onMotherPhoneChange(value: String) {
        if (value.isEmpty() || isValidPhoneInput(value)) {
            updateState {
                copy(
                    motherPhone = value,
                    motherPhoneError = null,
                    motherWhatsapp = if (isMotherWhatsappSameAsPhone) value else motherWhatsapp,
                    motherWhatsappError = if (isMotherWhatsappSameAsPhone) null else motherWhatsappError
                )
            }
        }
    }

    override fun onMotherWhatsappChange(value: String) {
        if (value.isEmpty() || isValidPhoneInput(value)) {
            updateState { copy(motherWhatsapp = value, motherWhatsappError = null) }
        }
    }

    override fun onToggleMotherWhatsappSameAsPhone(isSame: Boolean) {
        updateState {
            copy(
                isMotherWhatsappSameAsPhone = isSame,
                motherWhatsapp = if (isSame) motherPhone else motherWhatsapp.ifEmpty { motherPhone },
                motherWhatsappError = if (isSame) null else motherWhatsappError
            )
        }
    }

    override fun onToggleAlsoParent(enabled: Boolean) {
        updateState { copy(isAlsoParent = enabled) }
    }

    override fun onPartnerQueryChange(query: String) {
        updateState { copy(partnerQuery = query, partnerError = null) }
    }

    override fun onSearchPartner() {
        searchPartnerByCode(state.value.partnerQuery)
    }

    private fun searchPartnerByCode(query: String) {
        if (state.value.isPartnerLoading) return
        val trimmedQuery = query.trim()
        if (trimmedQuery.isNotBlank()) {
            updateState { copy(isPartnerLoading = true, partnerError = null) }
            tryToCall(
                block = { registerRepository.searchParent(trimmedQuery) },
                onSuccess = { res ->
                    updateState {
                        copy(
                            isPartnerLoading = false,
                            selectedPartner = res ?: selectedPartner
                        )
                    }
                },
                onError = {
                    updateState { copy(isPartnerLoading = false) }
                    showSnackBar(
                        title = UiText.StringRes(Res.string.failed_to_search_partner),
                        isSuccess = false
                    )
                }
            )
        }
    }

    override fun onRemovePartner() {
        updateState { copy(selectedPartner = null, partnerQuery = "") }
    }

    override fun onChildQueryChange(query: String) {
        updateState { copy(childQuery = query, childError = null) }
    }

    override fun onSearchChild() {
        searchChildByCode(state.value.childQuery)
    }

    private fun searchChildByCode(query: String) {
        if (state.value.isChildLoading) return
        val trimmedQuery = query.trim()
        if (trimmedQuery.isNotBlank()) {
            updateState { copy(isChildLoading = true, childError = null) }
            tryToCall(
                block = { registerRepository.searchMakhdoom(trimmedQuery) },
                onSuccess = { res ->
                    if (res != null) {
                        val isAlreadyAdded = state.value.selectedChildren.any { it.id == res.id }
                        if (isAlreadyAdded) {
                            updateState {
                                copy(
                                    isChildLoading = false,
                                    childQuery = "",
                                    childError = UiText.StringRes(Res.string.error_child_already_added)
                                )
                            }
                        } else {
                            updateState {
                                copy(
                                    isChildLoading = false,
                                    selectedChildren = selectedChildren + res,
                                    childQuery = "",
                                    childError = null
                                )
                            }
                        }
                    } else {
                        updateState { copy(isChildLoading = false) }
                    }
                },
                onError = {
                    updateState { copy(isChildLoading = false) }
                    showSnackBar(
                        title = UiText.StringRes(Res.string.failed_to_search_child),
                        isSuccess = false
                    )
                }
            )
        }
    }

    override fun onRemoveChild(child: UserSummary) {
        updateState { copy(selectedChildren = selectedChildren - child) }
    }

    override fun onClickScanPartnerQr() {
        updateState { copy(isQrScannerVisible = true, qrScanTarget = FamilyScanTarget.PARTNER) }
    }

    override fun onClickScanChildQr() {
        updateState { copy(isQrScannerVisible = true, qrScanTarget = FamilyScanTarget.CHILD) }
    }

    override fun onDismissQrScanner() {
        updateState { copy(isQrScannerVisible = false, qrScanTarget = null) }
    }

    override fun onQrCodeScanned(code: String) {
        val trimmed = code.trim()
        val target = state.value.qrScanTarget
        updateState { copy(isQrScannerVisible = false, qrScanTarget = null) }
        if (trimmed.isBlank()) return

        when (target) {
            FamilyScanTarget.PARTNER -> {
                updateState { copy(partnerQuery = trimmed, partnerError = null) }
                searchPartnerByCode(trimmed)
            }
            FamilyScanTarget.CHILD -> {
                updateState { copy(childQuery = trimmed, childError = null) }
                searchChildByCode(trimmed)
            }
            null -> Unit
        }
    }

    // Upload & Bottom Sheet
    override fun onClickUpload(target: UploadTarget) {
        updateState { copy(isUploadBottomSheetVisible = true, activeUploadTarget = target) }
    }

    override fun onDismissUploadBottomSheet() {
        updateState { copy(isUploadBottomSheetVisible = false) }
    }

    override fun onDismissImageViewer() {
        updateState { copy(isImageViewerVisible = false, activeImageViewerModel = null) }
    }

    override fun onDismissPdfViewer() {
        downloadPdfJob?.cancel()
        downloadPdfJob = null
        updateState { copy(isPdfViewerVisible = false, isPdfViewerLoading = false, isPdfViewerError = false, activePdfBytes = null) }
    }

    override fun onRetryPdfViewer() {
        val target = lastClickedPdfTarget ?: return
        val fileName = when (target) {
            UploadTarget.IDENTITY_CERTIFICATE -> state.value.identityCertificateFileName
            UploadTarget.ORDINATION_CERTIFICATE -> state.value.ordinationCertificateFileName
            else -> null
        }
        if (!fileName.isNullOrBlank()) {
            downloadPdf(fileName = fileName, target = target)
        }
    }

    override fun onClickOrdinationCertificate() {
        val bytes = state.value.ordinationCertificateBytes
        val fileName = state.value.ordinationCertificateFileName
        val isPdf = fileName?.endsWith(".pdf", ignoreCase = true) == true
        if (bytes != null) {
            if (isPdf) {
                updateState { copy(isPdfViewerVisible = true, isPdfViewerLoading = false, isPdfViewerError = false, activePdfBytes = bytes) }
            } else {
                updateState { copy(isImageViewerVisible = true, activeImageViewerModel = bytes) }
            }
        } else if (!fileName.isNullOrBlank()) {
            if (isPdf) {
                lastClickedPdfTarget = UploadTarget.ORDINATION_CERTIFICATE
                downloadPdf(fileName = fileName, target = UploadTarget.ORDINATION_CERTIFICATE)
            } else {
                updateState { copy(isImageViewerVisible = true, activeImageViewerModel = fileName) }
            }
        }
    }

    override fun onClickIdentityCertificate() {
        val bytes = state.value.identityCertificateBytes
        val fileName = state.value.identityCertificateFileName
        val isPdf = fileName?.endsWith(".pdf", ignoreCase = true) == true
        if (bytes != null) {
            if (isPdf) {
                updateState { copy(isPdfViewerVisible = true, isPdfViewerLoading = false, isPdfViewerError = false, activePdfBytes = bytes) }
            } else {
                updateState { copy(isImageViewerVisible = true, activeImageViewerModel = bytes) }
            }
        } else if (!fileName.isNullOrBlank()) {
            if (isPdf) {
                lastClickedPdfTarget = UploadTarget.IDENTITY_CERTIFICATE
                downloadPdf(fileName = fileName, target = UploadTarget.IDENTITY_CERTIFICATE)
            } else {
                updateState { copy(isImageViewerVisible = true, activeImageViewerModel = fileName) }
            }
        }
    }

    private fun downloadPdf(fileName: String, target: UploadTarget) {
        downloadPdfJob?.cancel()
        downloadPdfJob = tryToCall(
            onStart = {
                updateState {
                    copy(
                        isPdfViewerVisible = true,
                        isPdfViewerLoading = true,
                        isPdfViewerError = false,
                        activePdfBytes = null
                    )
                }
            },
            block = { profileRepository.downloadFile(fileName) },
            onSuccess = { downloadedBytes ->
                val safeBytes = downloadedBytes.toSafeByteArray()
                updateState {
                    when (target) {
                        UploadTarget.IDENTITY_CERTIFICATE -> copy(
                            identityCertificateBytes = safeBytes,
                            isPdfViewerVisible = true,
                            isPdfViewerLoading = false,
                            isPdfViewerError = false,
                            activePdfBytes = safeBytes
                        )
                        UploadTarget.ORDINATION_CERTIFICATE -> copy(
                            ordinationCertificateBytes = safeBytes,
                            isPdfViewerVisible = true,
                            isPdfViewerLoading = false,
                            isPdfViewerError = false,
                            activePdfBytes = safeBytes
                        )
                        else -> copy(
                            isPdfViewerVisible = true,
                            isPdfViewerLoading = false,
                            isPdfViewerError = false,
                            activePdfBytes = safeBytes
                        )
                    }
                }
            },
            onError = { _ ->
                updateState { copy(isPdfViewerLoading = false, isPdfViewerError = true) }
            }
        )
    }

    private suspend fun processFile(
        rawBytes: ByteArray,
        defaultFileName: String? = null,
        onProcessed: (SafeByteArray, String) -> Unit
    ) {
        val processedBytes = compressImage(rawBytes)
        if (!validateFileSizes(processedBytes)) {
            showSnackBar(
                title = UiText.StringRes(Res.string.error_occurred),
                message = UiText.StringRes(Res.string.file_size_exceeded_limit),
                isSuccess = false
            )
            return
        }
        val fileName = defaultFileName ?: generateScannedFileName(processedBytes)
        onProcessed(processedBytes.toSafeByteArray(), fileName)
    }

    fun onFileOptionPicked(option: FilePickOption) {
        val target = state.value.activeUploadTarget ?: return
        if (option == FilePickOption.VIEW) {
            updateState { copy(isImageViewerVisible = true, activeImageViewerModel = imageBytes ?: imageUrl) }
            return
        }
        if (option == FilePickOption.CAMERA) {
            if (target == UploadTarget.PROFILE_PHOTO) {
                launch {
                    val file = FileKit.openCameraPicker(type = FileKitCameraType.Photo) ?: return@launch
                    processFile(file.readBytes(), file.name) { safeBytes, fileName ->
                        onSelectImageBytes(target, safeBytes, fileName)
                    }
                }
            } else {
                updateState {
                    copy(shouldOpenDocumentScanner = true)
                }
            }
            return
        }
        if (option == FilePickOption.DELETE) {
            when (target) {
                UploadTarget.PROFILE_PHOTO -> updateState { copy(imageBytes = null, imageUrl = null) }
                UploadTarget.ORDINATION_CERTIFICATE -> updateState {
                    copy(
                        ordinationCertificateBytes = null,
                        ordinationCertificateFileName = null
                    )
                }
                UploadTarget.IDENTITY_CERTIFICATE -> updateState {
                    copy(
                        identityCertificateBytes = null,
                        identityCertificateFileName = null,
                        identityCertificateError = null
                    )
                }
            }
            return
        }
        launch {
            val file = when (option) {
                FilePickOption.GALLERY -> FileKit.openFilePicker(
                    type = FileKitType.Image,
                    mode = FileKitMode.Single
                )

                FilePickOption.FILES -> FileKit.openFilePicker(
                    type = FileKitType.File(
                        extensions = listOf("pdf", "png", "jpg", "jpeg", "webp")
                    ),
                    mode = FileKitMode.Single
                )

                FilePickOption.CAMERA, FilePickOption.VIEW, FilePickOption.DELETE -> null
            }
            if (file == null) return@launch
            processFile(file.readBytes(), file.name) { safeBytes, fileName ->
                onSelectImageBytes(target, safeBytes, fileName)
            }
        }
    }

    override fun onDocumentScannerOpened() {
        updateState { copy(shouldOpenDocumentScanner = false) }
    }

    override fun onDocumentScanned(bytes: ByteArray?) {
        val target = state.value.activeUploadTarget
        updateState { copy(activeUploadTarget = null) }
        if (bytes == null || target == null) return
        launch {
            processFile(bytes) { safeBytes, fileName ->
                onSelectImageBytes(target, safeBytes, fileName)
            }
        }
    }

    override fun onSelectImageBytes(target: UploadTarget, bytes: SafeByteArray?, fileName: String?) {
        when (target) {
            UploadTarget.PROFILE_PHOTO -> updateState { copy(imageBytes = bytes) }
            UploadTarget.ORDINATION_CERTIFICATE -> updateState {
                copy(
                    ordinationCertificateBytes = bytes,
                    ordinationCertificateFileName = fileName
                )
            }

            UploadTarget.IDENTITY_CERTIFICATE -> updateState {
                copy(
                    identityCertificateBytes = bytes,
                    identityCertificateFileName = fileName,
                    identityCertificateError = null
                )
            }
        }
    }

    // Step 5: Verify
    private fun initiateWhatsAppStep5() {
        tryToCall(
            block = { registerRepository.initiateWhatsAppVerification(state.value.phone) },
            onSuccess = { res ->
                whatsappToken = res.token
                updateState { copy(whatsAppDeepLink = res.deepLink, currentStep = 5) }
            },
            onError = { throwable ->
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_verify_whatsapp),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onClickVerifyWhatsApp() {
        // Handled in UI layer via LocalUriHandler
    }

    override fun onClickCheckWhatsAppStatus() {
        val token = whatsappToken
        if (token != null) {
            tryToCall(
                onStart = { updateState { copy(actionButtonState = AppButtonState.Loading) } },
                block = {
                    registerRepository.getWhatsAppStatus(token)
                    resetTo(PendingApprovalRoute)
                },
                onSuccess = {},
                onError = { throwable ->
                    showSnackBar(
                        title = UiText.StringRes(Res.string.failed_to_verify_whatsapp),
                        message = getLocalizedErrorMessage(throwable),
                        isSuccess = false
                    )
                },
                onEnd = { updateState { copy(actionButtonState = AppButtonState.Enabled) } }
            )
        }
    }

    override fun onRefresh() {
        updateState {
            RegisterScreenState(
                isRefreshing = true
            )
        }
        priestsPaginator.reset()
        ranksPaginator.reset()
        stagesPaginator.reset()
        checkAndLoadPendingRegistration()
    }

    override fun onReactivatePasswordChange(value: String) {
        updateState { copy(reactivatePassword = value) }
    }

    override fun onToggleReactivatePasswordVisibility() {
        updateState { copy(isReactivatePasswordVisible = !isReactivatePasswordVisible) }
    }

    override fun onDismissReactivateSheet() {
        updateState { copy(isReactivateSheetVisible = false) }
    }

    override fun onConfirmReactivate() {
        val nationalId = state.value.nationalId.trim()
        val password = state.value.reactivatePassword.trim()
        if (password.isBlank() || nationalId.isBlank()) return

        tryToCall(
            onStart = { updateState { copy(reactivateButtonState = AppButtonState.Loading) } },
            block = {
                authenticationRepository.reactivateAccount(nationalId, password)
                profileRepository.getRegistrationProfile()
            },
            onSuccess = { profile ->
                updateState {
                    copy(
                        isReactivateSheetVisible = false,
                        reactivateButtonState = AppButtonState.Enabled
                    )
                }
                showSnackBar(
                    title = UiText.StringRes(Res.string.account_reactivated_successfully),
                    isSuccess = true
                )
                when (profile.status) {
                    UserStatus.PENDING_APPROVAL -> resetTo(PendingApprovalRoute, forceNavigate = true)
                    UserStatus.APPROVED -> resetTo(ProfileRoute, forceNavigate = true)
                    else -> resetTo(ProfileRoute, forceNavigate = true)
                }
            },
            onError = { throwable ->
                updateState { copy(reactivateButtonState = AppButtonState.Enabled) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_reactivate_account),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onClickForgotPasswordFromReactivate() {
        updateState { copy(isReactivateSheetVisible = false) }
        navigate(ForgotPasswordRoute(key = state.value.nationalId))
    }
}
