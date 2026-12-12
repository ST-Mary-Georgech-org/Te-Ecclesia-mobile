package com.teEcclesia.exams.presentation.screen.takeExam

import com.teEcclesia.exams.domain.model.AdminBankQuestionDetail
import com.teEcclesia.exams.domain.model.AdminBankQuestionSummary
import com.teEcclesia.exams.domain.model.AdminExamDetail
import com.teEcclesia.exams.domain.model.AdminExamSubmissionsPage
import com.teEcclesia.exams.domain.model.AdminExamSummary
import com.teEcclesia.exams.domain.model.AdminGradingLog
import com.teEcclesia.exams.domain.model.AdminSubmissionDetail
import com.teEcclesia.exams.domain.model.AdminSubmissionFilterStatus
import com.teEcclesia.exams.domain.model.BankInventoryItem
import com.teEcclesia.exams.domain.model.ConfirmImportQuestionItemParam
import com.teEcclesia.exams.domain.model.ConfirmQuestionImportResult
import com.teEcclesia.exams.domain.model.CreateExamParam
import com.teEcclesia.exams.domain.model.DeaconsSchoolLevelWithExamCount
import com.teEcclesia.exams.domain.model.DirectGradeEntryParam
import com.teEcclesia.exams.domain.model.DirectGradeImportPreview
import com.teEcclesia.exams.domain.model.ExamInsights
import com.teEcclesia.exams.domain.model.ExamManager
import com.teEcclesia.exams.domain.model.ExamMediaUpload
import com.teEcclesia.exams.domain.model.ExamResultReleaseStatus
import com.teEcclesia.exams.domain.model.ExamSubmissionResult
import com.teEcclesia.exams.domain.model.GradeSubmissionParam
import com.teEcclesia.exams.domain.model.GradebookSortOption
import com.teEcclesia.exams.domain.model.GradebookStudent
import com.teEcclesia.exams.domain.model.GradebookStudentStatus
import com.teEcclesia.exams.domain.model.LocalExamDraft
import com.teEcclesia.exams.domain.model.PublishExamResultsParam
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionImportPreview
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.domain.model.ResourceLinkInteractionType
import com.teEcclesia.exams.domain.model.SaveBankQuestionParam
import com.teEcclesia.exams.domain.model.SaveDirectGradesResult
import com.teEcclesia.exams.domain.model.StudentExamResultDetail
import com.teEcclesia.exams.domain.model.StudentExamSummary
import com.teEcclesia.exams.domain.model.SubmitExamParam
import com.teEcclesia.exams.domain.model.TakeExam
import com.teEcclesia.exams.domain.model.UpdateExamManagerPermissionsParam
import com.teEcclesia.exams.domain.repository.ExamRepository
import com.teEcclesia.shared.domain.utils.PageQuery
import com.teEcclesia.shared.domain.utils.PagedData
import kotlinx.datetime.LocalDateTime

internal class FakeExamRepository(
    private val takeExam: TakeExam,
    var localDraft: LocalExamDraft? = null,
    var interactionFailure: Throwable? = null
) : ExamRepository {

    val savedDrafts = mutableListOf<LocalExamDraft>()
    val recordedInteractions = mutableListOf<Pair<ResourceLinkInteractionType, LocalDateTime?>>()
    val submittedParams = mutableListOf<SubmitExamParam>()

    override suspend fun getExamDetailsForSolving(examId: Long): TakeExam = takeExam

    override suspend fun previewExamAsStudent(examId: Long): TakeExam = takeExam

    override suspend fun getLocalExamDraft(examId: Long): LocalExamDraft? = localDraft

    override suspend fun saveLocalExamDraft(draft: LocalExamDraft) {
        localDraft = draft
        savedDrafts += draft
    }

    override suspend fun recordResourceLinkInteraction(
        examId: Long,
        interactionType: ResourceLinkInteractionType,
        occurredAt: LocalDateTime?
    ) {
        interactionFailure?.let { throw it }
        recordedInteractions += interactionType to occurredAt
    }

    override suspend fun submitExam(examId: Long, param: SubmitExamParam): ExamSubmissionResult {
        submittedParams += param
        return ExamSubmissionResult(
            attemptId = takeExam.attemptId,
            examId = examId,
            submittedAt = param.submittedAt ?: takeExam.effectiveEndAt
        )
    }

    override suspend fun submitLocalExamDraft(draft: LocalExamDraft): ExamSubmissionResult {
        return ExamSubmissionResult(
            attemptId = draft.exam.attemptId,
            examId = draft.exam.id,
            submittedAt = draft.pendingSubmittedAt ?: draft.exam.effectiveEndAt
        )
    }

    override suspend fun clearLocalExamDraft(examId: Long, attemptId: String) {
        localDraft = null
    }

    override suspend fun getTopics(levelId: Long): List<QuestionTopic> = error("Unused")
    override suspend fun createTopic(levelId: Long, name: String): QuestionTopic = error("Unused")
    override suspend fun updateTopic(levelId: Long, topicId: Long, name: String): QuestionTopic = error("Unused")
    override suspend fun deleteTopic(levelId: Long, topicId: Long) = error("Unused")
    override suspend fun createTopicLesson(levelId: Long, topicId: Long, lessonNumber: Int, title: String?): QuestionTopicLesson = error("Unused")
    override suspend fun updateTopicLesson(levelId: Long, topicId: Long, lessonId: Long, lessonNumber: Int, title: String?): QuestionTopicLesson = error("Unused")
    override suspend fun deleteTopicLesson(levelId: Long, topicId: Long, lessonId: Long) = error("Unused")
    override suspend fun getBankQuestions(levelId: Long, topicId: Long?, lessonId: Long?, questionType: QuestionType?, difficulty: QuestionDifficulty?, search: String?, pageQuery: PageQuery): PagedData<AdminBankQuestionSummary> = error("Unused")
    override suspend fun getBankInventory(levelId: Long): List<BankInventoryItem> = error("Unused")
    override suspend fun getBankQuestionDetail(questionId: Long): AdminBankQuestionDetail = error("Unused")
    override suspend fun createBankQuestion(levelId: Long, param: SaveBankQuestionParam): AdminBankQuestionDetail = error("Unused")
    override suspend fun updateBankQuestion(questionId: Long, param: SaveBankQuestionParam): AdminBankQuestionDetail = error("Unused")
    override suspend fun deleteBankQuestion(questionId: Long) = error("Unused")
    override suspend fun uploadQuestionMedia(bytes: ByteArray, fileName: String, mimeType: String): ExamMediaUpload = error("Unused")
    override suspend fun getLevelsWithExamCount(pageQuery: PageQuery): PagedData<DeaconsSchoolLevelWithExamCount> = error("Unused")
    override suspend fun getAdminExamsByLevel(levelId: Long, pageQuery: PageQuery): PagedData<AdminExamSummary> = error("Unused")
    override suspend fun getAdminExamDetail(examId: Long): AdminExamDetail = error("Unused")
    override suspend fun createExam(param: CreateExamParam): AdminExamDetail = error("Unused")
    override suspend fun updateExam(examId: Long, param: CreateExamParam): AdminExamDetail = error("Unused")
    override suspend fun getExamSubmissions(examId: Long, status: AdminSubmissionFilterStatus, pageQuery: PageQuery): AdminExamSubmissionsPage = error("Unused")
    override suspend fun getSubmissionDetail(examId: Long, attemptId: String): AdminSubmissionDetail = error("Unused")
    override suspend fun gradeSubmission(examId: Long, attemptId: String, param: GradeSubmissionParam): AdminSubmissionDetail = error("Unused")
    override suspend fun archiveSubmission(examId: Long, attemptId: String): AdminSubmissionDetail = error("Unused")
    override suspend fun unarchiveSubmission(examId: Long, attemptId: String): AdminSubmissionDetail = error("Unused")
    override suspend fun updateAttemptMaxScore(examId: Long, attemptId: String, maxPossibleScore: Double): AdminSubmissionDetail = error("Unused")
    override suspend fun getSubmissionGradingHistory(examId: Long, attemptId: String, pageQuery: PageQuery): PagedData<AdminGradingLog> = error("Unused")
    override suspend fun getMyExams(pageQuery: PageQuery): PagedData<StudentExamSummary> = error("Unused")
    override suspend fun uploadAnswerMedia(examId: Long, questionId: Long, bytes: ByteArray, fileName: String, mimeType: String): ExamMediaUpload = error("Unused")
    override suspend fun downloadFileBytes(url: String): ByteArray = error("Unused")
    override suspend fun getPendingSubmissionDrafts(): List<LocalExamDraft> = emptyList()
    override suspend fun stageLocalMediaFile(examId: Long, attemptId: String, questionId: Long, fileName: String, bytes: ByteArray): String = error("Unused")
    override suspend fun getExamManagers(search: String?, includeAllServants: Boolean, pageQuery: PageQuery): PagedData<ExamManager> = error("Unused")
    override suspend fun getExamManager(userId: String): ExamManager = error("Unused")
    override suspend fun updateExamManagerPermissions(userId: String, param: UpdateExamManagerPermissionsParam): ExamManager = error("Unused")
    override suspend fun saveDirectGrades(examId: Long, entries: List<DirectGradeEntryParam>): SaveDirectGradesResult = error("Unused")
    override suspend fun deleteDirectGrade(examId: Long, studentId: String) = error("Unused")
    override suspend fun downloadDirectGradesImportTemplate(examId: Long): ByteArray = error("Unused")
    override suspend fun previewDirectGradesExcelImport(examId: Long, fileBytes: ByteArray, fileName: String): DirectGradeImportPreview = error("Unused")
    override suspend fun getExamInsights(examId: Long): ExamInsights = error("Unused")
    override suspend fun getExamGradebook(examId: Long, status: GradebookStudentStatus?, yearId: Long?, search: String?, sort: GradebookSortOption, pageQuery: PageQuery): PagedData<GradebookStudent> = error("Unused")
    override suspend fun exportExamExcel(examId: Long): ByteArray = error("Unused")
    override suspend fun exportLevelGradebookExcel(levelId: Long, yearId: Long?): ByteArray = error("Unused")
    override suspend fun publishExamResults(examId: Long, param: PublishExamResultsParam): ExamResultReleaseStatus = error("Unused")
    override suspend fun unpublishExamResults(examId: Long): ExamResultReleaseStatus = error("Unused")
    override suspend fun getMyExamResult(examId: Long): StudentExamResultDetail = error("Unused")
    override suspend fun downloadQuestionImportTemplate(levelId: Long): ByteArray = error("Unused")
    override suspend fun previewQuestionExcelImport(levelId: Long, fileBytes: ByteArray, fileName: String): QuestionImportPreview = error("Unused")
    override suspend fun confirmQuestionExcelImport(levelId: Long, items: List<ConfirmImportQuestionItemParam>): ConfirmQuestionImportResult = error("Unused")
}
