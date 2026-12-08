package com.teEcclesia.exams.domain.model

data class LocalPendingMedia(
    val localFilePath: String,
    val fileName: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val audioDurationSeconds: Int?
)
