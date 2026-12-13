package com.teEcclesia.materials.presentation.screen.adminMaterialEditor

import com.teEcclesia.exams.domain.model.AdminExamSummary
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.materials.domain.model.MaterialAttachment
import com.teEcclesia.materials.domain.model.MaterialStatus
import com.teEcclesia.shared.domain.utils.getToday
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

data class AdminMaterialEditorUiState(
    val levelId: Long = 0L,
    val levelName: String = "",
    val materialId: Long? = null,
    val status: MaterialStatus = MaterialStatus.DRAFT,
    val title: String = "",
    val description: String = "",
    val isCopticKeyboardEnabled: Boolean = false,
    val notifyStudents: Boolean = true,
    val notificationSentAt: LocalDateTime? = null,
    val availableYears: List<LookupResponse> = emptyList(),
    val selectedYearIds: Set<Long> = emptySet(),
    val topics: List<QuestionTopic> = emptyList(),
    val selectedTopic: QuestionTopic? = null,
    val selectedLesson: QuestionTopicLesson? = null,
    val availableExams: List<AdminExamSummary> = emptyList(),
    val selectedExam: AdminExamSummary? = null,
    val attachments: List<MaterialAttachment> = emptyList(),
    val editableExistingTitles: Map<Long, String> = emptyMap(),
    val stagedAttachments: List<StagedAttachment> = emptyList(),
    val uploadProgressCurrent: Int = 0,
    val uploadProgressTotal: Int = 0,
    val isCameraSupported: Boolean = true,
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val isSaving: Boolean = false,
    val isPublishing: Boolean = false,
    val isSendingNotification: Boolean = false,
    val isRecordingAudio: Boolean = false,
    val isDeleteConfirmVisible: Boolean = false,
    val showUnsavedChangesDialog: Boolean = false,
    val showNotifyConfirmDialog: Boolean = false,
    val isLinkDialogVisible: Boolean = false,
    val linkTitleInput: String = "",
    val linkUrlInput: String = "",
    val isTopicSheetVisible: Boolean = false,
    val isLessonSheetVisible: Boolean = false,
    val isExamSheetVisible: Boolean = false,
    val isScheduleDateDialogVisible: Boolean = false,
    val isScheduleTimeDialogVisible: Boolean = false,
    val pendingScheduleDate: LocalDate = getToday(),
    val pendingScheduleTime: LocalTime = LocalTime(9, 0),
    val hasUnsavedChanges: Boolean = false,
    val previewImageModel: Any? = null,
    val isPreviewImageVisible: Boolean = false,
    val previewPdfBytes: ByteArray? = null,
    val isPreviewPdfVisible: Boolean = false,
    val isPreviewPdfLoading: Boolean = false,
    val previewVideoSource: String? = null,
    val previewVideoTitle: String? = null,
    val isPreviewVideoVisible: Boolean = false
)
