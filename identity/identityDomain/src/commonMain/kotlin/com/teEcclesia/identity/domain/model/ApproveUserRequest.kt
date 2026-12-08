package com.teEcclesia.identity.domain.model

data class ApproveUserRequest(
    val customCode: String?,
    val updateProfileData: RegisterRequest?,
    val deaconsSchoolRecord: DeaconsSchoolRecordRequest?,
    val deaconsSchoolLevelId: Long?,
    val deaconsSchoolYearId: Long?,
    val deaconsYearsCounter: Int?,
    val deleteImage: Boolean,
    val deleteIdentityDocument: Boolean,
    val deleteOrdinationCertificate: Boolean,
    val deleteDeaconsSchoolLevel: Boolean,
    val deleteDeaconsSchoolYear: Boolean
)
