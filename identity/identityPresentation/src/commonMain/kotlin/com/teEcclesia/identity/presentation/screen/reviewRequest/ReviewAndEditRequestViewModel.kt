package com.teEcclesia.identity.presentation.screen.reviewRequest

import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.compressImage
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.identity.api.AttendanceHistoryRoute
import com.teEcclesia.identity.api.ViewProfileDetailsRoute
import com.teEcclesia.identity.domain.model.ApproveUserRequest
import com.teEcclesia.identity.domain.model.DeaconsSchoolRecordRequest
import com.teEcclesia.identity.domain.model.DeaconsSchoolStatus
import com.teEcclesia.identity.domain.model.Gender
import com.teEcclesia.identity.domain.model.Priest
import com.teEcclesia.identity.domain.model.ShamamsaStudyStatus
import com.teEcclesia.identity.domain.model.UserSummary
import com.teEcclesia.identity.domain.repository.ProfileRepository
import com.teEcclesia.identity.domain.repository.RegisterRepository
import com.teEcclesia.identity.domain.service.AuthorizationService
import com.teEcclesia.identity.presentation.shared.model.FamilyScanTarget
import com.teEcclesia.identity.presentation.screen.register.UploadTarget
import com.teEcclesia.identity.presentation.screen.register.components.FilePickOption
import com.teEcclesia.identity.presentation.screen.requests.RegistrationRequestsViewModel.Companion.HANDLED_USER_ID
import com.teEcclesia.identity.presentation.util.generateScannedFileName
import com.teEcclesia.identity.presentation.util.toPagedData
import com.teEcclesia.identity.presentation.util.toUiText
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.lookups.domain.repository.LookupRepository
import com.teEcclesia.shared.domain.model.SafeByteArray
import com.teEcclesia.shared.domain.model.UserRole
import com.teEcclesia.shared.domain.model.toSafeByteArray
import com.teEcclesia.shared.domain.utils.PageQuery
import com.teEcclesia.shared.domain.utils.validation.getNationalIdValidationError
import com.teEcclesia.shared.domain.utils.validation.getPasswordValidationError
import com.teEcclesia.shared.domain.utils.validation.isMaleFromEgyptianNationalId
import com.teEcclesia.shared.domain.utils.validation.isValidApartmentInput
import com.teEcclesia.shared.domain.utils.validation.isValidBuildingNoInput
import com.teEcclesia.shared.domain.utils.validation.isValidCodeFormat
import com.teEcclesia.shared.domain.utils.validation.isValidCodeInput
import com.teEcclesia.shared.domain.utils.validation.isValidEmailInput
import com.teEcclesia.shared.domain.utils.validation.isValidFinalEmail
import com.teEcclesia.shared.domain.utils.validation.isValidFloorInput
import com.teEcclesia.shared.domain.utils.validation.isValidNationalIdInput
import com.teEcclesia.shared.domain.utils.validation.isValidPhoneInput
import com.teEcclesia.shared.domain.utils.validation.validateArabicNameWithSpaces
import com.teEcclesia.shared.domain.utils.validation.validateFileSizes
import com.teEcclesia.shared.domain.utils.validation.validatePhone
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitCameraType
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openCameraPicker
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.error_child_already_added
import teecclesia.designsystem.generated.resources.error_forgot_to_click_plus_child
import teecclesia.designsystem.generated.resources.error_forgot_to_click_plus_partner
import teecclesia.designsystem.generated.resources.error_occurred
import teecclesia.designsystem.generated.resources.failed_to_approve_request
import teecclesia.designsystem.generated.resources.failed_to_load_request
import teecclesia.designsystem.generated.resources.failed_to_reject_request
import teecclesia.designsystem.generated.resources.failed_to_search_child
import teecclesia.designsystem.generated.resources.failed_to_search_partner
import teecclesia.designsystem.generated.resources.field_required
import teecclesia.designsystem.generated.resources.file_size_exceeded_limit
import teecclesia.designsystem.generated.resources.invalid_arabic_name
import teecclesia.designsystem.generated.resources.invalid_code_format
import teecclesia.designsystem.generated.resources.invalid_email_format
import teecclesia.designsystem.generated.resources.invalid_home_phone_format
import com.teEcclesia.shared.domain.config.AppFlavorConfig
import kotlinx.coroutines.Job
import teecclesia.designsystem.generated.resources.invalid_phone_format
import teecclesia.designsystem.generated.resources.invalid_year_format
import teecclesia.designsystem.generated.resources.user_created_successfully
import com.teEcclesia.shared.domain.utils.removeEgyptCountryCode

class ReviewAndEditRequestViewModel(
    private val userId: String? = null,
    private val isFromSearch: Boolean = false,
    private val profileRepository: ProfileRepository,
    private val registerRepository: RegisterRepository,
    private val lookupRepository: LookupRepository,
    private val authorizationService: AuthorizationService,
    private val appFlavorConfig: AppFlavorConfig
) : BaseViewModel<ReviewAndEditRequestUiState>(ReviewAndEditRequestUiState(userId = userId ?: "", isReadOnlyMode = isFromSearch)),
    ReviewAndEditRequestInteractionListener {

    private var downloadPdfJob: Job? = null
    private var lastClickedPdfTarget: UploadTarget? = null

    private val priestsPaginator = createPaginator(
        loadPage = { page ->
            registerRepository.getConfessionPriests(PageQuery(page = page, size = 20)).toPagedData()
        },
        onSuccess = { items ->
            updateState { current ->
                current.copy(
                    confessionPriests = current.confessionPriests + items.data,
                    isPriestLoadFailed = false
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { it.copy(isPriestLoading = loading) }
        },
        onReset = {
            updateState { it.copy(confessionPriests = emptyList(), isPriestLoadFailed = false) }
        },
        onError = { _ ->
            updateState { it.copy(isPriestLoadFailed = true) }
        }
    )

    private var callerRole: UserRole? = null
    private var callerCanApproveRequests: Boolean = false
    private var callerResponsibleStageIds: List<Long> = emptyList()
    private var callerResponsibleYearIds: List<Long> = emptyList()
    private var rawEducationalStages: List<LookupResponse> = emptyList()

    private val stagesPaginator = createPaginator(
        loadPage = { page ->
            lookupRepository.getEducationalStages(
                pageQuery = PageQuery(page = page, size = 20),
                forRole = state.value.selectedRole
            ).toPagedData()
        },
        onSuccess = { items ->
            rawEducationalStages = rawEducationalStages + items.data
            updateState { it.copy(isStageEndReached = items.isLastPage, isStageLoadFailed = false) }
            filterAndApplyEducationalStages()
        },
        onLoadUpdated = { loading ->
            updateState { it.copy(isStageLoading = loading) }
        },
        onReset = {
            rawEducationalStages = emptyList()
            updateState { it.copy(educationalStages = emptyList(), isStageLoadFailed = false) }
        },
        onError = { _ ->
            updateState { it.copy(isStageLoadFailed = true) }
        }
    )

    private val ranksPaginator = createPaginator(
        loadPage = { page ->
            lookupRepository.getRanks(PageQuery(page = page, size = 20)).toPagedData()
        },
        onSuccess = { items ->
            updateState { current ->
                current.copy(
                    ranks = current.ranks + items.data,
                    isRankLoadFailed = false
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { it.copy(isRankLoading = loading) }
        },
        onReset = {
            updateState { it.copy(ranks = emptyList(), isRankLoadFailed = false) }
        },
        onError = { _ ->
            updateState { it.copy(isRankLoadFailed = true) }
        }
    )

    private val deaconsLevelsPaginator = createPaginator(
        loadPage = { page ->
            lookupRepository.getDeaconsSchoolLevels(
                query = state.value.deaconsLevelsSearchQuery,
                pageQuery = PageQuery(page = page, size = 20)
            ).toPagedData()
        },
        onSuccess = { items ->
            updateState { current ->
                current.copy(
                    deaconsSchoolLevels = current.deaconsSchoolLevels + items.data,
                    isDeaconsLevelsLoadFailed = false
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { it.copy(isDeaconsLevelsLoading = loading) }
        },
        onReset = {
            updateState { it.copy(deaconsSchoolLevels = emptyList(), isDeaconsLevelsLoadFailed = false) }
        },
        onError = { _ ->
            updateState { it.copy(isDeaconsLevelsLoadFailed = true) }
        }
    )

    private val deaconsYearsPaginator = createPaginator(
        loadPage = { page ->
            lookupRepository.getDeaconsSchoolYears(
                query = state.value.deaconsYearsSearchQuery,
                pageQuery = PageQuery(page = page, size = 20)
            ).toPagedData()
        },
        onSuccess = { items ->
            updateState { current ->
                current.copy(
                    deaconsSchoolYears = current.deaconsSchoolYears + items.data,
                    isDeaconsYearsLoadFailed = false
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { it.copy(isDeaconsYearsLoading = loading) }
        },
        onReset = {
            updateState { it.copy(deaconsSchoolYears = emptyList(), isDeaconsYearsLoadFailed = false) }
        },
        onError = { _ ->
            updateState { it.copy(isDeaconsYearsLoadFailed = true) }
        }
    )

    private fun updateDerivedProperties(current: ReviewAndEditRequestUiState): ReviewAndEditRequestUiState {
        val allAvailableYears = current.educationalStages.flatMap { stage ->
            stage.subItems.map { year ->
                year.copy(name = "${stage.name}, ${year.name}")
            }
        }.distinctBy { it.id }

        val fullServantStage = current.educationalStages.find { it.id == current.servantEducationalStage?.id } ?: current.servantEducationalStage
        val servantAvailableYears = fullServantStage?.subItems ?: emptyList()

        val fullStudentStage = current.educationalStages.find { it.id == current.studentEducationalStage?.id } ?: current.studentEducationalStage
        
        var canEdit = false
        if (current.userId.isBlank()) {
            if (callerRole == UserRole.ADMIN) {
                canEdit = true
            } else if (callerRole == UserRole.KHADEM) {
                canEdit = callerResponsibleStageIds.isNotEmpty() || callerResponsibleYearIds.isNotEmpty()
            }
        } else if (callerRole == UserRole.ADMIN) {
            canEdit = true
        } else if (callerRole == UserRole.KHADEM) {
            if (current.isUpdateMode) {
                if (current.selectedRole == UserRole.MAKHDOOM) {
                    val targetStageId = current.studentEducationalStage?.id
                    val targetYearId = current.studentEducationalYear?.id
                    val isRespForStageOrYear = (targetStageId != null && callerResponsibleStageIds.contains(targetStageId)) ||
                            (targetYearId != null && callerResponsibleYearIds.contains(targetYearId))
                    canEdit = isRespForStageOrYear
                } else {
                    canEdit = false
                }
            } else {
                canEdit = callerCanApproveRequests
            }
        }

        return current.copy(
            allAvailableYearsForPermissions = allAvailableYears,
            servantAvailableYears = servantAvailableYears,
            studentEducationalStage = fullStudentStage,
            servantEducationalStage = fullServantStage,
            canEditUser = canEdit
        )
    }

    private fun filterAndApplyEducationalStages() {
        val targetRole = state.value.selectedRole
        val stagesForApplicant = if (targetRole == UserRole.MAKHDOOM) {
            rawEducationalStages.filter { !it.isKhademOnly }
        } else {
            rawEducationalStages
        }

        val filtered = if (callerRole == UserRole.KHADEM) {
            stagesForApplicant.mapNotNull { stage ->
                val isStageResp = callerResponsibleStageIds.contains(stage.id)
                val respYears = stage.subItems.filter { year ->
                    callerResponsibleYearIds.contains(year.id)
                }

                if (isStageResp) {
                    stage
                } else if (respYears.isNotEmpty()) {
                    stage.copy(subItems = respYears)
                } else null
            }
        } else {
            stagesForApplicant
        }

        updateState { current ->
            updateDerivedProperties(current.copy(educationalStages = filtered))
        }
    }

    private fun loadCallerProfile() {
        callerRole = authorizationService.getUserRole()
        callerCanApproveRequests = authorizationService.canApproveRequests()
        callerResponsibleStageIds = authorizationService.getResponsibleStageIds()
        callerResponsibleYearIds = authorizationService.getResponsibleYearIds()
        filterAndApplyEducationalStages()
        val isAdmin = callerRole == UserRole.ADMIN
        updateState {
            it.copy(
                isLoading = if (userId.isNullOrBlank()) false else it.isLoading,
                isAdmin = isAdmin,
                isRoleEditable = if (it.isUpdateMode) isAdmin else it.isRoleEditable
            )
        }
    }

    init {
        updateState {
            it.copy(
                isUpdateMode = isFromSearch && userId.isNotBlank(),
                isIdentityDocumentUploadEnabled = appFlavorConfig.isIdentityDocumentUploadEnabled
            )
        }

        if (!userId.isNullOrBlank()) {
            loadRequestDetails()
        } else {
            updateState {
                it.copy(
                    selectedRole = UserRole.MAKHDOOM,
                    isRoleEditable = false
                )
            }
        }
        loadCallerProfile()
        loadConfessionPriests()
        loadEducationalStages()
        loadRanks()
    }

    private fun loadRequestDetails() {
        val uid = userId ?: return
        updateState { it.copy(isLoading = !it.isRefreshing) }
        tryToCall(
            block = { profileRepository.getUserProfile(uid) },
            onSuccess = { profile ->
                val preloadedFatherPhone = profile.makhdoomProfile?.fatherPhone?.removeEgyptCountryCode() ?: ""
                val preloadedFatherWhatsapp = profile.makhdoomProfile?.fatherWhatsapp?.removeEgyptCountryCode() ?: ""
                val isFatherSame = preloadedFatherWhatsapp.isBlank() || preloadedFatherWhatsapp == preloadedFatherPhone

                val preloadedMotherPhone = profile.makhdoomProfile?.motherPhone?.removeEgyptCountryCode() ?: ""
                val preloadedMotherWhatsapp = profile.makhdoomProfile?.motherWhatsapp?.removeEgyptCountryCode() ?: ""
                val isMotherSame = preloadedMotherWhatsapp.isBlank() || preloadedMotherWhatsapp == preloadedMotherPhone
                val cleanedExternalPriestPhone = profile.externalConfessionPhone.removeEgyptCountryCode()
                val cleanedPhone = profile.phone.removeEgyptCountryCode()
                val isMale = if (profile.gender == Gender.FEMALE) false else isMaleFromEgyptianNationalId(profile.nationalId) ?: (profile.gender == Gender.MALE)

                updateState {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        userProfile = profile,
                        code = profile.code,
                        imageUrl = profile.imageUrl,
                        firstName = profile.firstName,
                        secondName = profile.secondName,
                        thirdName = profile.thirdName,
                        lastName = profile.lastName,
                        displayName = profile.displayName,
                        nationalId = profile.nationalId,
                        job = profile.job,
                        isMale = isMale,
                        isFromAnotherChurch = profile.confessionPriest == null && profile.externalConfessionPriestName.isNotBlank(),
                        confessionPriestId = profile.confessionPriest?.id,
                        confessionPriestName = profile.confessionPriest?.name ?: profile.externalConfessionPriestName,
                        confessionPriestChurch = profile.externalConfessionChurch,
                        confessionPriestPhone = cleanedExternalPriestPhone,
                        phone = cleanedPhone,
                        homePhone = profile.homePhone.removePrefix("02"),
                        email = profile.email,
                        buildingNo = profile.buildingNo,
                        street = profile.street,
                        streetBranch = profile.streetBranch,
                        area = profile.area,
                        floor = profile.floor,
                        apartment = profile.apartment,
                        specialMark = profile.specialMark,
                        selectedRole = profile.role,
                        submittedAt = profile.createdAt.toString().replace("T", " ").take(16),

                        servantEducationalStage = profile.khademProfile?.educationalStage,
                        servantEducationalYear = profile.khademProfile?.educationalYear,
                        canApproveNewRequests = profile.khademProfile?.canApproveRequests ?: false,
                        canManageExams = profile.khademProfile?.canManageExams ?: false,
                        canManageAllExamLevels = profile.khademProfile?.canManageAllExamLevels ?: false,
                        responsibleDeaconsSchoolLevels = profile.khademProfile?.responsibleDeaconsSchoolLevels ?: emptyList(),
                        responsibleStages = profile.khademProfile?.responsibleStages ?: emptyList(),
                        responsibleYears = profile.khademProfile?.responsibleYears ?: emptyList(),
                        isStageEndReached = false,

                        selectedPartner = profile.parentProfile?.partner?.let { p ->
                            UserSummary(id = p.id, name = p.name, imageUrl = p.imageUrl, code = p.code ?: "")
                        },
                        selectedChildren = profile.parentProfile?.children?.map { c ->
                            UserSummary(id = c.id, name = c.name, imageUrl = c.imageUrl, code = c.code ?: "")
                        } ?: emptyList(),
                        isAlsoParent = (profile.role == UserRole.KHADEM || profile.role == UserRole.KAHEN) && profile.parentProfile != null,

                        kahenEducationalStages = profile.kahenProfile?.educationalStages ?: emptyList(),

                        studentEducationalStage = profile.makhdoomProfile?.educationalStage,
                        studentEducationalYear = profile.makhdoomProfile?.educationalYear,
                        shamamsaStatus = profile.makhdoomProfile?.shamamsaStudyStatus ?: ShamamsaStudyStatus.NO,
                        fatherPhone = preloadedFatherPhone,
                        fatherWhatsapp = if (profile.makhdoomProfile != null && isFatherSame && preloadedFatherWhatsapp.isBlank()) preloadedFatherPhone else preloadedFatherWhatsapp,
                        isFatherWhatsappSameAsPhone = if (profile.makhdoomProfile != null) isFatherSame else true,
                        motherPhone = preloadedMotherPhone,
                        motherWhatsapp = if (profile.makhdoomProfile != null && isMotherSame && preloadedMotherWhatsapp.isBlank()) preloadedMotherPhone else preloadedMotherWhatsapp,
                        isMotherWhatsappSameAsPhone = if (profile.makhdoomProfile != null) isMotherSame else true,
                        isFatherDeceased = profile.makhdoomProfile?.isFatherDeceased ?: false,
                        isMotherDeceased = profile.makhdoomProfile?.isMotherDeceased ?: false,

                        isOrdained = if (isMale) profile.ordinationProfile != null else false,
                        selectedRank = if (isMale) profile.ordinationProfile?.rank else null,
                        isOrdainedInThisChurch = if (isMale) !(profile.ordinationProfile?.isOrdinationInAnotherChurch ?: false) else false,
                        ordinationYear = if (isMale) profile.ordinationProfile?.ordinationYear?.toString() ?: "" else "",
                        bishopName = if (isMale) profile.ordinationProfile?.bishopName ?: "" else "",
                        ordinationPlace = if (isMale) profile.ordinationProfile?.ordinationPlace ?: "" else "",
                        ordinationCertificateFileName = if (isMale) profile.ordinationProfile?.certificateImageUrl else null,
                        identityCertificateFileName = profile.identityDocumentImageUrl,

                        actionTakenAt = profile.actionTakenAt?.replace("T", " ")?.take(16),
                        actionTakenByName = profile.actionTakenBy?.name.orEmpty(),
                        actionTakenByUserCode = profile.actionTakenBy?.code.orEmpty(),
                        isEnrolledInDeaconSchool = profile.deaconsSchoolRecord?.enrolled ?: false,
                        isDeaconSchoolPaid = profile.deaconsSchoolRecord?.paid ?: false,
                        deaconSchoolPaidAmount = profile.deaconsSchoolRecord?.paidAmount?.let { amt ->
                            if (amt == amt.toLong().toDouble()) amt.toLong().toString() else amt.toString()
                        } ?: "",
                        deaconSchoolStatus = profile.deaconsSchoolRecord?.status ?: DeaconsSchoolStatus.PENDING,
                        selectedDeaconsSchoolLevel = profile.deaconsSchoolLevel,
                        selectedDeaconsSchoolYear = profile.deaconsSchoolYear,
                        deaconsYearsCounter = profile.deaconsYearsCounter ?: 0
                    ).let { state -> updateDerivedProperties(state) }
                }
                val ordinationUrl = if (isMale != false) profile.ordinationProfile?.certificateImageUrl else null
                if (!ordinationUrl.isNullOrBlank() && ordinationUrl.endsWith(".pdf", ignoreCase = true)) {
                    tryToCall(
                        block = { profileRepository.downloadFile(ordinationUrl) },
                        onSuccess = { bytes ->
                            updateState { it.copy(ordinationCertificateBytes = bytes.toSafeByteArray()) }
                        },
                        onError = {}
                    )
                }
                val identityUrl = profile.identityDocumentImageUrl
                if (!identityUrl.isNullOrBlank() && identityUrl.endsWith(".pdf", ignoreCase = true)) {
                    tryToCall(
                        block = { profileRepository.downloadFile(identityUrl) },
                        onSuccess = { bytes ->
                            updateState { it.copy(identityCertificateBytes = bytes.toSafeByteArray()) }
                        },
                        onError = {}
                    )
                }
                loadEducationalStages()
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

    private fun loadConfessionPriests() {
        priestsPaginator.reset()
    }

    private fun loadEducationalStages() {
        stagesPaginator.reset()
    }

    private fun loadRanks() {
        ranksPaginator.reset()
    }

    override fun onLoadNextPriests() {
        updateState { it.copy(isPriestLoadFailed = false) }
        priestsPaginator.loadNextItems()
    }

    override fun onRetryLoadPriests() {
        updateState { it.copy(isPriestLoadFailed = false) }
        priestsPaginator.reset()
    }

    override fun onRetryLoadAreas() {
        updateState { it.copy(isAreaLoadFailed = false) }
        searchAreas(state.value.area)
    }

    fun validateStep1(): Boolean {
        val s = state.value
        val codeError = if (s.code.isNotBlank() && !isValidCodeFormat(s.code)) {
            UiText.StringRes(Res.string.invalid_code_format)
        } else null

        val firstNameError = if (s.firstName.isBlank()) {
            UiText.StringRes(Res.string.field_required)
        } else if (!validateArabicNameWithSpaces(s.firstName)) {
            UiText.StringRes(Res.string.invalid_arabic_name)
        } else null

        val secondNameError = if (s.secondName.isBlank()) {
            UiText.StringRes(Res.string.field_required)
        } else if (!validateArabicNameWithSpaces(s.secondName)) {
            UiText.StringRes(Res.string.invalid_arabic_name)
        } else null

        val thirdNameError = if (s.thirdName.isBlank()) {
            UiText.StringRes(Res.string.field_required)
        } else if (!validateArabicNameWithSpaces(s.thirdName)) {
            UiText.StringRes(Res.string.invalid_arabic_name)
        } else null

        val lastNameError = if (s.lastName.isBlank()) {
            UiText.StringRes(Res.string.field_required)
        } else if (!validateArabicNameWithSpaces(s.lastName)) {
            UiText.StringRes(Res.string.invalid_arabic_name)
        } else null

        val displayNameError = if (s.displayName.isBlank()) {
            UiText.StringRes(Res.string.field_required)
        } else null

        val nationalIdError = getNationalIdValidationError(s.nationalId)?.toUiText()
        val isMale = isMaleFromEgyptianNationalId(s.nationalId)

        val confessionPriestErr =
            if (!s.isFromAnotherChurch && s.selectedConfessionPriest == null && s.confessionPriestName.isBlank()) UiText.StringRes(Res.string.field_required) else null
        val externalNameErr =
            if (s.isFromAnotherChurch && s.confessionPriestName.isBlank()) UiText.StringRes(Res.string.field_required) else null
        val externalChurchErr =
            if (s.isFromAnotherChurch && s.confessionPriestChurch.isBlank()) UiText.StringRes(Res.string.field_required) else null
        val externalPhoneErr =
            if (s.isFromAnotherChurch && !validatePhone(s.confessionPriestPhone)) UiText.StringRes(Res.string.invalid_phone_format) else null

        val phoneErr = if (validatePhone(s.phone)) null else UiText.StringRes(Res.string.invalid_phone_format)
        val homePhoneErr = if (s.homePhone.isBlank() || s.homePhone.length == 8) null else UiText.StringRes(Res.string.invalid_home_phone_format)
        val emailErr = if (s.email.isBlank() || isValidFinalEmail(s.email)) null else UiText.StringRes(Res.string.invalid_email_format)
        val passErr = if (s.isUpdateMode && s.password.isNotBlank()) getPasswordValidationError(s.password)?.toUiText() else null

        val buildingErr = if (s.buildingNo.isNotBlank()) null else UiText.StringRes(Res.string.field_required)
        val streetErr = if (s.street.isNotBlank()) null else UiText.StringRes(Res.string.field_required)
        val areaErr = if (s.area.isNotBlank()) null else UiText.StringRes(Res.string.field_required)
        val floorErr = if (s.floor.isNotBlank()) null else UiText.StringRes(Res.string.field_required)
        val markErr = if (s.specialMark.isNotBlank()) null else UiText.StringRes(Res.string.field_required)

        val hasError = listOfNotNull(
            codeError,
            firstNameError,
            secondNameError,
            thirdNameError,
            lastNameError,
            displayNameError,
            nationalIdError,
            confessionPriestErr,
            externalNameErr,
            externalChurchErr,
            externalPhoneErr,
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
            it.copy(
                codeError = codeError,
                firstNameError = firstNameError,
                secondNameError = secondNameError,
                thirdNameError = thirdNameError,
                lastNameError = lastNameError,
                displayNameError = displayNameError,
                nationalIdError = nationalIdError,
                isMale = isMale,
                isOrdained = if (isMale == false) false else it.isOrdained,
                confessionPriestError = confessionPriestErr,
                externalPriestNameError = externalNameErr,
                externalPriestChurchError = externalChurchErr,
                externalPriestPhoneError = externalPhoneErr,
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

        return !hasError
    }

    fun validateStep2(): Boolean {
        val s = state.value
        val rankErr = if (s.isMale != false && s.isOrdained && s.selectedRank == null) UiText.StringRes(Res.string.field_required) else null
        val bishopNameErr = if (s.isMale != false && s.isOrdained && s.bishopName.isBlank()) UiText.StringRes(Res.string.field_required) else null
        val ordinationPlaceErr = if (s.isMale != false && s.isOrdained && !s.isOrdainedInThisChurch && s.ordinationPlace.isBlank()) UiText.StringRes(Res.string.field_required) else null
        val ordinationYearErr = if (s.isMale != false && s.isOrdained && s.ordinationYear.isNotBlank()) {
            if (s.ordinationYear.length != 4 || !s.ordinationYear.all { it.isDigit() }) {
                UiText.StringRes(Res.string.invalid_year_format)
            } else null
        } else null

        val isValid = when (s.selectedRole) {
            UserRole.KHADEM -> {
                val stageErr = if (s.servantEducationalStage == null) UiText.StringRes(Res.string.field_required) else null
                val yearErr = if (s.servantEducationalStage?.subItems?.isNotEmpty() == true && s.servantEducationalYear == null) UiText.StringRes(Res.string.field_required) else null
                val examLevelsErr = if (s.isAdmin && s.canManageExams && !s.canManageAllExamLevels && s.responsibleDeaconsSchoolLevels.isEmpty()) {
                    UiText.StringRes(Res.string.field_required)
                } else null
                val hasError = listOfNotNull(stageErr, yearErr, examLevelsErr, rankErr, bishopNameErr, ordinationPlaceErr, ordinationYearErr).isNotEmpty()
                updateState {
                    it.copy(
                        stageError = stageErr,
                        yearError = yearErr,
                        examLevelsError = examLevelsErr,
                        rankError = rankErr,
                        bishopNameError = bishopNameErr,
                        ordinationPlaceError = ordinationPlaceErr,
                        ordinationYearError = ordinationYearErr
                    )
                }
                !hasError
            }

            UserRole.MAKHDOOM -> {
                val stageErr = if (s.studentEducationalStage == null) UiText.StringRes(Res.string.field_required) else null
                val yearErr = if (!s.studentEducationalStage?.subItems.isNullOrEmpty() && s.studentEducationalYear == null) {
                    UiText.StringRes(Res.string.field_required)
                } else null

                val fatherPhoneErr = if (!s.isFatherDeceased && s.fatherPhone.isNotBlank() && !validatePhone(s.fatherPhone)) {
                    UiText.StringRes(Res.string.invalid_phone_format)
                } else null

                val fatherWhatsappErr = if (!s.isFatherDeceased && !s.isFatherWhatsappSameAsPhone && s.fatherWhatsapp.isNotBlank() && !validatePhone(s.fatherWhatsapp)) {
                    UiText.StringRes(Res.string.invalid_phone_format)
                } else null

                val motherPhoneErr = if (!s.isMotherDeceased && s.motherPhone.isNotBlank() && !validatePhone(s.motherPhone)) {
                    UiText.StringRes(Res.string.invalid_phone_format)
                } else null

                val motherWhatsappErr = if (!s.isMotherDeceased && !s.isMotherWhatsappSameAsPhone && s.motherWhatsapp.isNotBlank() && !validatePhone(s.motherWhatsapp)) {
                    UiText.StringRes(Res.string.invalid_phone_format)
                } else null

                val hasError = listOfNotNull(
                    rankErr, bishopNameErr, ordinationPlaceErr, stageErr, yearErr, ordinationYearErr,
                    fatherPhoneErr, fatherWhatsappErr, motherPhoneErr, motherWhatsappErr
                ).isNotEmpty()

                updateState {
                    it.copy(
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
                !hasError
            }

            UserRole.KAHEN -> {
                val stageErr = if (s.kahenEducationalStages.isEmpty()) UiText.StringRes(Res.string.field_required) else null
                updateState { it.copy(stagesError = stageErr) }
                stageErr == null
            }

            UserRole.PARENT -> {
                val hasOrdinationError = listOfNotNull(rankErr, bishopNameErr, ordinationPlaceErr, ordinationYearErr).isNotEmpty()
                updateState {
                    it.copy(
                        rankError = rankErr,
                        bishopNameError = bishopNameErr,
                        ordinationPlaceError = ordinationPlaceErr,
                        ordinationYearError = ordinationYearErr
                    )
                }
                !hasOrdinationError
            }

            UserRole.ADMIN, UserRole.GUEST -> true
        }

        if (!isValid) return false

        val shouldCheckFamily = s.selectedRole == UserRole.PARENT || ((s.selectedRole == UserRole.KHADEM || s.selectedRole == UserRole.KAHEN) && s.isAlsoParent)
        if (shouldCheckFamily) {
            if (s.isPartnerLoading || s.isChildLoading) return false
            if (s.partnerQuery.isNotBlank() && s.selectedPartner == null) {
                showSnackBar(
                    title = UiText.StringRes(Res.string.error_forgot_to_click_plus_partner),
                    message = UiText.StringRes(Res.string.error_forgot_to_click_plus_partner),
                    isSuccess = false
                )
                return false
            }
            if (s.childQuery.isNotBlank()) {
                showSnackBar(
                    title = UiText.StringRes(Res.string.error_forgot_to_click_plus_child),
                    message = UiText.StringRes(Res.string.error_forgot_to_click_plus_child),
                    isSuccess = false
                )
                return false
            }
        }

        return true
    }

    override fun onClickBack() {
        popBackStack()
    }

    override fun onClickViewAttendanceHistory() {
        val name = state.value.fullName
        navigate(AttendanceHistoryRoute(userId = state.value.userId, userName = name))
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


    override fun onNextStep() {
        if (state.value.currentStep == 1 && !validateStep1()) return
        if (state.value.currentStep == 2 && !validateStep2()) return
        updateState { current ->
            if (current.currentStep < current.totalSteps) {
                current.copy(currentStep = current.currentStep + 1)
            } else {
                current
            }
        }
    }

    override fun onPreviousStep() {
        if (state.value.currentStep > 1) {
            updateState { current -> current.copy(currentStep = current.currentStep - 1) }
        } else {
            onClickBack()
        }
    }

    override fun onStepClicked(step: Int) {
        updateState { current ->
            if (step in 1..current.totalSteps) {
                current.copy(currentStep = step)
            } else {
                current
            }
        }
    }
    
    override fun onApproveRequest() {
        if (state.value.isSubmitting) return
        val isStep1Valid = validateStep1()
        val isStep2Valid = validateStep2()
        if (!isStep1Valid || !isStep2Valid) {
            if (!isStep1Valid) {
                updateState { it.copy(currentStep = 1) }
            }
            return
        }
        updateState { it.copy(isSubmitting = true) }

        val registerRequest = state.value.toRegisterRequest()
        val s = state.value

        if (!userId.isNullOrBlank()) {
            tryToCall(
                block = {
                    val customCode = s.code.ifBlank { null }
                    val request = ApproveUserRequest(
                        customCode = customCode,
                        updateProfileData = registerRequest,
                        deaconsSchoolRecord = if (s.selectedRole == UserRole.MAKHDOOM && s.isAdmin) {
                            DeaconsSchoolRecordRequest(
                                enrolled = s.isEnrolledInDeaconSchool,
                                paid = s.isDeaconSchoolPaid,
                                paidAmount = s.deaconSchoolPaidAmount.toDoubleOrNull() ?: 0.0,
                                status = s.deaconSchoolStatus
                            )
                        } else null,
                        deaconsSchoolLevelId = if (s.selectedRole == UserRole.MAKHDOOM && s.isAdmin && s.isEnrolledInDeaconSchool) s.selectedDeaconsSchoolLevel?.id else null,
                        deaconsSchoolYearId = if (s.selectedRole == UserRole.MAKHDOOM && s.isAdmin && s.isEnrolledInDeaconSchool) s.selectedDeaconsSchoolYear?.id else null,
                        deaconsYearsCounter = if (s.selectedRole == UserRole.MAKHDOOM && s.isAdmin && s.isEnrolledInDeaconSchool) s.deaconsYearsCounter else null,
                        deleteImage = s.imageBytes == null && s.imageUrl.isNullOrBlank(),
                        deleteIdentityDocument = s.identityCertificateBytes == null && s.identityCertificateFileName.isNullOrBlank(),
                        deleteOrdinationCertificate = if (s.isMale == false) true else (s.ordinationCertificateBytes == null && s.ordinationCertificateFileName.isNullOrBlank()),
                        deleteDeaconsSchoolLevel = s.selectedRole == UserRole.MAKHDOOM && s.isAdmin && s.selectedDeaconsSchoolLevel == null,
                        deleteDeaconsSchoolYear = s.selectedRole == UserRole.MAKHDOOM && s.isAdmin && s.selectedDeaconsSchoolYear == null
                    )
                    
                    if (isFromSearch) {
                        profileRepository.updateUser(
                            userId = userId,
                            request = request,
                            imageBytes = s.imageBytes?.bytes,
                            identityDocumentBytes = s.identityCertificateBytes?.bytes,
                            ordinationCertificateBytes = if (s.isMale != false) s.ordinationCertificateBytes?.bytes else null
                        )
                    } else {
                        profileRepository.approveUser(
                            userId = userId,
                            request = request,
                            imageBytes = s.imageBytes?.bytes,
                            identityDocumentBytes = s.identityCertificateBytes?.bytes,
                            ordinationCertificateBytes = if (s.isMale != false) s.ordinationCertificateBytes?.bytes else null
                        )
                    }
                },
                onSuccess = {
                    updateState { it.copy(isSubmitting = false) }
                    popBackStack(HANDLED_USER_ID to userId)
                },
                onError = { throwable ->
                    updateState { it.copy(isSubmitting = false) }
                    showSnackBar(
                        title = UiText.StringRes(Res.string.failed_to_approve_request),
                        message = getLocalizedErrorMessage(throwable),
                        isSuccess = false
                    )
                }
            )
        } else {
            tryToCall(
                block = {
                    profileRepository.createMakhdoomDirectly(
                        request = registerRequest,
                        imageBytes = s.imageBytes?.bytes,
                        identityDocumentBytes = s.identityCertificateBytes?.bytes
                    )
                },
                onSuccess = {
                    updateState { it.copy(isSubmitting = false) }
                    showSnackBar(
                        title = UiText.StringRes(Res.string.user_created_successfully),
                        message = UiText.StringRes(Res.string.user_created_successfully),
                        isSuccess = true
                    )
                    popBackStack(HANDLED_USER_ID to userId.orEmpty())
                },
                onError = { throwable ->
                    updateState { it.copy(isSubmitting = false) }
                    showSnackBar(
                        title = UiText.StringRes(Res.string.error_occurred),
                        message = getLocalizedErrorMessage(throwable),
                        isSuccess = false
                    )
                }
            )
        }
    }

    override fun onRejectRequest(reason: String) {
        val uid = userId ?: return
        if (reason.isBlank()) {
            updateState { it.copy(notesError = UiText.StringRes(Res.string.field_required)) }
            return
        }
        updateState { it.copy(isSubmitting = true, isRejectDialogVisible = false, notesError = null) }
        tryToCall(
            block = { profileRepository.rejectUser(uid, reason.trim()) },
            onSuccess = {
                updateState { it.copy(isSubmitting = false) }
                popBackStack(HANDLED_USER_ID to uid)
            },
            onError = { throwable ->
                updateState { it.copy(isSubmitting = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_reject_request),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onToggleRejectDialog(isVisible: Boolean) {
        updateState { it.copy(isRejectDialogVisible = isVisible) }
    }

    override fun onRefresh() {
        updateState { it.copy(isRefreshing = true) }
        if (!userId.isNullOrBlank()) {
            loadRequestDetails()
            loadConfessionPriests()
            loadEducationalStages()
            loadRanks()
        } else {
            loadConfessionPriests()
            loadEducationalStages()
            loadRanks()
            updateState { it.copy(isRefreshing = false) }
        }
    }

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
                updateState { it.copy(isPdfViewerVisible = true, isPdfViewerLoading = false, isPdfViewerError = false, activePdfBytes = bytes) }
            } else {
                updateState { it.copy(isImageViewerVisible = true, activeImageViewerModel = bytes) }
            }
        } else if (!fileName.isNullOrBlank()) {
            if (isPdf) {
                lastClickedPdfTarget = UploadTarget.ORDINATION_CERTIFICATE
                downloadPdf(fileName = fileName, target = UploadTarget.ORDINATION_CERTIFICATE)
            } else {
                updateState { it.copy(isImageViewerVisible = true, activeImageViewerModel = fileName) }
            }
        }
    }

    override fun onClickIdentityCertificate() {
        val bytes = state.value.identityCertificateBytes
        val fileName = state.value.identityCertificateFileName
        val isPdf = fileName?.endsWith(".pdf", ignoreCase = true) == true
        if (bytes != null) {
            if (isPdf) {
                updateState { it.copy(isPdfViewerVisible = true, isPdfViewerLoading = false, isPdfViewerError = false, activePdfBytes = bytes) }
            } else {
                updateState { it.copy(isImageViewerVisible = true, activeImageViewerModel = bytes) }
            }
        } else if (!fileName.isNullOrBlank()) {
            if (isPdf) {
                lastClickedPdfTarget = UploadTarget.IDENTITY_CERTIFICATE
                downloadPdf(fileName = fileName, target = UploadTarget.IDENTITY_CERTIFICATE)
            } else {
                updateState { it.copy(isImageViewerVisible = true, activeImageViewerModel = fileName) }
            }
        }
    }

    private fun downloadPdf(fileName: String, target: UploadTarget) {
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
            block = { profileRepository.downloadFile(fileName) },
            onSuccess = { downloadedBytes ->
                val safeBytes = downloadedBytes.toSafeByteArray()
                updateState {
                    when (target) {
                        UploadTarget.IDENTITY_CERTIFICATE -> it.copy(
                            identityCertificateBytes = safeBytes,
                            isPdfViewerVisible = true,
                            isPdfViewerLoading = false,
                            isPdfViewerError = false,
                            activePdfBytes = safeBytes
                        )
                        UploadTarget.ORDINATION_CERTIFICATE -> it.copy(
                            ordinationCertificateBytes = safeBytes,
                            isPdfViewerVisible = true,
                            isPdfViewerLoading = false,
                            isPdfViewerError = false,
                            activePdfBytes = safeBytes
                        )
                        else -> it.copy(
                            isPdfViewerVisible = true,
                            isPdfViewerLoading = false,
                            isPdfViewerError = false,
                            activePdfBytes = safeBytes
                        )
                    }
                }
            },
            onError = { _ ->
                updateState { it.copy(isPdfViewerLoading = false, isPdfViewerError = true) }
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

    override fun onFileOptionPicked(option: FilePickOption) {
        val target = state.value.activeUploadTarget ?: return
        if (option == FilePickOption.VIEW) {
            updateState { copy(isImageViewerVisible = true, activeImageViewerModel = imageBytes ?: imageUrl) }
            return
        }
        if (option == FilePickOption.CAMERA) {
            if (target == UploadTarget.PROFILE_PHOTO) {
                launch {
                    val file = FileKit.openCameraPicker(type = FileKitCameraType.Photo)
                    if (file == null) {
                        updateState { copy(activeUploadTarget = null) }
                        return@launch
                    }
                    processFile(file.readBytes(), file.name) { safeBytes, fileName ->
                        onSelectImageBytes(target, safeBytes, fileName)
                    }
                    updateState { copy(activeUploadTarget = null) }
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
                UploadTarget.PROFILE_PHOTO -> updateState { copy(imageBytes = null, imageUrl = null, activeUploadTarget = null) }
                UploadTarget.ORDINATION_CERTIFICATE -> updateState {
                    copy(
                        ordinationCertificateBytes = null,
                        ordinationCertificateFileName = null,
                        activeUploadTarget = null
                    )
                }
                UploadTarget.IDENTITY_CERTIFICATE -> updateState {
                    copy(
                        identityCertificateBytes = null,
                        identityCertificateFileName = null,
                        activeUploadTarget = null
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
            if (file == null) {
                updateState { copy(activeUploadTarget = null) }
                return@launch
            }
            processFile(file.readBytes(), file.name) { safeBytes, fileName ->
                onSelectImageBytes(target, safeBytes, fileName)
            }
            updateState { copy(activeUploadTarget = null) }
        }
    }

    override fun onDocumentScannerOpened() {
        updateState {
            copy(shouldOpenDocumentScanner = false)
        }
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

    override fun onSelectImageBytes(target: UploadTarget?, bytes: SafeByteArray?, fileName: String?) {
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
                    identityCertificateFileName = fileName
                )
            }

            null -> Unit
        }
    }

    override fun onCodeChanged(value: String) {
        val trimmed = value.trim()
        if (isValidCodeInput(trimmed)) {
            updateState { it.copy(code = trimmed, codeError = null) }
        }
    }

    override fun onFirstNameChanged(value: String) {
        val value = value.trim()
        if (value.isEmpty() || validateArabicNameWithSpaces(value)) {
            updateState { it.copy(firstName = value, firstNameError = null) }
        }
    }

    override fun onSecondNameChanged(value: String) {
        val value = value.trim()
        if (value.isEmpty() || validateArabicNameWithSpaces(value)) {
            updateState { it.copy(secondName = value, secondNameError = null) }
        }
    }

    override fun onThirdNameChanged(value: String) {
        val value = value.trim()
        if (value.isEmpty() || validateArabicNameWithSpaces(value)) {
            updateState { it.copy(thirdName = value, thirdNameError = null) }
        }
    }

    override fun onLastNameChanged(value: String) {
        val value = value.trim()
        if (value.isEmpty() || validateArabicNameWithSpaces(value)) {
            updateState { it.copy(lastName = value, lastNameError = null) }
        }
    }

    override fun onDisplayNameChanged(value: String) = updateState { it.copy(displayName = value, displayNameError = null) }

    override fun onNationalIdChanged(value: String) {
        val trimmed = value.trim()
        if (trimmed.isEmpty() || isValidNationalIdInput(trimmed)) {
            val error = if (trimmed.length == 14) {
                getNationalIdValidationError(trimmed)?.toUiText()
            } else null
            val isMale = isMaleFromEgyptianNationalId(trimmed)
            updateState {
                it.copy(
                    nationalId = trimmed,
                    nationalIdError = error,
                    isMale = isMale,
                    isOrdained = if (isMale == false) false else it.isOrdained
                )
            }
        }
    }

    override fun onJobChanged(value: String) = updateState { it.copy(job = value) }
    override fun onIsFromAnotherChurchChanged(value: Boolean) = updateState { it.copy(isFromAnotherChurch = value, confessionPriestError = null) }
    override fun onConfessionPriestIdChanged(value: String?) = updateState { it.copy(confessionPriestId = value, confessionPriestError = null) }
    override fun onConfessionPriestNameChanged(value: String) = updateState { it.copy(confessionPriestName = value, externalPriestNameError = null) }
    override fun onConfessionPriestChurchChanged(value: String) = updateState { it.copy(confessionPriestChurch = value, externalPriestChurchError = null) }

    override fun onConfessionPriestPhoneChanged(value: String) {
        if (value.isEmpty() || isValidPhoneInput(value)) {
            updateState { it.copy(confessionPriestPhone = value, externalPriestPhoneError = null) }
        }
    }

    override fun onPhoneChanged(value: String) {
        if (value.isEmpty() || isValidPhoneInput(value)) {
            updateState { it.copy(phone = value, phoneError = null) }
        }
    }

    override fun onHomePhoneChanged(value: String) {
        if (value.isEmpty() || value.length <= 8) {
            updateState { it.copy(homePhone = value, homePhoneError = null) }
        }
    }

    override fun onEmailChanged(email: String) {
        if (email.isEmpty() || isValidEmailInput(email)) {
            updateState { it.copy(email = email, emailError = null) }
        }
    }

    override fun onPasswordChanged(password: String) {
        val error = getPasswordValidationError(password)
        updateState { it.copy(password = password, passwordError = error?.toUiText()) }
    }

    override fun onTogglePasswordVisibility() {
        updateState { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    override fun onBuildingNoChanged(value: String) {
        if (isValidBuildingNoInput(value)) {
            updateState { it.copy(buildingNo = value, buildingNoError = null) }
        }
    }

    override fun onStreetChanged(value: String) = updateState { it.copy(street = value, streetError = null) }
    override fun onStreetBranchChanged(value: String) = updateState { it.copy(streetBranch = value) }

    override fun onAreaChanged(value: String) {
        updateState {
            it.copy(
                area = value,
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
                lookupRepository.getAreas(query = query, pageQuery = PageQuery(page = 0, size = 20)).toPagedData()
            },
            onStart = { updateState { it.copy(isAreaLoading = true, isAreaLoadFailed = false) } },
            onSuccess = { items ->
                updateState { it.copy(areas = items.data, isAreaSheetVisible = true, isAreaLoadFailed = false) }
            },
            onError = { _ ->
                updateState { it.copy(isAreaLoadFailed = true, isAreaSheetVisible = true) }
            },
            onEnd = { updateState { it.copy(isAreaLoading = false) } }
        )
    }

    override fun onSelectArea(area: String) {
        updateState { it.copy(area = area, areaError = null, isAreaSheetVisible = false) }
    }

    override fun onToggleAreaSheet(visible: Boolean) {
        updateState { it.copy(isAreaSheetVisible = visible) }
    }

    override fun onSelectConfessionPriest(priest: Priest?) {
        updateState {
            it.copy(
                selectedConfessionPriest = priest,
                confessionPriestId = priest?.id,
                confessionPriestName = priest?.name ?: "",
                isFromAnotherChurch = false,
                confessionPriestError = null,
                isPriestSheetVisible = false
            )
        }
    }

    override fun onSelectFromAnotherChurch() {
        updateState {
            it.copy(
                selectedConfessionPriest = null,
                confessionPriestId = null,
                isFromAnotherChurch = true,
                confessionPriestError = null,
                isPriestSheetVisible = false
            )
        }
    }

    override fun onTogglePriestSheet(visible: Boolean) {
        if (visible && state.value.confessionPriests.isEmpty() && !state.value.isPriestLoading && !state.value.isPriestLoadFailed) {
            onLoadNextPriests()
        }
        updateState { it.copy(isPriestSheetVisible = visible) }
    }

    override fun onFloorChanged(value: String) {
        if (isValidFloorInput(value)) {
            updateState { it.copy(floor = value, floorError = null) }
        }
    }

    override fun onApartmentChanged(value: String) {
        if (isValidApartmentInput(value)) {
            updateState { it.copy(apartment = value) }
        }
    }

    override fun onSpecialMarkChanged(value: String) = updateState { it.copy(specialMark = value, specialMarkError = null) }

    override fun onRoleSelected(role: UserRole) {
        if (state.value.selectedRole != role) {
            updateState {
                it.copy(
                    selectedRole = role
                )
            }
            stagesPaginator.reset()
        }
    }

    override fun onToggleRoleSheet(visible: Boolean) {
        updateState { it.copy(isRoleSheetVisible = visible) }
    }

    override fun onShamamsaStatusSelected(status: ShamamsaStudyStatus) {
        updateState { it.copy(shamamsaStatus = status) }
    }

    override fun onToggleOrdained(ordained: Boolean) {
        updateState {
            it.copy(
                isOrdained = ordained,
                ordinationYearError = if (!ordained) null else it.ordinationYearError,
                rankError = if (!ordained) null else it.rankError,
                bishopNameError = if (!ordained) null else it.bishopNameError,
                ordinationPlaceError = if (!ordained) null else it.ordinationPlaceError
            )
        }
    }

    override fun onSelectRank(rank: LookupResponse) {
        updateState { it.copy(selectedRank = rank, rankError = null) }
    }

    override fun onToggleRankSheet(visible: Boolean) {
        if (visible && state.value.ranks.isEmpty() && !state.value.isRankLoading && !state.value.isRankLoadFailed) {
            onLoadNextRanks()
        }
        updateState { it.copy(isRankSheetVisible = visible) }
    }

    override fun onToggleOrdainedInThisChurch(inThisChurch: Boolean) {
        updateState {
            it.copy(
                isOrdainedInThisChurch = inThisChurch,
                ordinationPlaceError = if (inThisChurch) null else it.ordinationPlaceError
            )
        }
    }

    override fun onOrdinationYearChange(value: String) {
        updateState { it.copy(ordinationYear = value, ordinationYearError = null) }
    }

    override fun onBishopNameChange(value: String) {
        updateState { it.copy(bishopName = value, bishopNameError = null) }
    }

    override fun onOrdinationPlaceChange(value: String) {
        updateState { it.copy(ordinationPlace = value, ordinationPlaceError = null) }
    }

    override fun onSelectEducationalStage(stage: LookupResponse) {
        val currentYear = state.value.studentEducationalYear
        val validYear = if (currentYear != null && stage.subItems.any { it.id == currentYear.id }) currentYear else null
        updateState { it.copy(studentEducationalStage = stage, studentEducationalYear = validYear, stageError = null) }
    }

    override fun onToggleStageSheet(visible: Boolean) {
        if (visible && state.value.educationalStages.isEmpty() && !state.value.isStageLoading && !state.value.isStageLoadFailed) {
            onLoadNextEducationalStages()
        }
        updateState { it.copy(isStageSheetVisible = visible) }
    }

    override fun onSelectEducationalYear(year: LookupResponse) {
        updateState { it.copy(studentEducationalYear = year, yearError = null) }
    }

    override fun onToggleYearSheet(visible: Boolean) {
        updateState { it.copy(isYearSheetVisible = visible) }
    }

    override fun onToggleFatherDeceased(deceased: Boolean) {
        updateState { it.copy(isFatherDeceased = deceased, fatherPhoneError = null, fatherWhatsappError = null) }
    }

    override fun onFatherPhoneChange(value: String) {
        if (value.isEmpty() || isValidPhoneInput(value)) {
            updateState {
                it.copy(
                    fatherPhone = value,
                    fatherPhoneError = null,
                    fatherWhatsapp = if (it.isFatherWhatsappSameAsPhone) value else it.fatherWhatsapp,
                    fatherWhatsappError = if (it.isFatherWhatsappSameAsPhone) null else it.fatherWhatsappError
                )
            }
        }
    }

    override fun onFatherWhatsappChange(value: String) {
        if (value.isEmpty() || isValidPhoneInput(value)) {
            updateState { it.copy(fatherWhatsapp = value, fatherWhatsappError = null) }
        }
    }

    override fun onToggleFatherWhatsappSameAsPhone(isSame: Boolean) {
        updateState {
            it.copy(
                isFatherWhatsappSameAsPhone = isSame,
                fatherWhatsapp = if (isSame) it.fatherPhone else it.fatherWhatsapp.ifEmpty { it.fatherPhone },
                fatherWhatsappError = if (isSame) null else it.fatherWhatsappError
            )
        }
    }

    override fun onToggleMotherDeceased(deceased: Boolean) {
        updateState { it.copy(isMotherDeceased = deceased, motherPhoneError = null, motherWhatsappError = null) }
    }

    override fun onMotherPhoneChange(value: String) {
        if (value.isEmpty() || isValidPhoneInput(value)) {
            updateState {
                it.copy(
                    motherPhone = value,
                    motherPhoneError = null,
                    motherWhatsapp = if (it.isMotherWhatsappSameAsPhone) value else it.motherWhatsapp,
                    motherWhatsappError = if (it.isMotherWhatsappSameAsPhone) null else it.motherWhatsappError
                )
            }
        }
    }

    override fun onMotherWhatsappChange(value: String) {
        if (value.isEmpty() || isValidPhoneInput(value)) {
            updateState { it.copy(motherWhatsapp = value, motherWhatsappError = null) }
        }
    }

    override fun onToggleMotherWhatsappSameAsPhone(isSame: Boolean) {
        updateState {
            it.copy(
                isMotherWhatsappSameAsPhone = isSame,
                motherWhatsapp = if (isSame) it.motherPhone else it.motherWhatsapp.ifEmpty { it.motherPhone },
                motherWhatsappError = if (isSame) null else it.motherWhatsappError
            )
        }
    }

    override fun onToggleServantStageSelection(stage: LookupResponse) {
        updateState { current ->
            val currentStage = current.servantEducationalStage
            val updated = if (currentStage?.id == stage.id) null else stage
            updateDerivedProperties(current.copy(servantEducationalStage = updated, stageError = null))
        }
    }

    override fun onToggleServantStageSheet(visible: Boolean) {
        updateState { it.copy(isServantStageSheetVisible = visible) }
    }

    override fun onToggleServantYearSelection(year: LookupResponse) {
        updateState { current ->
            val currentYear = current.servantEducationalYear
            val updated = if (currentYear?.id == year.id) null else year
            current.copy(servantEducationalYear = updated, yearError = null)
        }
    }

    override fun onToggleServantYearSheet(visible: Boolean) {
        updateState { it.copy(isServantYearSheetVisible = visible) }
    }

    override fun onToggleCanApproveNewRequests(canApprove: Boolean) {
        updateState { it.copy(canApproveNewRequests = canApprove) }
    }

    override fun onToggleCanManageExams(canManage: Boolean) {
        if (!state.value.isAdmin) return
        updateState {
            it.copy(
                canManageExams = canManage,
                canManageAllExamLevels = if (!canManage) false else it.canManageAllExamLevels,
                responsibleDeaconsSchoolLevels = if (!canManage) emptyList() else it.responsibleDeaconsSchoolLevels,
                examLevelsError = if (!canManage) null else it.examLevelsError
            )
        }
    }

    override fun onToggleCanManageAllExamLevels(allLevels: Boolean) {
        if (!state.value.isAdmin) return
        updateState {
            it.copy(
                canManageAllExamLevels = allLevels,
                examLevelsError = if (allLevels) null else it.examLevelsError
            )
        }
    }

    override fun onToggleExamLevelSelection(level: LookupResponse) {
        if (!state.value.isAdmin) return
        updateState { current ->
            val list = current.responsibleDeaconsSchoolLevels
            val updated = if (list.any { it.id == level.id }) list.filterNot { it.id == level.id } else list + level
            current.copy(
                responsibleDeaconsSchoolLevels = updated,
                examLevelsError = if (updated.isNotEmpty()) null else current.examLevelsError
            )
        }
    }

    override fun onToggleExamLevelsSheet(visible: Boolean) {
        if (!state.value.isAdmin && visible) return
        updateState { it.copy(isExamLevelsSheetVisible = visible) }
        if (visible && state.value.deaconsSchoolLevels.isEmpty()) {
            deaconsLevelsPaginator.loadNextItems()
        }
    }

    override fun onToggleResponsibleStageSelection(stage: LookupResponse) {
        updateState { current ->
            val list = current.responsibleStages
            val updated = if (list.any { it.id == stage.id }) list.filterNot { it.id == stage.id } else list + stage
            current.copy(responsibleStages = updated)
        }
    }

    override fun onToggleResponsibleStageSheet(visible: Boolean) {
        updateState { it.copy(isResponsibleStageSheetVisible = visible) }
    }

    override fun onToggleResponsibleYearSelection(year: LookupResponse) {
        updateState { current ->
            val list = current.responsibleYears
            val updated = if (list.any { it.id == year.id }) list.filterNot { it.id == year.id } else list + year
            current.copy(responsibleYears = updated)
        }
    }

    override fun onToggleResponsibleYearSheet(visible: Boolean) {
        updateState { it.copy(isResponsibleYearSheetVisible = visible) }
    }

    override fun onPartnerQueryChange(query: String) {
        updateState { it.copy(partnerQuery = query, partnerError = null) }
    }

    override fun onSearchPartner() {
        searchPartnerByCode(state.value.partnerQuery)
    }

    private fun searchPartnerByCode(query: String) {
        if (state.value.isPartnerLoading) return
        val trimmedQuery = query.trim()
        if (trimmedQuery.isNotBlank()) {
            updateState { it.copy(isPartnerLoading = true, partnerError = null) }
            tryToCall(
                block = { registerRepository.searchParent(trimmedQuery) },
                onSuccess = { res ->
                    updateState {
                        it.copy(
                            isPartnerLoading = false,
                            selectedPartner = res ?: it.selectedPartner
                        )
                    }
                },
                onError = { throwable ->
                    updateState { it.copy(isPartnerLoading = false) }
                    showSnackBar(
                        title = UiText.StringRes(Res.string.failed_to_search_partner),
                        message = getLocalizedErrorMessage(throwable),
                        isSuccess = false
                    )
                }
            )
        }
    }

    override fun onRemovePartner() {
        updateState { it.copy(selectedPartner = null, partnerQuery = "") }
    }

    override fun onChildQueryChange(query: String) {
        updateState { it.copy(childQuery = query, childError = null) }
    }

    override fun onSearchChild() {
        searchChildByCode(state.value.childQuery)
    }

    private fun searchChildByCode(query: String) {
        if (state.value.isChildLoading) return
        val trimmedQuery = query.trim()
        if (trimmedQuery.isNotBlank()) {
            updateState { it.copy(isChildLoading = true, childError = null) }
            tryToCall(
                block = { registerRepository.searchMakhdoom(trimmedQuery) },
                onSuccess = { res ->
                    if (res != null) {
                        val isAlreadyAdded = state.value.selectedChildren.any { it.id == res.id }
                        if (isAlreadyAdded) {
                            updateState {
                                it.copy(
                                    isChildLoading = false,
                                    childQuery = "",
                                    childError = UiText.StringRes(Res.string.error_child_already_added)
                                )
                            }
                        } else {
                            updateState {
                                it.copy(
                                    isChildLoading = false,
                                    selectedChildren = it.selectedChildren + res,
                                    childQuery = "",
                                    childError = null
                                )
                            }
                        }
                    } else {
                        updateState { it.copy(isChildLoading = false) }
                    }
                },
                onError = { throwable ->
                    updateState { it.copy(isChildLoading = false) }
                    showSnackBar(
                        title = UiText.StringRes(Res.string.failed_to_search_child),
                        isSuccess = false
                    )
                }
            )
        }
    }

    override fun onRemoveChild(child: UserSummary) {
        updateState { it.copy(selectedChildren = it.selectedChildren - child) }
    }

    override fun onClickScanPartnerQr() {
        updateState { it.copy(isQrScannerVisible = true, qrScanTarget = FamilyScanTarget.PARTNER) }
    }

    override fun onClickScanChildQr() {
        updateState { it.copy(isQrScannerVisible = true, qrScanTarget = FamilyScanTarget.CHILD) }
    }

    override fun onDismissQrScanner() {
        updateState { it.copy(isQrScannerVisible = false, qrScanTarget = null) }
    }

    override fun onQrCodeScanned(code: String) {
        val trimmed = code.trim()
        val target = state.value.qrScanTarget
        updateState { it.copy(isQrScannerVisible = false, qrScanTarget = null) }
        if (trimmed.isBlank()) return

        when (target) {
            FamilyScanTarget.PARTNER -> {
                updateState { it.copy(partnerQuery = trimmed, partnerError = null) }
                searchPartnerByCode(trimmed)
            }
            FamilyScanTarget.CHILD -> {
                updateState { it.copy(childQuery = trimmed, childError = null) }
                searchChildByCode(trimmed)
            }
            null -> Unit
        }
    }

    override fun onToggleAlsoParent(enabled: Boolean) {
        updateState { it.copy(isAlsoParent = enabled) }
    }

    override fun onToggleEducationalStageSelection(stage: LookupResponse) {
        updateState { current ->
            val currentStages = current.kahenEducationalStages
            val updatedStages = if (currentStages.any { it.id == stage.id }) {
                currentStages.filterNot { it.id == stage.id }
            } else {
                currentStages + stage
            }
            current.copy(kahenEducationalStages = updatedStages, stagesError = null)
        }
    }

    override fun onToggleStagesSheet(visible: Boolean) {
        if (visible && state.value.educationalStages.isEmpty() && !state.value.isStageLoading && !state.value.isStageLoadFailed) {
            onLoadNextEducationalStages()
        }
        updateState { it.copy(isStagesSheetVisible = visible) }
    }

    override fun onLoadNextEducationalStages() {
        updateState { it.copy(isStageLoadFailed = false) }
        stagesPaginator.loadNextItems()
    }

    override fun onRetryLoadEducationalStages() {
        updateState { it.copy(isStageLoadFailed = false) }
        stagesPaginator.reset()
    }

    override fun onLoadNextRanks() {
        updateState { it.copy(isRankLoadFailed = false) }
        ranksPaginator.loadNextItems()
    }

    override fun onRetryLoadRanks() {
        updateState { it.copy(isRankLoadFailed = false) }
        ranksPaginator.reset()
    }

    override fun onNotesChanged(value: String) {
        updateState { it.copy(notes = value) }
    }

    override fun onToggleEnrolledInDeaconSchool(enrolled: Boolean) {
        if (!state.value.isAdmin) return
        updateState { it.copy(isEnrolledInDeaconSchool = enrolled) }
    }

    override fun onToggleDeaconSchoolPaid(isPaid: Boolean) {
        if (!state.value.isAdmin) return
        updateState { it.copy(isDeaconSchoolPaid = isPaid) }
    }

    override fun onDeaconSchoolPaidAmountChange(amount: String) {
        if (!state.value.isAdmin) return
        if (amount.isEmpty() || (amount.all { it.isDigit() || it == '.' } && amount.count { it == '.' } <= 1)) {
            updateState { it.copy(deaconSchoolPaidAmount = amount) }
        }
    }

    override fun onDeaconSchoolStatusSelected(status: DeaconsSchoolStatus) {
        if (!state.value.isAdmin) return
        updateState { it.copy(deaconSchoolStatus = status) }
    }

    override fun onToggleDeaconSchoolStatusSheet(visible: Boolean) {
        if (!state.value.isAdmin && visible) return
        updateState { it.copy(isDeaconSchoolStatusSheetVisible = visible) }
    }

    override fun onSelectDeaconsSchoolLevel(level: LookupResponse) {
        updateState { it.copy(selectedDeaconsSchoolLevel = level) }
    }

    override fun onClearDeaconsSchoolLevel() {
        if (!state.value.isAdmin) return
        updateState { it.copy(selectedDeaconsSchoolLevel = null) }
    }

    override fun onToggleDeaconsSchoolLevelSheet(visible: Boolean) {
        if (!state.value.isAdmin && visible) return
        updateState { it.copy(isDeaconsLevelSheetVisible = visible) }
        if (visible && state.value.deaconsSchoolLevels.isEmpty()) {
            deaconsLevelsPaginator.loadNextItems()
        }
    }

    override fun onDeaconsLevelsSearchQueryChanged(query: String) {
        updateState { it.copy(deaconsLevelsSearchQuery = query) }
        deaconsLevelsPaginator.reset()
    }

    override fun onLoadNextDeaconsLevels() {
        deaconsLevelsPaginator.loadNextItems()
    }

    override fun onRetryLoadDeaconsLevels() {
        deaconsLevelsPaginator.reset()
    }

    override fun onSelectDeaconsSchoolYear(year: LookupResponse) {
        updateState { it.copy(selectedDeaconsSchoolYear = year) }
    }

    override fun onClearDeaconsSchoolYear() {
        if (!state.value.isAdmin) return
        updateState { it.copy(selectedDeaconsSchoolYear = null) }
    }

    override fun onToggleDeaconsSchoolYearSheet(visible: Boolean) {
        if (!state.value.isAdmin && visible) return
        updateState { it.copy(isDeaconsYearSheetVisible = visible) }
        if (visible && state.value.deaconsSchoolYears.isEmpty()) {
            deaconsYearsPaginator.loadNextItems()
        }
    }

    override fun onDeaconsYearsSearchQueryChanged(query: String) {
        updateState { it.copy(deaconsYearsSearchQuery = query) }
        deaconsYearsPaginator.reset()
    }

    override fun onLoadNextDeaconsYears() {
        deaconsYearsPaginator.loadNextItems()
    }

    override fun onRetryLoadDeaconsYears() {
        deaconsYearsPaginator.reset()
    }

    override fun onIncrementDeaconsYearsCounter() {
        if (!state.value.isAdmin) return
        updateState { it.copy(deaconsYearsCounter = it.deaconsYearsCounter + 1) }
    }

    override fun onDecrementDeaconsYearsCounter() {
        if (!state.value.isAdmin) return
        updateState { it.copy(deaconsYearsCounter = (it.deaconsYearsCounter - 1).coerceAtLeast(0)) }
    }
}
