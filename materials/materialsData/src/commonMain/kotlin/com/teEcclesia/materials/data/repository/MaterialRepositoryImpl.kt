package com.teEcclesia.materials.data.repository

import com.teEcclesia.designsystem.utils.compressImage
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.materials.data.dataSource.local.MaterialsLocalDataSource
import com.teEcclesia.materials.data.dataSource.remote.dto.AddLinkAttachmentRequestDto
import com.teEcclesia.materials.data.dataSource.remote.dto.AdminMaterialDto
import com.teEcclesia.materials.data.dataSource.remote.dto.CreateMaterialRequestDto
import com.teEcclesia.materials.data.dataSource.remote.dto.MaterialActivityLogDto
import com.teEcclesia.materials.data.dataSource.remote.dto.MaterialAttachmentDto
import com.teEcclesia.materials.data.dataSource.remote.dto.MaterialInsightsOverviewDto
import com.teEcclesia.materials.data.dataSource.remote.dto.MaterialStudentInsightDto
import com.teEcclesia.materials.data.dataSource.remote.dto.MaterialToggleResponseDto
import com.teEcclesia.materials.data.dataSource.remote.dto.MaterialTopicDto
import com.teEcclesia.materials.data.dataSource.remote.dto.OfflineSyncRequestDto
import com.teEcclesia.materials.data.dataSource.remote.dto.OfflineSyncResponseDto
import com.teEcclesia.materials.data.dataSource.remote.dto.PublishMaterialRequestDto
import com.teEcclesia.materials.data.dataSource.remote.dto.RecordMaterialInteractionRequestDto
import com.teEcclesia.materials.data.dataSource.remote.dto.ReorderAttachmentsRequestDto
import com.teEcclesia.materials.data.dataSource.remote.dto.ScheduleMaterialRequestDto
import com.teEcclesia.materials.data.dataSource.remote.dto.StorageUsageDto
import com.teEcclesia.materials.data.dataSource.remote.dto.StudentMaterialDetailsDto
import com.teEcclesia.materials.data.dataSource.remote.dto.StudentMaterialProgressDto
import com.teEcclesia.materials.data.dataSource.remote.dto.StudentMaterialSummaryDto
import com.teEcclesia.materials.data.dataSource.remote.dto.UpdateMaterialAttachmentTitleRequestDto
import com.teEcclesia.materials.data.dataSource.remote.dto.UpdateMaterialRequestDto
import com.teEcclesia.materials.data.dataSource.remote.dto.toDomain
import com.teEcclesia.materials.domain.model.AdminMaterial
import com.teEcclesia.materials.domain.model.CreateMaterialParam
import com.teEcclesia.materials.domain.model.MaterialActivityLog
import com.teEcclesia.materials.domain.model.MaterialAttachment
import com.teEcclesia.materials.domain.model.MaterialAttachmentType
import com.teEcclesia.materials.domain.model.MaterialInsightsOverview
import com.teEcclesia.materials.domain.model.MaterialInteractionType
import com.teEcclesia.materials.domain.model.MaterialStatus
import com.teEcclesia.materials.domain.model.MaterialStudentFilterStatus
import com.teEcclesia.materials.domain.model.MaterialStudentInsight
import com.teEcclesia.materials.domain.model.MaterialToggleResult
import com.teEcclesia.materials.domain.model.StorageUsage
import com.teEcclesia.materials.domain.model.StudentMaterialDetails
import com.teEcclesia.materials.domain.model.StudentMaterialProgress
import com.teEcclesia.materials.domain.model.StudentMaterialSummary
import com.teEcclesia.materials.domain.model.UpdateMaterialParam
import com.teEcclesia.materials.domain.repository.MaterialRepository
import com.teEcclesia.shared.data.dataSource.remote.dto.BasePagedData
import com.teEcclesia.shared.data.dataSource.remote.dto.toPagedData
import com.teEcclesia.shared.data.shared.BaseRepository
import com.teEcclesia.shared.domain.exception.InvalidRequestException
import com.teEcclesia.shared.domain.utils.PageQuery
import com.teEcclesia.shared.domain.utils.PagedData
import com.teEcclesia.shared.domain.utils.toUtcInstant
import io.ktor.client.HttpClient
import io.ktor.client.plugins.timeout
import io.ktor.client.request.delete
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import kotlinx.datetime.LocalDateTime

class MaterialRepositoryImpl(
    client: HttpClient,
    private val localDataSource: MaterialsLocalDataSource
) : BaseRepository(client), MaterialRepository {

    override suspend fun getStudentMaterials(
        levelId: Long?,
        topicId: Long?,
        lessonId: Long?,
        attachmentType: MaterialAttachmentType?,
        bookmarkedOnly: Boolean,
        studied: Boolean?,
        offlineOnly: Boolean,
        search: String?,
        pageQuery: PageQuery
    ): PagedData<StudentMaterialSummary> {
        if (offlineOnly) {
            return getOfflineFilteredMaterials(
                levelId = levelId,
                topicId = topicId,
                lessonId = lessonId,
                attachmentType = attachmentType,
                bookmarkedOnly = bookmarkedOnly,
                studied = studied,
                search = search,
                pageQuery = pageQuery
            )
        }

        val normalizedSearch = search?.trim()?.ifEmpty { null }
        val pagedDto = tryToExecute<BasePagedData<StudentMaterialSummaryDto>> {
            get("/api/v1/materials") {
                timeout {
                    connectTimeoutMillis = READ_CONNECT_TIMEOUT_MS
                    requestTimeoutMillis = READ_REQUEST_TIMEOUT_MS
                }
                levelId?.let { parameter("levelId", it) }
                topicId?.let { parameter("topicId", it) }
                lessonId?.let { parameter("lessonId", it) }
                attachmentType?.let { parameter("attachmentType", it.name) }
                parameter("bookmarkedOnly", false)
                studied?.let { parameter("studied", it) }
                normalizedSearch?.let { parameter("search", it) }
                parameter("page", pageQuery.page)
                parameter("size", pageQuery.size)
            }
        }
        val allAttachmentIds = pagedDto.content.orEmpty()
            .flatMap { material -> material.attachments.map { it.id } }
        val cachedPaths = localDataSource.getCachedAttachmentPathsMap(allAttachmentIds)
        val pinnedIds = localDataSource.getPinnedMaterialIds()
        val mapped = pagedDto.toPagedData { dto ->
            val domain = dto.toDomain(cachedPaths)
            domain.copy(pinnedByAdmin = false, bookmarked = domain.id in pinnedIds)
        }
        localDataSource.cacheMaterialSummaries(mapped.data)
        val isUnfilteredFullResult = pageQuery.page == 0 &&
            mapped.isLastPage &&
            topicId == null &&
            lessonId == null &&
            attachmentType == null &&
            !bookmarkedOnly &&
            studied == null &&
            normalizedSearch == null
        if (isUnfilteredFullResult) {
            localDataSource.reconcileCachedMaterialsForFullPage(
                levelId = levelId,
                freshMaterialIds = mapped.data.map { it.id }.toSet()
            )
        }
        val finalData = mapped.data
            .let { list -> if (bookmarkedOnly) list.filter { it.bookmarked } else list }
            .sortedByDescending { it.bookmarked }
        return mapped.copy(data = finalData)
    }

    override suspend fun getStudentMaterialDetails(materialId: Long): StudentMaterialDetails {
        val dto = tryToExecute<StudentMaterialDetailsDto> {
            get("/api/v1/materials/$materialId") {
                timeout {
                    connectTimeoutMillis = READ_CONNECT_TIMEOUT_MS
                    requestTimeoutMillis = READ_REQUEST_TIMEOUT_MS
                }
            }
        }
        val cachedPaths = localDataSource.getCachedAttachmentPathsMap(
            dto.attachments.map { it.id }
        )
        val pinnedIds = localDataSource.getPinnedMaterialIds()
        val rawDetails = dto.toDomain(cachedPaths)
        val details = rawDetails.copy(pinnedByAdmin = false, bookmarked = rawDetails.id in pinnedIds)
        localDataSource.cacheMaterialDetails(details)
        return details
    }

    override suspend fun recordInteraction(
        materialId: Long,
        interactionType: MaterialInteractionType,
        attachmentId: Long?
    ) {
        tryToExecute<Unit> {
            post("/api/v1/materials/$materialId/interactions") {
                setBody(
                    RecordMaterialInteractionRequestDto(
                        interactionType = interactionType,
                        attachmentId = attachmentId
                    )
                )
            }
        }
    }

    override suspend fun toggleStudied(materialId: Long): MaterialToggleResult {
        return tryToExecute<MaterialToggleResponseDto> {
            post("/api/v1/materials/$materialId/toggle-studied")
        }.toDomain()
    }

    override suspend fun toggleBookmark(materialId: Long): MaterialToggleResult {
        val nowPinned = localDataSource.toggleLocalPin(materialId)
        return MaterialToggleResult(
            materialId = materialId,
            studied = false,
            bookmarked = nowPinned,
            studiedAt = null,
            bookmarkedAt = null
        )
    }

    override suspend fun getMyProgress(levelId: Long?): StudentMaterialProgress {
        return tryToExecute<StudentMaterialProgressDto> {
            get("/api/v1/materials/my-progress") {
                levelId?.let { parameter("levelId", it) }
            }
        }.toDomain()
    }

    override suspend fun getStudentTopics(levelId: Long?): List<QuestionTopic> {
        return tryToExecute<List<MaterialTopicDto>> {
            get("/api/v1/materials/topics") {
                levelId?.let { parameter("levelId", it) }
            }
        }.map { it.toDomain() }
    }

    override suspend fun syncOfflineCache(): List<Long> {
        val cachedMaterialIds = localDataSource.getAllCachedMaterialIds()
        val cachedAttachmentIds = localDataSource.getAllOfflineCachedAttachmentIds()
        if (cachedMaterialIds.isEmpty() && cachedAttachmentIds.isEmpty()) return emptyList()
        val response = tryToExecute<OfflineSyncResponseDto> {
            post("/api/v1/materials/offline-sync") {
                setBody(
                    OfflineSyncRequestDto(
                        materialIds = cachedMaterialIds,
                        attachmentIds = cachedAttachmentIds
                    )
                )
            }
        }
        if (response.removedMaterialIds.isNotEmpty()) {
            localDataSource.removeCachedMaterials(response.removedMaterialIds)
        }
        if (response.removedAttachmentIds.isNotEmpty()) {
            localDataSource.removeOfflineAttachments(response.removedAttachmentIds)
        }
        return response.removedAttachmentIds
    }

    override suspend fun openOrDownloadAttachmentOffline(attachment: MaterialAttachment): String {
        val existingPath = localDataSource.getValidOfflinePath(attachment.id)
        if (existingPath != null) return existingPath

        val url = attachment.fileUrl?.trim()?.ifEmpty { null }
            ?: throw InvalidRequestException(null)
        val bytes = tryToExecute<ByteArray> {
            get(url) {
                timeout {
                    requestTimeoutMillis = MEDIA_TRANSFER_TIMEOUT_MS
                    socketTimeoutMillis = MEDIA_TRANSFER_TIMEOUT_MS
                }
            }
        }
        return localDataSource.saveOfflineAttachmentFile(attachment, bytes)
    }

    override suspend fun downloadAttachmentBytes(attachment: MaterialAttachment): ByteArray {
        val existingPath = localDataSource.getValidOfflinePath(attachment.id)
        if (existingPath != null) {
            val cachedBytes = localDataSource.readOfflineAttachmentFile(existingPath)
            if (cachedBytes != null) return cachedBytes
        }
        val url = attachment.fileUrl?.trim()?.ifEmpty { null }
            ?: throw InvalidRequestException(null)
        val bytes = tryToExecute<ByteArray> {
            get(url) {
                timeout {
                    requestTimeoutMillis = MEDIA_TRANSFER_TIMEOUT_MS
                    socketTimeoutMillis = MEDIA_TRANSFER_TIMEOUT_MS
                }
            }
        }
        localDataSource.saveOfflineAttachmentFile(attachment, bytes)
        return bytes
    }

    override suspend fun getCachedMaterialsOffline(levelId: Long?): List<StudentMaterialSummary> {
        return localDataSource.getCachedMaterials(levelId, onlyWithOfflineAttachments = false)
    }

    override suspend fun getCachedMaterialDetailsOffline(materialId: Long): StudentMaterialDetails? {
        return localDataSource.getCachedMaterialDetails(materialId)
    }

    override suspend fun createMaterial(param: CreateMaterialParam): AdminMaterial {
        val dto = tryToExecute<AdminMaterialDto> {
            post("/api/v1/materials/admin") {
                setBody(
                    CreateMaterialRequestDto(
                        title = param.title.trim(),
                        description = param.description?.trim()?.ifEmpty { null },
                        levelId = param.levelId,
                        topicId = param.topicId,
                        lessonId = param.lessonId,
                        linkedExamId = param.linkedExamId,
                        targetYearIds = param.targetYearIds,
                        pinnedByAdmin = param.pinnedByAdmin
                    )
                )
            }
        }
        return mapAdminMaterialWithCache(dto)
    }

    override suspend fun updateMaterial(materialId: Long, param: UpdateMaterialParam): AdminMaterial {
        val dto = tryToExecute<AdminMaterialDto> {
            put("/api/v1/materials/admin/$materialId") {
                setBody(
                    UpdateMaterialRequestDto(
                        title = param.title.trim(),
                        description = param.description?.trim()?.ifEmpty { null },
                        topicId = param.topicId,
                        lessonId = param.lessonId,
                        linkedExamId = param.linkedExamId,
                        targetYearIds = param.targetYearIds,
                        pinnedByAdmin = param.pinnedByAdmin
                    )
                )
            }
        }
        return mapAdminMaterialWithCache(dto)
    }

    override suspend fun getAdminMaterials(
        levelId: Long?,
        status: MaterialStatus?,
        topicId: Long?,
        search: String?,
        pageQuery: PageQuery
    ): PagedData<AdminMaterial> {
        val normalizedSearch = search?.trim()?.ifEmpty { null }
        val pagedDto = tryToExecute<BasePagedData<AdminMaterialDto>> {
            get("/api/v1/materials/admin") {
                levelId?.let { parameter("levelId", it) }
                status?.let { parameter("status", it.name) }
                topicId?.let { parameter("topicId", it) }
                normalizedSearch?.let { parameter("search", it) }
                parameter("page", pageQuery.page)
                parameter("size", pageQuery.size)
            }
        }
        val attachmentIds = pagedDto.content.orEmpty()
            .flatMap { material -> material.attachments.map { it.id } }
        val cachedPaths = localDataSource.getCachedAttachmentPathsMap(attachmentIds)
        return pagedDto.toPagedData { it.toDomain(cachedPaths) }
    }

    override suspend fun getAdminMaterialDetails(materialId: Long): AdminMaterial {
        val dto = tryToExecute<AdminMaterialDto> {
            get("/api/v1/materials/admin/$materialId")
        }
        return mapAdminMaterialWithCache(dto)
    }

    override suspend fun deleteMaterial(materialId: Long) {
        tryToExecute<Unit> {
            delete("/api/v1/materials/admin/$materialId")
        }
        localDataSource.removeCachedMaterial(materialId)
    }

    override suspend fun uploadAttachment(
        materialId: Long,
        attachmentType: MaterialAttachmentType,
        title: String,
        fileBytes: ByteArray,
        fileName: String,
        mimeType: String,
        durationSeconds: Int?
    ): MaterialAttachment {
        val isImage = attachmentType == MaterialAttachmentType.IMAGE
        val payloadBytes = if (isImage) {
            compressImage(
                bytes = fileBytes,
                maxDimension = IMAGE_MAX_DIMENSION,
                quality = IMAGE_COMPRESSION_QUALITY
            )
        } else {
            fileBytes
        }
        val effectiveMimeType = if (isImage) MIME_IMAGE_JPEG else mimeType
        val effectiveFileName = if (isImage) {
            val baseName = fileName.substringBeforeLast('.').ifEmpty { DEFAULT_IMAGE_NAME }
            "$baseName.jpg"
        } else {
            fileName
        }

        val dto = tryToExecute<MaterialAttachmentDto> {
            post("/api/v1/materials/admin/$materialId/attachments/upload") {
                timeout {
                    requestTimeoutMillis = MEDIA_TRANSFER_TIMEOUT_MS
                    socketTimeoutMillis = MEDIA_TRANSFER_TIMEOUT_MS
                }
                setBody(
                    MultiPartFormDataContent(
                        formData {
                            append("attachmentType", attachmentType.name)
                            append("title", title.trim())
                            durationSeconds?.let { append("durationSeconds", it.toString()) }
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
        }
        return dto.toDomain(localDataSource.getValidOfflinePath(dto.id))
    }

    override suspend fun addLinkAttachment(
        materialId: Long,
        title: String,
        url: String
    ): MaterialAttachment {
        val dto = tryToExecute<MaterialAttachmentDto> {
            post("/api/v1/materials/admin/$materialId/attachments/link") {
                setBody(
                    AddLinkAttachmentRequestDto(
                        title = title.trim(),
                        url = url.trim()
                    )
                )
            }
        }
        return dto.toDomain(null)
    }

    override suspend fun updateAttachmentTitle(
        materialId: Long,
        attachmentId: Long,
        title: String
    ): MaterialAttachment {
        val dto = tryToExecute<MaterialAttachmentDto> {
            patch("/api/v1/materials/admin/$materialId/attachments/$attachmentId") {
                setBody(UpdateMaterialAttachmentTitleRequestDto(title = title.trim()))
            }
        }
        return dto.toDomain(localDataSource.getValidOfflinePath(dto.id))
    }

    override suspend fun notifyPublishedMaterial(materialId: Long): AdminMaterial {
        val dto = tryToExecute<AdminMaterialDto> {
            post("/api/v1/materials/admin/$materialId/notify")
        }
        return mapAdminMaterialWithCache(dto)
    }

    override suspend fun reorderAttachments(
        materialId: Long,
        attachmentIds: List<Long>
    ): List<MaterialAttachment> {
        val dtos = tryToExecute<List<MaterialAttachmentDto>> {
            put("/api/v1/materials/admin/$materialId/attachments/reorder") {
                setBody(ReorderAttachmentsRequestDto(attachmentIds = attachmentIds))
            }
        }
        val cachedPaths = localDataSource.getCachedAttachmentPathsMap(dtos.map { it.id })
        return dtos.map { it.toDomain(cachedPaths[it.id]) }
    }

    override suspend fun deleteAttachment(materialId: Long, attachmentId: Long) {
        tryToExecute<Unit> {
            delete("/api/v1/materials/admin/$materialId/attachments/$attachmentId")
        }
        localDataSource.removeOfflineAttachments(listOf(attachmentId))
    }

    override suspend fun publishMaterial(
        materialId: Long,
        notifyStudents: Boolean
    ): AdminMaterial {
        val dto = tryToExecute<AdminMaterialDto> {
            post("/api/v1/materials/admin/$materialId/publish") {
                setBody(PublishMaterialRequestDto(notifyStudents = notifyStudents))
            }
        }
        return mapAdminMaterialWithCache(dto)
    }

    override suspend fun scheduleMaterial(
        materialId: Long,
        scheduledPublishAt: LocalDateTime,
        notifyOnPublish: Boolean
    ): AdminMaterial {
        val dto = tryToExecute<AdminMaterialDto> {
            post("/api/v1/materials/admin/$materialId/schedule") {
                setBody(
                    ScheduleMaterialRequestDto(
                        scheduledPublishAt = scheduledPublishAt.toUtcInstant().toString(),
                        notifyOnPublish = notifyOnPublish
                    )
                )
            }
        }
        return mapAdminMaterialWithCache(dto)
    }

    override suspend fun unpublishMaterial(materialId: Long): AdminMaterial {
        val dto = tryToExecute<AdminMaterialDto> {
            post("/api/v1/materials/admin/$materialId/unpublish")
        }
        return mapAdminMaterialWithCache(dto)
    }

    override suspend fun archiveMaterial(materialId: Long): AdminMaterial {
        val dto = tryToExecute<AdminMaterialDto> {
            post("/api/v1/materials/admin/$materialId/archive")
        }
        return mapAdminMaterialWithCache(dto)
    }

    override suspend fun unarchiveMaterial(materialId: Long): AdminMaterial {
        val dto = tryToExecute<AdminMaterialDto> {
            post("/api/v1/materials/admin/$materialId/unarchive")
        }
        return mapAdminMaterialWithCache(dto)
    }

    override suspend fun toggleAdminPin(materialId: Long): AdminMaterial {
        val dto = tryToExecute<AdminMaterialDto> {
            patch("/api/v1/materials/admin/$materialId/pin")
        }
        return mapAdminMaterialWithCache(dto)
    }

    override suspend fun getMaterialInsights(materialId: Long): MaterialInsightsOverview {
        return tryToExecute<MaterialInsightsOverviewDto> {
            get("/api/v1/materials/admin/$materialId/insights")
        }.toDomain()
    }

    override suspend fun getMaterialStudentInsights(
        materialId: Long,
        yearId: Long?,
        status: MaterialStudentFilterStatus,
        search: String?,
        pageQuery: PageQuery
    ): PagedData<MaterialStudentInsight> {
        val normalizedSearch = search?.trim()?.ifEmpty { null }
        return tryToExecute<BasePagedData<MaterialStudentInsightDto>> {
            get("/api/v1/materials/admin/$materialId/students") {
                yearId?.let { parameter("yearId", it) }
                parameter("status", status.name)
                normalizedSearch?.let { parameter("search", it) }
                parameter("page", pageQuery.page)
                parameter("size", pageQuery.size)
            }
        }.toPagedData { it.toDomain() }
    }

    override suspend fun getMaterialActivityLog(
        materialId: Long,
        pageQuery: PageQuery
    ): PagedData<MaterialActivityLog> {
        return tryToExecute<BasePagedData<MaterialActivityLogDto>> {
            get("/api/v1/materials/admin/$materialId/activity-log") {
                parameter("page", pageQuery.page)
                parameter("size", pageQuery.size)
            }
        }.toPagedData { it.toDomain() }
    }

    override suspend fun getLevelActivityLog(
        levelId: Long,
        pageQuery: PageQuery
    ): PagedData<MaterialActivityLog> {
        return tryToExecute<BasePagedData<MaterialActivityLogDto>> {
            get("/api/v1/materials/admin/levels/$levelId/activity-log") {
                parameter("page", pageQuery.page)
                parameter("size", pageQuery.size)
            }
        }.toPagedData { it.toDomain() }
    }

    override suspend fun getStorageUsage(pageQuery: PageQuery): StorageUsage {
        return tryToExecute<StorageUsageDto> {
            get("/api/v1/materials/admin/storage") {
                parameter("page", pageQuery.page)
                parameter("size", pageQuery.size)
            }
        }.toDomain()
    }

    private suspend fun mapAdminMaterialWithCache(dto: AdminMaterialDto): AdminMaterial {
        val cachedPaths = localDataSource.getCachedAttachmentPathsMap(dto.attachments.map { it.id })
        return dto.toDomain(cachedPaths)
    }

    private suspend fun getOfflineFilteredMaterials(
        levelId: Long?,
        topicId: Long?,
        lessonId: Long?,
        attachmentType: MaterialAttachmentType?,
        bookmarkedOnly: Boolean,
        studied: Boolean?,
        search: String?,
        pageQuery: PageQuery
    ): PagedData<StudentMaterialSummary> {
        val normalizedSearch = search?.trim()?.ifEmpty { null }?.lowercase()
        val filtered = localDataSource.getCachedMaterials(levelId, onlyWithOfflineAttachments = true).filter { material ->
            (topicId == null || material.topicId == topicId) &&
                (lessonId == null || material.lessonId == lessonId) &&
                (attachmentType == null || material.attachments.any { it.attachmentType == attachmentType }) &&
                (!bookmarkedOnly || material.bookmarked) &&
                (studied == null || material.studied == studied) &&
                (normalizedSearch == null ||
                    material.title.lowercase().contains(normalizedSearch) ||
                    material.description?.lowercase()?.contains(normalizedSearch) == true)
        }
        val fromIndex = (pageQuery.page * pageQuery.size).coerceAtMost(filtered.size)
        val toIndex = ((pageQuery.page + 1) * pageQuery.size).coerceAtMost(filtered.size)
        val slice = filtered.subList(fromIndex, toIndex)
        return PagedData(
            data = slice,
            totalItems = filtered.size.toLong(),
            isLastPage = toIndex >= filtered.size
        )
    }

    companion object {
        private const val READ_CONNECT_TIMEOUT_MS = 5_000L
        private const val READ_REQUEST_TIMEOUT_MS = 10_000L
        private const val MEDIA_TRANSFER_TIMEOUT_MS = 120_000L
        private const val IMAGE_MAX_DIMENSION = 1600
        private const val IMAGE_COMPRESSION_QUALITY = 75
        private const val MIME_IMAGE_JPEG = "image/jpeg"
        private const val DEFAULT_IMAGE_NAME = "material_image"
    }
}
