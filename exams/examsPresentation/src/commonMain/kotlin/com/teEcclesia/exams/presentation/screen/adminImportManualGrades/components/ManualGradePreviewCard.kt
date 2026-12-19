package com.teEcclesia.exams.presentation.screen.adminImportManualGrades.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.ParsedManualGradeImportItem
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.presentation.audio.ExamAudioState
import com.teEcclesia.exams.presentation.shared.components.ExamAudioPlayerCard
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.edit
import teecclesia.designsystem.generated.resources.error_manual_grade_duplicate_answer_id
import teecclesia.designsystem.generated.resources.no_file_uploaded
import teecclesia.designsystem.generated.resources.open_file
import teecclesia.designsystem.generated.resources.question_number_label
import teecclesia.designsystem.generated.resources.remove
import teecclesia.designsystem.generated.resources.row_number_badge
import teecclesia.designsystem.generated.resources.score_out_of
import teecclesia.designsystem.generated.resources.student_answer_prefix

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ManualGradePreviewCard(
    item: ParsedManualGradeImportItem,
    isDuplicateAnswerId: Boolean,
    isValid: Boolean,
    audioState: ExamAudioState,
    onClickOpenFile: (String, String?) -> Unit,
    onToggleAudioUrl: (String, String) -> Unit,
    onClickEdit: () -> Unit,
    onClickRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isValid) {
        Theme.colorScheme.outlineVariant
    } else {
        Theme.colorScheme.error
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ExamTagBadge(
                text = stringResource(Res.string.row_number_badge, item.rowNumber),
                color = if (isValid) Theme.colorScheme.primary else Theme.colorScheme.error
            )
            item.studentCode?.takeIf { it.isNotBlank() }?.let { code ->
                ExamTagBadge(
                    text = code,
                    color = Theme.colorScheme.secondary
                )
            }
            item.questionOrder?.let { order ->
                ExamTagBadge(
                    text = stringResource(Res.string.question_number_label, order),
                    color = Theme.colorScheme.onSurfaceVariant
                )
            }
            val newScore = item.newEarnedPoints
            val maxPoints = item.maxPoints
            if (newScore != null && maxPoints != null) {
                ExamTagBadge(
                    text = stringResource(
                        Res.string.score_out_of,
                        newScore.formatScore(),
                        maxPoints.formatScore()
                    ),
                    color = Theme.colorScheme.primary
                )
            }
        }

        val displayTitle = item.studentName
            ?: item.studentCode
            ?: item.answerId?.toString()
            ?: ""
        if (displayTitle.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = displayTitle,
                style = Theme.typography.titleSmall,
                color = Theme.colorScheme.onBackground
            )
        }

        item.questionText?.takeIf { it.isNotBlank() }?.let { question ->
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = question,
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        when (item.questionType) {
            QuestionType.AUDIO_RECORDING -> {
                Spacer(modifier = Modifier.height(8.dp))
                val audioUrl = item.fileUrl
                if (audioUrl.isNullOrBlank()) {
                    Text(
                        text = stringResource(Res.string.no_file_uploaded),
                        style = Theme.typography.bodySmall,
                        color = Theme.colorScheme.error
                    )
                } else {
                    val audioKey = "import_manual_audio_${item.answerId ?: item.rowNumber}"
                    ExamAudioPlayerCard(
                        audioKey = audioKey,
                        durationSeconds = item.audioDurationSeconds ?: 0,
                        audioState = audioState,
                        onTogglePlay = { onToggleAudioUrl(audioKey, audioUrl) }
                    )
                }
            }

            QuestionType.FILE_UPLOAD -> {
                Spacer(modifier = Modifier.height(8.dp))
                val fileUrl = item.fileUrl
                if (fileUrl.isNullOrBlank()) {
                    Text(
                        text = stringResource(Res.string.no_file_uploaded),
                        style = Theme.typography.bodySmall,
                        color = Theme.colorScheme.error
                    )
                } else {
                    item.fileName?.takeIf { it.isNotBlank() }?.let { fileName ->
                        Text(
                            text = fileName,
                            style = Theme.typography.bodySmall,
                            color = Theme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.open_file),
                        onClick = { onClickOpenFile(fileUrl, item.fileMimeType) }
                    )
                }
            }

            else -> {
                item.answerPreview?.takeIf { it.isNotBlank() }?.let { answer ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(Res.string.student_answer_prefix, answer),
                        style = Theme.typography.bodySmall,
                        color = Theme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        item.newFeedback?.takeIf { it.isNotBlank() }?.let { feedback ->
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = feedback,
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (isDuplicateAnswerId) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(Res.string.error_manual_grade_duplicate_answer_id),
                style = Theme.typography.labelSmall,
                color = Theme.colorScheme.error
            )
        }

        if (item.errors.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            item.errors.forEach { error ->
                Text(
                    text = error,
                    style = Theme.typography.labelSmall,
                    color = Theme.colorScheme.error
                )
            }
        }

        if (item.warnings.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            item.warnings.forEach { warning ->
                Text(
                    text = warning,
                    style = Theme.typography.labelSmall,
                    color = Theme.colorScheme.tertiary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (item.answerId != null && item.maxPoints != null) {
                AppButton(
                    type = AppButtonType.Secondary,
                    size = AppButtonSize.Small,
                    text = stringResource(Res.string.edit),
                    onClick = onClickEdit,
                    modifier = Modifier.weight(1f)
                )
            }
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.remove),
                onClick = onClickRemove,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview
@Composable
private fun ManualGradePreviewCardPreview() {
    Theme {
        ManualGradePreviewCard(
            item = ParsedManualGradeImportItem(
                rowNumber = 2,
                answerId = 105L,
                studentCode = "A00001234",
                studentName = "مينا جورج",
                questionOrder = 3,
                questionType = QuestionType.ESSAY,
                questionText = "اشرح معنى المرد في القداس الإلهي",
                answerPreview = "إجابة الطالب المقالية هنا...",
                fileUrl = null,
                fileName = null,
                fileMimeType = null,
                audioDurationSeconds = null,
                maxPoints = 10.0,
                currentEarnedPoints = null,
                newEarnedPoints = 8.5,
                currentFeedback = null,
                newFeedback = "إجابة جيدة",
                valid = true,
                errors = emptyList(),
                warnings = emptyList()
            ),
            isDuplicateAnswerId = false,
            isValid = true,
            audioState = ExamAudioState(),
            onClickOpenFile = { _, _ -> },
            onToggleAudioUrl = { _, _ -> },
            onClickEdit = {},
            onClickRemove = {}
        )
    }
}
