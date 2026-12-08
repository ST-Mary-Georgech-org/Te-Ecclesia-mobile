package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ExamMediaUpload
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExamMediaUploadResponseDto(
    @SerialName("relativePath")
    val relativePath: String,
    @SerialName("publicUrl")
    val publicUrl: String,
    @SerialName("fileName")
    val fileName: String,
    @SerialName("mimeType")
    val mimeType: String,
    @SerialName("sizeBytes")
    val sizeBytes: Long
)

fun ExamMediaUploadResponseDto.toDomain() = ExamMediaUpload(
    relativePath = relativePath,
    publicUrl = publicUrl,
    fileName = fileName,
    mimeType = mimeType,
    sizeBytes = sizeBytes
)
