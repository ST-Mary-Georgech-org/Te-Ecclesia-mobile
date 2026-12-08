package com.teEcclesia.exams.data.dataSource.local

import com.teEcclesia.exams.domain.model.LocalExamAnswer
import com.teEcclesia.exams.domain.model.LocalPendingMedia

fun LocalPendingMediaDto.toDomain() = LocalPendingMedia(
    localFilePath = localFilePath,
    fileName = fileName,
    mimeType = mimeType,
    fileSizeBytes = fileSizeBytes,
    audioDurationSeconds = audioDurationSeconds
)

fun LocalPendingMedia.toDto() = LocalPendingMediaDto(
    localFilePath = localFilePath,
    fileName = fileName,
    mimeType = mimeType,
    fileSizeBytes = fileSizeBytes,
    audioDurationSeconds = audioDurationSeconds
)

fun LocalExamAnswerDto.toDomain() = LocalExamAnswer(
    questionId = questionId,
    text = text,
    selectedBoolean = selectedBoolean,
    selectedOptionIds = selectedOptionIds,
    matchedPairs = matchedPairs,
    orderedOptionIds = orderedOptionIds,
    blankAnswers = blankAnswers,
    uploadedFileRelativePath = uploadedFileRelativePath,
    uploadedFileUrl = uploadedFileUrl,
    uploadedFileName = uploadedFileName,
    uploadedFileMimeType = uploadedFileMimeType,
    uploadedFileSizeBytes = uploadedFileSizeBytes,
    audioDurationSeconds = audioDurationSeconds,
    pendingMedia = pendingMedia?.toDomain()
)

fun LocalExamAnswer.toDto() = LocalExamAnswerDto(
    questionId = questionId,
    text = text,
    selectedBoolean = selectedBoolean,
    selectedOptionIds = selectedOptionIds,
    matchedPairs = matchedPairs,
    orderedOptionIds = orderedOptionIds,
    blankAnswers = blankAnswers,
    uploadedFileRelativePath = uploadedFileRelativePath,
    uploadedFileUrl = uploadedFileUrl,
    uploadedFileName = uploadedFileName,
    uploadedFileMimeType = uploadedFileMimeType,
    uploadedFileSizeBytes = uploadedFileSizeBytes,
    audioDurationSeconds = audioDurationSeconds,
    pendingMedia = pendingMedia?.toDto()
)
