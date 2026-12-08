package com.teEcclesia.exams.presentation.screen.takeExam

import com.teEcclesia.exams.domain.model.LocalPendingMedia
import com.teEcclesia.shared.domain.model.SafeByteArray

data class StudentQuestionAnswerState(
    val text: String = "",
    val selectedBoolean: Boolean? = null,
    val selectedOptionIds: List<Long> = emptyList(),
    val matchedPairs: Map<Long, String> = emptyMap(),
    val activeMatchingLeftId: Long? = null,
    val orderedOptionIds: List<Long> = emptyList(),
    val blankAnswers: Map<Int, String> = emptyMap(),
    val uploadedFileUrl: String? = null,
    val uploadedFileRelativePath: String? = null,
    val uploadedFileName: String? = null,
    val uploadedFileMimeType: String? = null,
    val uploadedFileSizeBytes: Long? = null,
    val localFileBytes: SafeByteArray? = null,
    val localAudioBytes: SafeByteArray? = null,
    val audioDurationSeconds: Int = 0,
    val pendingMedia: LocalPendingMedia? = null,
    val isUploading: Boolean = false
)
