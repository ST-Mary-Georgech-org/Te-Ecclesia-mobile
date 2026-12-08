package com.teEcclesia.exams.data.dataSource.local

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LocalPendingMediaDto(
    @SerialName("localFilePath")
    val localFilePath: String,
    @SerialName("fileName")
    val fileName: String,
    @SerialName("mimeType")
    val mimeType: String,
    @SerialName("fileSizeBytes")
    val fileSizeBytes: Long,
    @SerialName("audioDurationSeconds")
    val audioDurationSeconds: Int?
)
