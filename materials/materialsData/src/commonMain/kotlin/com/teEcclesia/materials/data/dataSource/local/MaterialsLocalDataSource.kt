package com.teEcclesia.materials.data.dataSource.local

import com.teEcclesia.designsystem.utils.OfflineMediaStorage
import com.teEcclesia.materials.data.dataSource.local.db.CachedAttachmentEntity
import com.teEcclesia.materials.data.dataSource.local.db.CachedMaterialEntity
import com.teEcclesia.materials.data.dataSource.local.db.LocalPinnedMaterialEntity
import com.teEcclesia.materials.data.dataSource.local.db.MaterialsDao
import kotlin.time.Clock
import com.teEcclesia.materials.domain.model.MaterialAttachment
import com.teEcclesia.materials.domain.model.StudentMaterialDetails
import com.teEcclesia.materials.domain.model.StudentMaterialSummary
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault

class MaterialsLocalDataSource(
    private val dao: MaterialsDao,
    private val offlineMediaStorage: OfflineMediaStorage
) {

    suspend fun getCachedAttachmentPathsMap(attachmentIds: List<Long>): Map<Long, String> {
        if (attachmentIds.isEmpty()) return emptyMap()
        val cached = dao.getAttachmentsByIds(attachmentIds)
        val result = mutableMapOf<Long, String>()
        for (entity in cached) {
            val path = entity.localOfflinePath ?: continue
            if (offlineMediaStorage.exists(path)) {
                result[entity.id] = path
            } else {
                dao.updateLocalOfflinePath(entity.id, null)
            }
        }
        return result
    }

    suspend fun cacheMaterialSummaries(materials: List<StudentMaterialSummary>) {
        if (materials.isEmpty()) return
        val existingPaths = getCachedAttachmentPathsMap(
            materials.flatMap { material -> material.attachments.map { it.id } }
        )
        val materialEntities = materials.map { material ->
            CachedMaterialEntity(
                id = material.id,
                title = material.title,
                description = material.description,
                levelId = material.levelId,
                levelName = material.levelName,
                topicId = material.topicId,
                topicName = material.topicName,
                lessonId = material.lessonId,
                lessonName = material.lessonName,
                linkedExamId = material.linkedExamId,
                linkedExamTitle = material.linkedExamTitle,
                pinnedByAdmin = material.pinnedByAdmin,
                publishedAt = material.publishedAt?.toString(),
                studied = material.studied,
                bookmarked = material.bookmarked,
                openCount = material.openCount
            )
        }
        val attachmentEntities = materials.flatMap { material ->
            material.attachments.map { attachment ->
                attachment.toEntity(existingPaths[attachment.id] ?: attachment.localOfflinePath)
            }
        }
        dao.upsertMaterials(materialEntities)
        if (attachmentEntities.isNotEmpty()) {
            dao.upsertAttachments(attachmentEntities)
        }
    }

    suspend fun cacheMaterialDetails(details: StudentMaterialDetails) {
        val existingPaths = getCachedAttachmentPathsMap(details.attachments.map { it.id })
        val materialEntity = CachedMaterialEntity(
            id = details.id,
            title = details.title,
            description = details.description,
            levelId = details.levelId,
            levelName = details.levelName,
            topicId = details.topicId,
            topicName = details.topicName,
            lessonId = details.lessonId,
            lessonName = details.lessonName,
            linkedExamId = details.linkedExamId,
            linkedExamTitle = details.linkedExamTitle,
            pinnedByAdmin = details.pinnedByAdmin,
            publishedAt = details.publishedAt?.toString(),
            studied = details.studied,
            bookmarked = details.bookmarked,
            openCount = details.openCount
        )
        val attachmentEntities = details.attachments.map { attachment ->
            attachment.toEntity(existingPaths[attachment.id] ?: attachment.localOfflinePath)
        }
        dao.upsertMaterials(listOf(materialEntity))
        if (attachmentEntities.isNotEmpty()) {
            dao.upsertAttachments(attachmentEntities)
        }
    }

    suspend fun getValidOfflinePath(attachmentId: Long): String? {
        val existing = dao.getAttachmentById(attachmentId) ?: return null
        val path = existing.localOfflinePath ?: return null
        return if (offlineMediaStorage.exists(path)) {
            path
        } else {
            dao.updateLocalOfflinePath(attachmentId, null)
            null
        }
    }

    suspend fun saveOfflineAttachmentFile(
        attachment: MaterialAttachment,
        bytes: ByteArray
    ): String {
        val fileName = attachment.originalFileName?.takeIf { it.isNotBlank() }
            ?: "${attachment.title.replace(" ", "_")}_${attachment.id}"
        val savedPath = offlineMediaStorage.saveFile(
            attachmentId = attachment.id,
            fileName = fileName,
            bytes = bytes
        )
        dao.upsertAttachments(listOf(attachment.toEntity(savedPath)))
        return savedPath
    }

    suspend fun readOfflineAttachmentFile(localPath: String): ByteArray? {
        return offlineMediaStorage.readFile(localPath)
    }

    suspend fun getAllOfflineCachedAttachmentIds(): List<Long> {
        return dao.getOfflineAttachments().map { it.id }
    }

    suspend fun getAllCachedMaterialIds(): List<Long> {
        return dao.getAllCachedMaterialIds()
    }

    suspend fun removeOfflineAttachments(attachmentIds: List<Long>) {
        if (attachmentIds.isEmpty()) return
        val entities = dao.getAttachmentsByIds(attachmentIds)
        for (entity in entities) {
            entity.localOfflinePath?.let { path ->
                offlineMediaStorage.deleteFile(path)
            }
        }
        dao.deleteAttachmentsByIds(attachmentIds)
    }

    suspend fun removeCachedMaterial(materialId: Long) {
        val attachments = dao.getAttachmentsForMaterial(materialId)
        for (entity in attachments) {
            entity.localOfflinePath?.let { path ->
                offlineMediaStorage.deleteFile(path)
            }
        }
        dao.deleteAttachmentsByMaterialId(materialId)
        dao.deleteMaterialById(materialId)
        dao.deletePinnedMaterial(materialId)
    }

    suspend fun removeCachedMaterials(materialIds: List<Long>) {
        for (materialId in materialIds) {
            removeCachedMaterial(materialId)
        }
    }

    suspend fun reconcileCachedMaterialsForFullPage(
        levelId: Long?,
        freshMaterialIds: Set<Long>
    ) {
        val existing = if (levelId != null) {
            dao.getMaterialsByLevel(levelId)
        } else {
            dao.getAllMaterials()
        }
        for (entity in existing) {
            if (entity.id !in freshMaterialIds) {
                removeCachedMaterial(entity.id)
            }
        }
    }

    suspend fun getPinnedMaterialIds(): Set<Long> {
        return dao.getAllPinnedMaterialIds().toSet()
    }

    suspend fun toggleLocalPin(materialId: Long): Boolean {
        val currentlyPinned = dao.isMaterialPinned(materialId)
        return if (currentlyPinned) {
            dao.deletePinnedMaterial(materialId)
            false
        } else {
            dao.insertPinnedMaterial(
                LocalPinnedMaterialEntity(
                    materialId = materialId,
                    pinnedAtEpochMillis = Clock.System.now().toEpochMilliseconds()
                )
            )
            true
        }
    }

    suspend fun getCachedMaterials(
        levelId: Long?,
        onlyWithOfflineAttachments: Boolean
    ): List<StudentMaterialSummary> {
        val pinnedIds = dao.getAllPinnedMaterialIds().toSet()
        val materials = if (levelId != null) {
            dao.getMaterialsByLevel(levelId)
        } else {
            dao.getAllMaterials()
        }
        return materials.mapNotNull { entity ->
            val attachments = mapCachedAttachments(entity.id)
            if (onlyWithOfflineAttachments && attachments.none { it.localOfflinePath != null }) {
                return@mapNotNull null
            }
            StudentMaterialSummary(
                id = entity.id,
                title = entity.title,
                description = entity.description,
                levelId = entity.levelId,
                levelName = entity.levelName,
                topicId = entity.topicId,
                topicName = entity.topicName,
                lessonId = entity.lessonId,
                lessonName = entity.lessonName,
                linkedExamId = entity.linkedExamId,
                linkedExamTitle = entity.linkedExamTitle,
                pinnedByAdmin = false,
                publishedAt = entity.publishedAt?.toLocalDateTimeOrDefault(),
                studied = entity.studied,
                bookmarked = entity.id in pinnedIds,
                openCount = entity.openCount,
                attachments = attachments
            )
        }.sortedWith(compareByDescending<StudentMaterialSummary> { it.bookmarked }.thenByDescending { it.id })
    }

    suspend fun getCachedMaterialDetails(materialId: Long): StudentMaterialDetails? {
        val entity = dao.getMaterialById(materialId) ?: return null
        val isPinned = dao.isMaterialPinned(materialId)
        val attachments = mapCachedAttachments(materialId)
        return StudentMaterialDetails(
            id = entity.id,
            title = entity.title,
            description = entity.description,
            levelId = entity.levelId,
            levelName = entity.levelName,
            topicId = entity.topicId,
            topicName = entity.topicName,
            lessonId = entity.lessonId,
            lessonName = entity.lessonName,
            linkedExamId = entity.linkedExamId,
            linkedExamTitle = entity.linkedExamTitle,
            linkedExam = null,
            targetYears = emptyList(),
            pinnedByAdmin = false,
            publishedAt = entity.publishedAt?.toLocalDateTimeOrDefault(),
            studied = entity.studied,
            studiedAt = null,
            bookmarked = isPinned,
            bookmarkedAt = null,
            openCount = entity.openCount,
            attachments = attachments
        )
    }

    private suspend fun mapCachedAttachments(materialId: Long): List<MaterialAttachment> {
        return dao.getAttachmentsForMaterial(materialId).map { att ->
            val validPath = att.localOfflinePath?.let { path ->
                if (offlineMediaStorage.exists(path)) {
                    path
                } else {
                    dao.updateLocalOfflinePath(att.id, null)
                    null
                }
            }
            MaterialAttachment(
                id = att.id,
                materialId = att.materialId,
                attachmentType = att.attachmentType,
                title = att.title,
                displayOrder = att.displayOrder,
                fileUrl = att.fileUrl,
                externalUrl = att.externalUrl,
                linkProvider = att.linkProvider,
                originalFileName = att.originalFileName,
                mimeType = att.mimeType,
                fileSizeBytes = att.fileSizeBytes,
                durationSeconds = att.durationSeconds,
                createdAt = att.createdAt.toLocalDateTimeOrDefault(),
                localOfflinePath = validPath
            )
        }
    }

    private fun MaterialAttachment.toEntity(localPath: String?): CachedAttachmentEntity {
        return CachedAttachmentEntity(
            id = id,
            materialId = materialId,
            attachmentType = attachmentType,
            title = title,
            displayOrder = displayOrder,
            fileUrl = fileUrl,
            externalUrl = externalUrl,
            linkProvider = linkProvider,
            originalFileName = originalFileName,
            mimeType = mimeType,
            fileSizeBytes = fileSizeBytes,
            durationSeconds = durationSeconds,
            createdAt = createdAt.toString(),
            localOfflinePath = localPath
        )
    }
}
