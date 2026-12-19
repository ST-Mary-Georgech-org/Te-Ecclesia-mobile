package com.teEcclesia.exams.domain.repository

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
import com.teEcclesia.exams.domain.model.ManualGradeEntryParam
import com.teEcclesia.exams.domain.model.ManualGradeImportConfirmResult
import com.teEcclesia.exams.domain.model.ManualGradeImportPreview
import com.teEcclesia.exams.domain.model.ManualGradingExportScope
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
import com.teEcclesia.shared.domain.utils.PageQuery
import com.teEcclesia.shared.domain.utils.PagedData
import kotlinx.datetime.LocalDateTime

interface ExamRepository {
    suspend fun getTopics(levelId: Long): List<QuestionTopic>
    suspend fun createTopic(levelId: Long, name: String): QuestionTopic
    suspend fun updateTopic(levelId: Long, topicId: Long, name: String): QuestionTopic
    suspend fun deleteTopic(levelId: Long, topicId: Long)

    suspend fun createTopicLesson(
        levelId: Long,
        topicId: Long,
        lessonNumber: Int,
        title: String?
    ): QuestionTopicLesson

    suspend fun updateTopicLesson(
        levelId: Long,
        topicId: Long,
        lessonId: Long,
        lessonNumber: Int,
        title: String?
    ): QuestionTopicLesson

    suspend fun deleteTopicLesson(levelId: Long, topicId: Long, lessonId: Long)

    suspend fun getBankQuestions(
        levelId: Long,
        topicId: Long?,
        lessonId: Long?,
        questionType: QuestionType?,
        difficulty: QuestionDifficulty?,
        search: String?,
        pageQuery: PageQuery
    ): PagedData<AdminBankQuestionSummary>

    suspend fun getBankInventory(levelId: Long): List<BankInventoryItem>
    suspend fun getBankQuestionDetail(questionId: Long): AdminBankQuestionDetail
    suspend fun createBankQuestion(levelId: Long, param: SaveBankQuestionParam): AdminBankQuestionDetail
    suspend fun updateBankQuestion(questionId: Long, param: SaveBankQuestionParam): AdminBankQuestionDetail
    suspend fun deleteBankQuestion(questionId: Long)
    suspend fun uploadQuestionMedia(bytes: ByteArray, fileName: String, mimeType: String): ExamMediaUpload

    suspend fun getLevelsWithExamCount(pageQuery: PageQuery): PagedData<DeaconsSchoolLevelWithExamCount>
    suspend fun getAdminExamsByLevel(levelId: Long, pageQuery: PageQuery): PagedData<AdminExamSummary>
    suspend fun getAdminExamDetail(examId: Long): AdminExamDetail
    suspend fun createExam(param: CreateExamParam): AdminExamDetail
    suspend fun updateExam(examId: Long, param: CreateExamParam): AdminExamDetail
    suspend fun previewExamAsStudent(examId: Long): TakeExam
    suspend fun getExamSubmissions(
        examId: Long,
        status: AdminSubmissionFilterStatus,
        pageQuery: PageQuery
    ): AdminExamSubmissionsPage

    suspend fun getSubmissionDetail(examId: Long, attemptId: String): AdminSubmissionDetail
    suspend fun gradeSubmission(examId: Long, attemptId: String, param: GradeSubmissionParam): AdminSubmissionDetail
    suspend fun archiveSubmission(examId: Long, attemptId: String): AdminSubmissionDetail
    suspend fun unarchiveSubmission(examId: Long, attemptId: String): AdminSubmissionDetail
    suspend fun updateAttemptMaxScore(
        examId: Long,
        attemptId: String,
        maxPossibleScore: Double
    ): AdminSubmissionDetail

    suspend fun getSubmissionGradingHistory(
        examId: Long,
        attemptId: String,
        pageQuery: PageQuery
    ): PagedData<AdminGradingLog>

    suspend fun getMyExams(pageQuery: PageQuery): PagedData<StudentExamSummary>
    suspend fun getExamDetailsForSolving(examId: Long): TakeExam
    suspend fun uploadAnswerMedia(
        examId: Long,
        questionId: Long,
        bytes: ByteArray,
        fileName: String,
        mimeType: String
    ): ExamMediaUpload

    suspend fun submitExam(examId: Long, param: SubmitExamParam): ExamSubmissionResult
    suspend fun recordResourceLinkInteraction(
        examId: Long,
        interactionType: ResourceLinkInteractionType,
        occurredAt: LocalDateTime?
    )
    suspend fun downloadFileBytes(url: String): ByteArray
    suspend fun getLocalExamDraft(examId: Long): LocalExamDraft?
    suspend fun getPendingSubmissionDrafts(): List<LocalExamDraft>
    suspend fun saveLocalExamDraft(draft: LocalExamDraft)
    suspend fun clearLocalExamDraft(examId: Long, attemptId: String)
    suspend fun submitLocalExamDraft(draft: LocalExamDraft): ExamSubmissionResult
    suspend fun stageLocalMediaFile(
        examId: Long,
        attemptId: String,
        questionId: Long,
        fileName: String,
        bytes: ByteArray
    ): String

    suspend fun getExamManagers(
        search: String?,
        includeAllServants: Boolean,
        pageQuery: PageQuery
    ): PagedData<ExamManager>

    suspend fun getExamManager(userId: String): ExamManager

    suspend fun updateExamManagerPermissions(
        userId: String,
        param: UpdateExamManagerPermissionsParam
    ): ExamManager

    suspend fun saveDirectGrades(
        examId: Long,
        entries: List<DirectGradeEntryParam>
    ): SaveDirectGradesResult

    suspend fun deleteDirectGrade(examId: Long, studentId: String)

    suspend fun downloadDirectGradesImportTemplate(examId: Long): ByteArray

    suspend fun previewDirectGradesExcelImport(
        examId: Long,
        fileBytes: ByteArray,
        fileName: String
    ): DirectGradeImportPreview

    suspend fun getExamInsights(examId: Long): ExamInsights

    suspend fun getExamGradebook(
        examId: Long,
        status: GradebookStudentStatus?,
        yearId: Long?,
        search: String?,
        sort: GradebookSortOption,
        pageQuery: PageQuery
    ): PagedData<GradebookStudent>

    suspend fun exportExamExcel(examId: Long): ByteArray

    suspend fun exportLevelGradebookExcel(levelId: Long, yearId: Long?): ByteArray

    suspend fun publishExamResults(
        examId: Long,
        param: PublishExamResultsParam
    ): ExamResultReleaseStatus

    suspend fun unpublishExamResults(examId: Long): ExamResultReleaseStatus

    suspend fun getMyExamResult(examId: Long): StudentExamResultDetail

    suspend fun downloadQuestionImportTemplate(levelId: Long): ByteArray

    suspend fun previewQuestionExcelImport(
        levelId: Long,
        fileBytes: ByteArray,
        fileName: String
    ): QuestionImportPreview

    suspend fun confirmQuestionExcelImport(
        levelId: Long,
        items: List<ConfirmImportQuestionItemParam>
    ): ConfirmQuestionImportResult

    suspend fun exportManualGradingExcel(
        examId: Long,
        scope: ManualGradingExportScope,
        hideStudentIdentity: Boolean
    ): ByteArray

    suspend fun previewManualGradesExcelImport(
        examId: Long,
        fileBytes: ByteArray,
        fileName: String
    ): ManualGradeImportPreview

    suspend fun confirmManualGradesExcelImport(
        examId: Long,
        grades: List<ManualGradeEntryParam>
    ): ManualGradeImportConfirmResult
}
