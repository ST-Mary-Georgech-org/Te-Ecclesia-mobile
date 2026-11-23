package com.teEcclesia.identity.presentation.screen.viewProfileDetails

import com.teEcclesia.identity.domain.model.DeaconsSchoolStatus
import com.teEcclesia.identity.domain.model.ShamamsaStudyStatus
import com.teEcclesia.identity.domain.model.UserSummary
import com.teEcclesia.shared.domain.model.SafeByteArray
import com.teEcclesia.shared.domain.model.UserRole

data class ViewProfileDetailsUiState(
    val userId: String = "",
    val currentStep: Int = 1,
    val totalSteps: Int = 2,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,

    val imageUrl: String? = null,
    val userCode: String = "",
    val firstName: String = "",
    val secondName: String = "",
    val thirdName: String = "",
    val lastName: String = "",
    val displayName: String = "",
    val nationalId: String = "",
    val job: String = "",
    val phone: String = "",
    val homePhone: String = "",
    val email: String = "",

    val isFromAnotherChurch: Boolean = false,
    val confessionPriestName: String = "",
    val confessionPriestChurch: String = "",
    val confessionPriestPhone: String = "",

    val buildingNo: String = "",
    val street: String = "",
    val streetBranch: String = "",
    val area: String = "",
    val floor: String = "",
    val apartment: String = "",
    val specialMark: String = "",

    val isIdentityDocumentUploadEnabled: Boolean = false,
    val identityDocumentFileName: String? = null,
    val identityDocumentBytes: SafeByteArray? = null,

    val selectedRole: UserRole = UserRole.MAKHDOOM,

    // Student (Makhdoom)
    val studentEducationalStageName: String = "",
    val studentEducationalYearName: String = "",
    val shamamsaStatus: ShamamsaStudyStatus = ShamamsaStudyStatus.NO,
    val fatherPhone: String = "",
    val fatherWhatsapp: String = "",
    val isFatherDeceased: Boolean = false,
    val motherPhone: String = "",
    val motherWhatsapp: String = "",
    val isMotherDeceased: Boolean = false,

    // Servant (Khadem)
    val servantEducationalStageName: String = "",
    val servantEducationalYearName: String = "",
    val canApproveNewRequests: Boolean = false,
    val responsibleStagesNames: List<String> = emptyList(),
    val responsibleYearsNames: List<String> = emptyList(),

    // Parent
    val selectedPartner: UserSummary? = null,
    val selectedChildren: List<UserSummary> = emptyList(),
    val isAlsoParent: Boolean = false,

    // Kahen
    val kahenEducationalStagesNames: List<String> = emptyList(),

    // Ordination
    val isOrdained: Boolean = false,
    val ordinationRankName: String = "",
    val ordinationYear: String = "",
    val bishopName: String = "",
    val ordinationPlace: String = "",
    val ordinationCertificateFileName: String? = null,
    val ordinationCertificateBytes: SafeByteArray? = null,

    // Deacon School
    val isEnrolledInDeaconSchool: Boolean = false,
    val isDeaconSchoolPaid: Boolean = false,
    val deaconSchoolPaidAmount: String = "",
    val deaconSchoolStatus: DeaconsSchoolStatus? = null,
    val deaconsSchoolLevelName: String = "",
    val deaconsSchoolYearName: String = "",
    val deaconsYearsCounter: Int? = null,

    // Dialogs / Previewers
    val isImageViewerVisible: Boolean = false,
    val activeImageViewerModel: Any? = null,
    val isPdfViewerVisible: Boolean = false,
    val isPdfViewerLoading: Boolean = false,
    val isPdfViewerError: Boolean = false,
    val activePdfBytes: SafeByteArray? = null
) {
    val canGoPrevious: Boolean
        get() = currentStep > 1

    val fullName: String
        get() = listOf(firstName, secondName, thirdName, lastName)
            .filter { it.isNotBlank() }
            .joinToString(" ")
}
