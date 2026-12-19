package com.teEcclesia.exams.data.repository

import com.teEcclesia.designsystem.utils.compressImage
import com.teEcclesia.exams.data.dataSource.local.ExamLocalDataSource
import com.teEcclesia.exams.data.dataSource.local.ExamLocalFileStorage
import com.teEcclesia.exams.data.dataSource.local.toSubmitExamParam
import com.teEcclesia.exams.data.dataSource.remote.dto.AdminBankQuestionDetailDto
import com.teEcclesia.exams.data.dataSource.remote.dto.AdminBankQuestionSummaryDto
import com.teEcclesia.exams.data.dataSource.remote.dto.AdminExamDetailDto
import com.teEcclesia.exams.data.dataSource.remote.dto.AdminExamSubmissionsResponseDto
import com.teEcclesia.exams.data.dataSource.remote.dto.AdminExamSummaryDto
import com.teEcclesia.exams.data.dataSource.remote.dto.AdminGradingLogDto
import com.teEcclesia.exams.data.dataSource.remote.dto.AdminSubmissionDetailDto
import com.teEcclesia.exams.data.dataSource.remote.dto.BankInventoryItemDto
import com.teEcclesia.exams.data.dataSource.remote.dto.ConfirmManualGradeImportRequestDto
import com.teEcclesia.exams.data.dataSource.remote.dto.ConfirmQuestionImportRequestDto
import com.teEcclesia.exams.data.dataSource.remote.dto.ConfirmQuestionImportResponseDto
import com.teEcclesia.exams.data.dataSource.remote.dto.CreateQuestionTopicRequestDto
import com.teEcclesia.exams.data.dataSource.remote.dto.CreateTopicLessonRequestDto
import com.teEcclesia.exams.data.dataSource.remote.dto.DeaconsSchoolLevelExamCountDto
import com.teEcclesia.exams.data.dataSource.remote.dto.DirectGradeImportPreviewDto
import com.teEcclesia.exams.data.dataSource.remote.dto.ExamInsightsDto
import com.teEcclesia.exams.data.dataSource.remote.dto.ExamManagerDto
import com.teEcclesia.exams.data.dataSource.remote.dto.ExamMediaUploadResponseDto
import com.teEcclesia.exams.data.dataSource.remote.dto.ExamResultReleaseStatusDto
import com.teEcclesia.exams.data.dataSource.remote.dto.ExamSubmissionResponseDto
import com.teEcclesia.exams.data.dataSource.remote.dto.GradebookStudentDto
import com.teEcclesia.exams.data.dataSource.remote.dto.ManualGradeImportConfirmResponseDto
import com.teEcclesia.exams.data.dataSource.remote.dto.ManualGradeImportPreviewDto
import com.teEcclesia.exams.data.dataSource.remote.dto.QuestionImportPreviewDto
import com.teEcclesia.exams.data.dataSource.remote.dto.QuestionTopicDto
import com.teEcclesia.exams.data.dataSource.remote.dto.QuestionTopicLessonDto
import com.teEcclesia.exams.data.dataSource.remote.dto.RecordResourceInteractionRequestDto
import com.teEcclesia.exams.data.dataSource.remote.dto.SaveDirectGradesRequestDto
import com.teEcclesia.exams.data.dataSource.remote.dto.SaveDirectGradesResponseDto
import com.teEcclesia.exams.data.dataSource.remote.dto.StudentExamResultDetailDto
import com.teEcclesia.exams.data.dataSource.remote.dto.StudentExamSummaryDto
import com.teEcclesia.exams.data.dataSource.remote.dto.TakeExamDto
import com.teEcclesia.exams.data.dataSource.remote.dto.UpdateAttemptMaxScoreRequestDto
import com.teEcclesia.exams.data.dataSource.remote.dto.UpdateQuestionTopicRequestDto
import com.teEcclesia.exams.data.dataSource.remote.dto.UpdateTopicLessonRequestDto
import com.teEcclesia.exams.data.dataSource.remote.dto.toDomain
import com.teEcclesia.exams.data.dataSource.remote.dto.toDto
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
import com.teEcclesia.exams.domain.model.LocalExamAnswer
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
import com.teEcclesia.exams.domain.model.StudentExamStatus
import com.teEcclesia.exams.domain.model.StudentExamSummary
import com.teEcclesia.exams.domain.model.SubmitExamParam
import com.teEcclesia.exams.domain.model.TakeExam
import com.teEcclesia.exams.domain.model.UpdateExamManagerPermissionsParam
import com.teEcclesia.exams.domain.repository.ExamRepository
import com.teEcclesia.shared.data.dataSource.remote.dto.BasePagedData
import com.teEcclesia.shared.data.dataSource.remote.dto.toPagedData
import com.teEcclesia.shared.data.shared.BaseRepository
import com.teEcclesia.shared.domain.config.AppFlavorConfig
import com.teEcclesia.shared.domain.exception.InternetException
import com.teEcclesia.shared.domain.exception.NoNetworkException
import com.teEcclesia.shared.domain.exception.ServerErrorException
import com.teEcclesia.shared.domain.exception.UsernameOrPhoneNumberAlreadyExistsException
import com.teEcclesia.shared.domain.utils.PageQuery
import com.teEcclesia.shared.domain.utils.PagedData
import com.teEcclesia.shared.domain.utils.getNow
import com.teEcclesia.shared.domain.utils.toUtcInstant
import kotlinx.datetime.LocalDateTime
import io.ktor.client.HttpClient
import io.ktor.client.plugins.timeout
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.delete
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders

class ExamRepositoryImpl(
    client: HttpClient,
    private val appFlavorConfig: AppFlavorConfig,
    private val localDataSource: ExamLocalDataSource,
    private val localFileStorage: ExamLocalFileStorage
) : BaseRepository(client), ExamRepository {

    override suspend fun getTopics(levelId: Long): List<QuestionTopic> {
        return tryToExecute<List<QuestionTopicDto>> {
            get("/api/v1/exams/admin/levels/$levelId/topics")
        }.map { it.toDomain() }
    }

    override suspend fun createTopic(levelId: Long, name: String): QuestionTopic {
        return tryToExecute<QuestionTopicDto> {
            post("/api/v1/exams/admin/levels/$levelId/topics") {
                setBody(CreateQuestionTopicRequestDto(name = name))
            }
        }.toDomain()
    }

    override suspend fun updateTopic(
        levelId: Long,
        topicId: Long,
        name: String
    ): QuestionTopic {
        return tryToExecute<QuestionTopicDto> {
            put("/api/v1/exams/admin/levels/$levelId/topics/$topicId") {
                setBody(UpdateQuestionTopicRequestDto(name = name))
            }
        }.toDomain()
    }

    override suspend fun deleteTopic(levelId: Long, topicId: Long) {
        tryToExecute<Unit> {
            delete("/api/v1/exams/admin/levels/$levelId/topics/$topicId")
        }
    }

    override suspend fun createTopicLesson(
        levelId: Long,
        topicId: Long,
        lessonNumber: Int,
        title: String?
    ): QuestionTopicLesson {
        return tryToExecute<QuestionTopicLessonDto> {
            post("/api/v1/exams/admin/levels/$levelId/topics/$topicId/lessons") {
                setBody(
                    CreateTopicLessonRequestDto(
                        lessonNumber = lessonNumber,
                        title = title?.trim()?.ifEmpty { null }
                    )
                )
            }
        }.toDomain()
    }

    override suspend fun updateTopicLesson(
        levelId: Long,
        topicId: Long,
        lessonId: Long,
        lessonNumber: Int,
        title: String?
    ): QuestionTopicLesson {
        return tryToExecute<QuestionTopicLessonDto> {
            put("/api/v1/exams/admin/levels/$levelId/topics/$topicId/lessons/$lessonId") {
                setBody(
                    UpdateTopicLessonRequestDto(
                        lessonNumber = lessonNumber,
                        title = title?.trim()?.ifEmpty { null }
                    )
                )
            }
        }.toDomain()
    }

    override suspend fun deleteTopicLesson(levelId: Long, topicId: Long, lessonId: Long) {
        tryToExecute<Unit> {
            delete("/api/v1/exams/admin/levels/$levelId/topics/$topicId/lessons/$lessonId")
        }
    }

    override suspend fun getBankQuestions(
        levelId: Long,
        topicId: Long?,
        lessonId: Long?,
        questionType: QuestionType?,
        difficulty: QuestionDifficulty?,
        search: String?,
        pageQuery: PageQuery
    ): PagedData<AdminBankQuestionSummary> {
        return tryToExecute<BasePagedData<AdminBankQuestionSummaryDto>> {
            get("/api/v1/exams/admin/levels/$levelId/bank") {
                topicId?.let { parameter("topicId", it) }
                lessonId?.let { parameter("lessonId", it) }
                questionType?.let { parameter("questionType", it.name) }
                difficulty?.let { parameter("difficulty", it.name) }
                search?.trim()?.ifEmpty { null }?.let { parameter("search", it) }
                parameter("page", pageQuery.page)
                parameter("size", pageQuery.size)
            }
        }.toPagedData { it.toDomain() }
    }

    override suspend fun getBankInventory(levelId: Long): List<BankInventoryItem> {
        return tryToExecute<List<BankInventoryItemDto>> {
            get("/api/v1/exams/admin/levels/$levelId/bank/inventory")
        }.map { it.toDomain() }
    }

    override suspend fun getBankQuestionDetail(questionId: Long): AdminBankQuestionDetail {
        return tryToExecute<AdminBankQuestionDetailDto> {
            get("/api/v1/exams/admin/bank/$questionId")
        }.toDomain()
    }

    override suspend fun createBankQuestion(
        levelId: Long,
        param: SaveBankQuestionParam
    ): AdminBankQuestionDetail {
        return tryToExecute<AdminBankQuestionDetailDto> {
            post("/api/v1/exams/admin/levels/$levelId/bank") {
                setBody(param.toDto())
            }
        }.toDomain()
    }

    override suspend fun updateBankQuestion(
        questionId: Long,
        param: SaveBankQuestionParam
    ): AdminBankQuestionDetail {
        return tryToExecute<AdminBankQuestionDetailDto> {
            put("/api/v1/exams/admin/bank/$questionId") {
                setBody(param.toDto())
            }
        }.toDomain()
    }

    override suspend fun deleteBankQuestion(questionId: Long) {
        tryToExecute<Unit> {
            delete("/api/v1/exams/admin/bank/$questionId")
        }
    }

    override suspend fun uploadQuestionMedia(
        bytes: ByteArray,
        fileName: String,
        mimeType: String
    ): ExamMediaUpload {
        return uploadExamMedia(
            url = "/api/v1/exams/admin/media",
            bytes = bytes,
            fileName = fileName,
            mimeType = mimeType
        )
    }

    override suspend fun getLevelsWithExamCount(
        pageQuery: PageQuery
    ): PagedData<DeaconsSchoolLevelWithExamCount> {
        return tryToExecute<BasePagedData<DeaconsSchoolLevelExamCountDto>> {
            get("/api/v1/exams/admin/levels") {
                parameter("page", pageQuery.page)
                parameter("size", pageQuery.size)
            }
        }.toPagedData { it.toDomain() }
    }

    override suspend fun getAdminExamsByLevel(
        levelId: Long,
        pageQuery: PageQuery
    ): PagedData<AdminExamSummary> {
        return tryToExecute<BasePagedData<AdminExamSummaryDto>> {
            get("/api/v1/exams/admin/by-level/$levelId") {
                parameter("page", pageQuery.page)
                parameter("size", pageQuery.size)
            }
        }.toPagedData { it.toDomain() }
    }

    override suspend fun getAdminExamDetail(examId: Long): AdminExamDetail {
        return tryToExecute<AdminExamDetailDto> {
            get("/api/v1/exams/admin/$examId")
        }.toDomain()
    }

    override suspend fun createExam(param: CreateExamParam): AdminExamDetail {
        return tryToExecute<AdminExamDetailDto> {
            post("/api/v1/exams/admin") {
                setBody(param.toDto())
            }
        }.toDomain()
    }

    override suspend fun updateExam(examId: Long, param: CreateExamParam): AdminExamDetail {
        return tryToExecute<AdminExamDetailDto> {
            put("/api/v1/exams/admin/$examId") {
                setBody(param.toDto())
            }
        }.toDomain()
    }

    override suspend fun previewExamAsStudent(examId: Long): TakeExam {
        return tryToExecute<TakeExamDto> {
            get("/api/v1/exams/admin/$examId/preview") {
                header("X-App-Flavor", if (appFlavorConfig.isKidsVersion) FLAVOR_KIDS else FLAVOR_ADULTS)
            }
        }.toDomain()
    }

    override suspend fun getExamSubmissions(
        examId: Long,
        status: AdminSubmissionFilterStatus,
        pageQuery: PageQuery
    ): AdminExamSubmissionsPage {
        return tryToExecute<AdminExamSubmissionsResponseDto> {
            get("/api/v1/exams/admin/$examId/submissions") {
                parameter("status", status.name)
                parameter("page", pageQuery.page)
                parameter("size", pageQuery.size)
            }
        }.toDomain()
    }

    override suspend fun getSubmissionDetail(
        examId: Long,
        attemptId: String
    ): AdminSubmissionDetail {
        return tryToExecute<AdminSubmissionDetailDto> {
            get("/api/v1/exams/admin/$examId/submissions/$attemptId")
        }.toDomain()
    }

    override suspend fun gradeSubmission(
        examId: Long,
        attemptId: String,
        param: GradeSubmissionParam
    ): AdminSubmissionDetail {
        return tryToExecute<AdminSubmissionDetailDto> {
            put("/api/v1/exams/admin/$examId/submissions/$attemptId/grade") {
                setBody(param.toDto())
            }
        }.toDomain()
    }

    override suspend fun archiveSubmission(
        examId: Long,
        attemptId: String
    ): AdminSubmissionDetail {
        return tryToExecute<AdminSubmissionDetailDto> {
            post("/api/v1/exams/admin/$examId/submissions/$attemptId/archive")
        }.toDomain()
    }

    override suspend fun unarchiveSubmission(
        examId: Long,
        attemptId: String
    ): AdminSubmissionDetail {
        return tryToExecute<AdminSubmissionDetailDto> {
            post("/api/v1/exams/admin/$examId/submissions/$attemptId/unarchive")
        }.toDomain()
    }

    override suspend fun updateAttemptMaxScore(
        examId: Long,
        attemptId: String,
        maxPossibleScore: Double
    ): AdminSubmissionDetail {
        return tryToExecute<AdminSubmissionDetailDto> {
            put("/api/v1/exams/admin/$examId/submissions/$attemptId/max-score") {
                setBody(UpdateAttemptMaxScoreRequestDto(maxPossibleScore = maxPossibleScore))
            }
        }.toDomain()
    }

    override suspend fun getSubmissionGradingHistory(
        examId: Long,
        attemptId: String,
        pageQuery: PageQuery
    ): PagedData<AdminGradingLog> {
        return tryToExecute<BasePagedData<AdminGradingLogDto>> {
            get("/api/v1/exams/admin/$examId/submissions/$attemptId/grading-history") {
                parameter("page", pageQuery.page)
                parameter("size", pageQuery.size)
            }
        }.toPagedData { it.toDomain() }
    }

    override suspend fun getMyExams(pageQuery: PageQuery): PagedData<StudentExamSummary> {
        val page = tryToExecute<BasePagedData<StudentExamSummaryDto>> {
            get("/api/v1/exams/my-exams") {
                parameter("page", pageQuery.page)
                parameter("size", pageQuery.size)
            }
        }.toPagedData { it.toDomain() }
        val inactiveIds = page.data
            .filter { it.status != StudentExamStatus.ACTIVE }
            .map { it.id }
            .toSet()
        localDataSource.clearStaleInProgressDrafts(inactiveIds)
        return page
    }

    override suspend fun getExamDetailsForSolving(examId: Long): TakeExam {
        return try {
            tryToExecute<TakeExamDto> {
                get("/api/v1/exams/$examId/details") {
                    header("X-App-Flavor", if (appFlavorConfig.isKidsVersion) FLAVOR_KIDS else FLAVOR_ADULTS)
                }
            }.toDomain()
        } catch (e: NoNetworkException) {
            localDataSource.getDraft(examId)?.exam ?: throw e
        } catch (e: InternetException) {
            localDataSource.getDraft(examId)?.exam ?: throw e
        } catch (e: ServerErrorException) {
            localDataSource.getDraft(examId)?.exam ?: throw e
        }
    }

    override suspend fun uploadAnswerMedia(
        examId: Long,
        questionId: Long,
        bytes: ByteArray,
        fileName: String,
        mimeType: String
    ): ExamMediaUpload {
        return uploadExamMedia(
            url = "/api/v1/exams/$examId/questions/$questionId/upload",
            bytes = bytes,
            fileName = fileName,
            mimeType = mimeType
        )
    }

    override suspend fun submitExam(examId: Long, param: SubmitExamParam): ExamSubmissionResult {
        return tryToExecute<ExamSubmissionResponseDto> {
            post("/api/v1/exams/$examId/submit") {
                setBody(param.toDto())
            }
        }.toDomain()
    }

    override suspend fun recordResourceLinkInteraction(
        examId: Long,
        interactionType: ResourceLinkInteractionType,
        occurredAt: LocalDateTime?
    ) {
        tryToExecute<Unit> {
            post("/api/v1/exams/$examId/resource-interaction") {
                setBody(
                    RecordResourceInteractionRequestDto(
                        interactionType = interactionType,
                        occurredAt = occurredAt?.toUtcInstant()?.toString()
                    )
                )
            }
        }
    }

    override suspend fun downloadFileBytes(url: String): ByteArray {
        return tryToExecute {
            get(url) {
                timeout {
                    requestTimeoutMillis = MEDIA_TRANSFER_TIMEOUT_MS
                    socketTimeoutMillis = MEDIA_TRANSFER_TIMEOUT_MS
                }
            }
        }
    }

    override suspend fun getLocalExamDraft(examId: Long): LocalExamDraft? {
        return localDataSource.getDraft(examId)
    }

    override suspend fun getPendingSubmissionDrafts(): List<LocalExamDraft> {
        return localDataSource.getPendingSubmissionDrafts()
    }

    override suspend fun saveLocalExamDraft(draft: LocalExamDraft) {
        localDataSource.saveDraft(draft)
    }

    override suspend fun clearLocalExamDraft(examId: Long, attemptId: String) {
        localDataSource.clearDraft(examId, attemptId)
    }

    override suspend fun submitLocalExamDraft(draft: LocalExamDraft): ExamSubmissionResult {
        val updatedAnswers = uploadPendingMediaForDraft(draft)
        val param = draft.toSubmitExamParam(updatedAnswers)

        val result = try {
            submitExam(draft.exam.id, param)
        } catch (_: UsernameOrPhoneNumberAlreadyExistsException) {
            localDataSource.clearDraft(draft.exam.id, draft.exam.attemptId)
            return ExamSubmissionResult(
                attemptId = draft.exam.attemptId,
                examId = draft.exam.id,
                submittedAt = draft.pendingSubmittedAt ?: getNow()
            )
        }

        localDataSource.clearDraft(draft.exam.id, draft.exam.attemptId)
        return result
    }

    private suspend fun uploadPendingMediaForDraft(
        draft: LocalExamDraft
    ): Map<Long, LocalExamAnswer> {
        val updatedAnswers = draft.answers.toMutableMap()
        draft.answers.forEach { (questionId, answer) ->
            val pending = answer.pendingMedia ?: return@forEach
            if (answer.uploadedFileRelativePath.isNullOrBlank()) {
                val bytes = localFileStorage.readFile(pending.localFilePath)
                if (bytes.isNotEmpty()) {
                    val uploaded = uploadAnswerMedia(
                        examId = draft.exam.id,
                        questionId = questionId,
                        bytes = bytes,
                        fileName = pending.fileName,
                        mimeType = pending.mimeType
                    )
                    updatedAnswers[questionId] = answer.copy(
                        uploadedFileRelativePath = uploaded.relativePath,
                        uploadedFileUrl = uploaded.publicUrl,
                        uploadedFileName = pending.fileName,
                        uploadedFileMimeType = pending.mimeType,
                        uploadedFileSizeBytes = pending.fileSizeBytes,
                        audioDurationSeconds = pending.audioDurationSeconds,
                        pendingMedia = null
                    )
                    localDataSource.saveDraft(draft.copy(answers = updatedAnswers))
                }
            }
            localFileStorage.deleteFile(pending.localFilePath)
        }
        return updatedAnswers
    }

    override suspend fun stageLocalMediaFile(
        examId: Long,
        attemptId: String,
        questionId: Long,
        fileName: String,
        bytes: ByteArray
    ): String {
        return localFileStorage.saveFile(
            examId = examId,
            attemptId = attemptId,
            questionId = questionId,
            fileName = fileName,
            bytes = bytes
        )
    }

    override suspend fun getExamManagers(
        search: String?,
        includeAllServants: Boolean,
        pageQuery: PageQuery
    ): PagedData<ExamManager> {
        return tryToExecute<BasePagedData<ExamManagerDto>> {
            get("/api/v1/exams/admin/managers") {
                search?.trim()?.ifEmpty { null }?.let { parameter("search", it) }
                parameter("includeAllServants", includeAllServants)
                parameter("page", pageQuery.page)
                parameter("size", pageQuery.size)
            }
        }.toPagedData { it.toDomain() }
    }

    override suspend fun getExamManager(userId: String): ExamManager {
        return tryToExecute<ExamManagerDto> {
            get("/api/v1/exams/admin/managers/$userId")
        }.toDomain()
    }

    override suspend fun updateExamManagerPermissions(
        userId: String,
        param: UpdateExamManagerPermissionsParam
    ): ExamManager {
        return tryToExecute<ExamManagerDto> {
            put("/api/v1/exams/admin/managers/$userId") {
                setBody(param.toDto())
            }
        }.toDomain()
    }

    override suspend fun saveDirectGrades(
        examId: Long,
        entries: List<DirectGradeEntryParam>
    ): SaveDirectGradesResult {
        return tryToExecute<SaveDirectGradesResponseDto> {
            put("/api/v1/exams/admin/$examId/direct-grades") {
                setBody(SaveDirectGradesRequestDto(entries = entries.map { it.toDto() }))
            }
        }.toDomain()
    }

    override suspend fun deleteDirectGrade(examId: Long, studentId: String) {
        tryToExecute<Unit> {
            delete("/api/v1/exams/admin/$examId/direct-grades/$studentId")
        }
    }

    override suspend fun downloadDirectGradesImportTemplate(examId: Long): ByteArray {
        return downloadExcelBytes("/api/v1/exams/admin/$examId/direct-grades/import-template")
    }

    override suspend fun previewDirectGradesExcelImport(
        examId: Long,
        fileBytes: ByteArray,
        fileName: String
    ): DirectGradeImportPreview {
        return uploadExcelFile<DirectGradeImportPreviewDto>(
            url = "/api/v1/exams/admin/$examId/direct-grades/import/preview",
            fileBytes = fileBytes,
            fileName = fileName
        ).toDomain()
    }

    override suspend fun getExamInsights(examId: Long): ExamInsights {
        return tryToExecute<ExamInsightsDto> {
            get("/api/v1/exams/admin/$examId/insights")
        }.toDomain()
    }

    override suspend fun getExamGradebook(
        examId: Long,
        status: GradebookStudentStatus?,
        yearId: Long?,
        search: String?,
        sort: GradebookSortOption,
        pageQuery: PageQuery
    ): PagedData<GradebookStudent> {
        return tryToExecute<BasePagedData<GradebookStudentDto>> {
            get("/api/v1/exams/admin/$examId/gradebook") {
                status?.let { parameter("status", it.name) }
                yearId?.let { parameter("yearId", it) }
                search?.trim()?.ifEmpty { null }?.let { parameter("search", it) }
                parameter("sortBy", sort.name)
                parameter("page", pageQuery.page)
                parameter("size", pageQuery.size)
            }
        }.toPagedData { it.toDomain() }
    }

    override suspend fun exportExamExcel(examId: Long): ByteArray {
        return downloadExcelBytes("/api/v1/exams/admin/$examId/export-excel")
    }

    override suspend fun exportLevelGradebookExcel(levelId: Long, yearId: Long?): ByteArray {
        return downloadExcelBytes("/api/v1/exams/admin/levels/$levelId/export-excel") {
            yearId?.let { parameter("yearId", it) }
        }
    }

    override suspend fun publishExamResults(
        examId: Long,
        param: PublishExamResultsParam
    ): ExamResultReleaseStatus {
        return tryToExecute<ExamResultReleaseStatusDto> {
            post("/api/v1/exams/admin/$examId/publish-results") {
                setBody(param.toDto())
            }
        }.toDomain()
    }

    override suspend fun unpublishExamResults(examId: Long): ExamResultReleaseStatus {
        return tryToExecute<ExamResultReleaseStatusDto> {
            post("/api/v1/exams/admin/$examId/unpublish-results")
        }.toDomain()
    }

    override suspend fun getMyExamResult(examId: Long): StudentExamResultDetail {
        return tryToExecute<StudentExamResultDetailDto> {
            get("/api/v1/exams/$examId/my-result")
        }.toDomain()
    }

    override suspend fun downloadQuestionImportTemplate(levelId: Long): ByteArray {
        return downloadExcelBytes("/api/v1/exams/admin/levels/$levelId/bank/import-template")
    }

    override suspend fun previewQuestionExcelImport(
        levelId: Long,
        fileBytes: ByteArray,
        fileName: String
    ): QuestionImportPreview {
        return uploadExcelFile<QuestionImportPreviewDto>(
            url = "/api/v1/exams/admin/levels/$levelId/bank/import/preview",
            fileBytes = fileBytes,
            fileName = fileName
        ).toDomain()
    }

    override suspend fun confirmQuestionExcelImport(
        levelId: Long,
        items: List<ConfirmImportQuestionItemParam>
    ): ConfirmQuestionImportResult {
        return tryToExecute<ConfirmQuestionImportResponseDto> {
            post("/api/v1/exams/admin/levels/$levelId/bank/import/confirm") {
                setBody(ConfirmQuestionImportRequestDto(items = items.map { it.toDto() }))
            }
        }.toDomain()
    }

    override suspend fun exportManualGradingExcel(
        examId: Long,
        scope: ManualGradingExportScope,
        hideStudentIdentity: Boolean
    ): ByteArray {
        return downloadExcelBytes("/api/v1/exams/admin/$examId/manual-grades/export-excel") {
            parameter("scope", scope.name)
            parameter("hideStudentIdentity", hideStudentIdentity)
        }
    }

    override suspend fun previewManualGradesExcelImport(
        examId: Long,
        fileBytes: ByteArray,
        fileName: String
    ): ManualGradeImportPreview {
        return uploadExcelFile<ManualGradeImportPreviewDto>(
            url = "/api/v1/exams/admin/$examId/manual-grades/import/preview",
            fileBytes = fileBytes,
            fileName = fileName
        ).toDomain()
    }

    override suspend fun confirmManualGradesExcelImport(
        examId: Long,
        grades: List<ManualGradeEntryParam>
    ): ManualGradeImportConfirmResult {
        return tryToExecute<ManualGradeImportConfirmResponseDto> {
            post("/api/v1/exams/admin/$examId/manual-grades/import/confirm") {
                setBody(ConfirmManualGradeImportRequestDto(grades = grades.map { it.toDto() }))
            }
        }.toDomain()
    }

    private suspend fun downloadExcelBytes(
        url: String,
        configure: HttpRequestBuilder.() -> Unit = {}
    ): ByteArray {
        return tryToExecute {
            get(url) {
                timeout {
                    requestTimeoutMillis = MEDIA_TRANSFER_TIMEOUT_MS
                    socketTimeoutMillis = MEDIA_TRANSFER_TIMEOUT_MS
                }
                configure()
            }
        }
    }

    private suspend inline fun <reified T> uploadExcelFile(
        url: String,
        fileBytes: ByteArray,
        fileName: String
    ): T {
        return tryToExecute {
            post(url) {
                timeout {
                    requestTimeoutMillis = MEDIA_TRANSFER_TIMEOUT_MS
                    socketTimeoutMillis = MEDIA_TRANSFER_TIMEOUT_MS
                }
                setBody(
                    MultiPartFormDataContent(
                        formData {
                            append(
                                key = "file",
                                value = fileBytes,
                                headers = Headers.build {
                                    append(
                                        HttpHeaders.ContentDisposition,
                                        "filename=\"$fileName\""
                                    )
                                    append(HttpHeaders.ContentType, MIME_XLSX)
                                }
                            )
                        }
                    )
                )
            }
        }
    }

    private suspend fun uploadExamMedia(
        url: String,
        bytes: ByteArray,
        fileName: String,
        mimeType: String
    ): ExamMediaUpload {
        val isImage = mimeType.startsWith("image/", ignoreCase = true)
        val payloadBytes = if (isImage) {
            compressImage(bytes = bytes)
        } else {
            bytes
        }
        val effectiveMimeType = if (isImage) MIME_IMAGE_JPEG else mimeType
        val effectiveFileName = if (isImage) {
            val baseName = fileName.substringBeforeLast('.').ifEmpty { DEFAULT_IMAGE_NAME }
            "$baseName.jpg"
        } else {
            fileName
        }

        return tryToExecute<ExamMediaUploadResponseDto> {
            post(url) {
                timeout {
                    requestTimeoutMillis = MEDIA_TRANSFER_TIMEOUT_MS
                    socketTimeoutMillis = MEDIA_TRANSFER_TIMEOUT_MS
                }
                setBody(
                    MultiPartFormDataContent(
                        formData {
                            append(
                                key = "file",
                                value = payloadBytes,
                                headers = Headers.build {
                                    append(
                                        HttpHeaders.ContentDisposition,
                                        "filename=\"$effectiveFileName\""
                                    )
                                    append(HttpHeaders.ContentType, effectiveMimeType)
                                }
                            )
                        }
                    )
                )
            }
        }.toDomain()
    }

    private companion object {
        const val FLAVOR_KIDS = "KIDS"
        const val FLAVOR_ADULTS = "ADULTS"
        const val MIME_IMAGE_JPEG = "image/jpeg"
        const val MIME_XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        const val DEFAULT_IMAGE_NAME = "image"
        const val MEDIA_TRANSFER_TIMEOUT_MS = 120_000L
    }
}
