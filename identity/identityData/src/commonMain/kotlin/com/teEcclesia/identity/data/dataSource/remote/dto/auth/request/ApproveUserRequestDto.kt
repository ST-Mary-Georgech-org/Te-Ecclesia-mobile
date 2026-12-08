package com.teEcclesia.identity.data.dataSource.remote.dto.auth.request

import com.teEcclesia.identity.domain.model.ApproveUserRequest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApproveUserRequestDto(
    @SerialName("customCode") val customCode: String? = null,
    @SerialName("updateProfileData") val updateProfileData: RegisterRequestDto? = null,
    @SerialName("deaconsSchoolRecord") val deaconsSchoolRecord: DeaconsSchoolRecordRequestDto? = null,
    @SerialName("deaconsSchoolLevelId") val deaconsSchoolLevelId: Long? = null,
    @SerialName("deaconsSchoolYearId") val deaconsSchoolYearId: Long? = null,
    @SerialName("deaconsYearsCounter") val deaconsYearsCounter: Int? = null,
    @SerialName("deleteImage") val deleteImage: Boolean = false,
    @SerialName("deleteIdentityDocument") val deleteIdentityDocument: Boolean = false,
    @SerialName("deleteOrdinationCertificate") val deleteOrdinationCertificate: Boolean = false,
    @SerialName("deleteDeaconsSchoolLevel") val deleteDeaconsSchoolLevel: Boolean = false,
    @SerialName("deleteDeaconsSchoolYear") val deleteDeaconsSchoolYear: Boolean = false
)

fun ApproveUserRequest.toDto(): ApproveUserRequestDto = ApproveUserRequestDto(
    customCode = customCode,
    updateProfileData = updateProfileData?.toDto(),
    deaconsSchoolRecord = deaconsSchoolRecord?.toDto(),
    deaconsSchoolLevelId = deaconsSchoolLevelId,
    deaconsSchoolYearId = deaconsSchoolYearId,
    deaconsYearsCounter = deaconsYearsCounter,
    deleteImage = deleteImage,
    deleteIdentityDocument = deleteIdentityDocument,
    deleteOrdinationCertificate = deleteOrdinationCertificate,
    deleteDeaconsSchoolLevel = deleteDeaconsSchoolLevel,
    deleteDeaconsSchoolYear = deleteDeaconsSchoolYear
)

