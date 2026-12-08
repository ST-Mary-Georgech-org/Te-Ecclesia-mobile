package com.teEcclesia.exams.data.dataSource.local.db

import androidx.room.TypeConverter
import com.teEcclesia.exams.domain.model.ExamSubmissionReason
import com.teEcclesia.exams.domain.model.LocalExamDraftStatus

class ExamTypeConverters {

    @TypeConverter
    fun fromDraftStatus(status: LocalExamDraftStatus): String = status.name

    @TypeConverter
    fun toDraftStatus(value: String): LocalExamDraftStatus = LocalExamDraftStatus.valueOf(value)

    @TypeConverter
    fun fromSubmissionReason(reason: ExamSubmissionReason?): String? = reason?.name

    @TypeConverter
    fun toSubmissionReason(value: String?): ExamSubmissionReason? =
        value?.let { ExamSubmissionReason.valueOf(it) }
}
