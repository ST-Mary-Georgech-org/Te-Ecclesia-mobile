package com.teEcclesia.materials.domain.repository

import com.teEcclesia.exams.domain.model.QuestionTopic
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
import com.teEcclesia.shared.domain.utils.PageQuery
import com.teEcclesia.shared.domain.utils.PagedData
import kotlinx.datetime.LocalDateTime

interface MaterialRepository {

    suspend fun getStudentMaterials(
        levelId: Long?,
        topicId: Long?,
        lessonId: Long?,
        attachmentType: MaterialAttachmentType?,
        bookmarkedOnly: Boolean,
        studied: Boolean?,
        offlineOnly: Boolean,
        search: String?,
        pageQuery: PageQuery
    ): PagedData<StudentMaterialSummary>

    suspend fun getStudentMaterialDetails(materialId: Long): StudentMaterialDetails

    suspend fun recordInteraction(
        materialId: Long,
        interactionType: MaterialInteractionType,
        attachmentId: Long?
    )

    suspend fun toggleStudied(materialId: Long): MaterialToggleResult

    suspend fun toggleBookmark(materialId: Long): MaterialToggleResult

    suspend fun getMyProgress(levelId: Long?): StudentMaterialProgress

    suspend fun getStudentTopics(levelId: Long?): List<QuestionTopic>

    suspend fun syncOfflineCache(): List<Long>

    suspend fun openOrDownloadAttachmentOffline(attachment: MaterialAttachment): String

    suspend fun downloadAttachmentBytes(attachment: MaterialAttachment): ByteArray

    suspend fun getCachedMaterialsOffline(levelId: Long?): List<StudentMaterialSummary>

    suspend fun getCachedMaterialDetailsOffline(materialId: Long): StudentMaterialDetails?

    suspend fun createMaterial(param: CreateMaterialParam): AdminMaterial

    suspend fun updateMaterial(materialId: Long, param: UpdateMaterialParam): AdminMaterial

    suspend fun getAdminMaterials(
        levelId: Long?,
        status: MaterialStatus?,
        topicId: Long?,
        search: String?,
        pageQuery: PageQuery
    ): PagedData<AdminMaterial>

    suspend fun getAdminMaterialDetails(materialId: Long): AdminMaterial

    suspend fun deleteMaterial(materialId: Long)

    suspend fun uploadAttachment(
        materialId: Long,
        attachmentType: MaterialAttachmentType,
        title: String,
        fileBytes: ByteArray,
        fileName: String,
        mimeType: String,
        durationSeconds: Int?
    ): MaterialAttachment

    suspend fun addLinkAttachment(
        materialId: Long,
        title: String,
        url: String
    ): MaterialAttachment

    suspend fun updateAttachmentTitle(
        materialId: Long,
        attachmentId: Long,
        title: String
    ): MaterialAttachment

    suspend fun notifyPublishedMaterial(materialId: Long): AdminMaterial

    suspend fun reorderAttachments(
        materialId: Long,
        attachmentIds: List<Long>
    ): List<MaterialAttachment>

    suspend fun deleteAttachment(materialId: Long, attachmentId: Long)

    suspend fun publishMaterial(materialId: Long, notifyStudents: Boolean): AdminMaterial

    suspend fun scheduleMaterial(
        materialId: Long,
        scheduledPublishAt: LocalDateTime,
        notifyOnPublish: Boolean
    ): AdminMaterial

    suspend fun unpublishMaterial(materialId: Long): AdminMaterial

    suspend fun archiveMaterial(materialId: Long): AdminMaterial

    suspend fun unarchiveMaterial(materialId: Long): AdminMaterial

    suspend fun toggleAdminPin(materialId: Long): AdminMaterial

    suspend fun getMaterialInsights(materialId: Long): MaterialInsightsOverview

    suspend fun getMaterialStudentInsights(
        materialId: Long,
        yearId: Long?,
        status: MaterialStudentFilterStatus,
        search: String?,
        pageQuery: PageQuery
    ): PagedData<MaterialStudentInsight>

    suspend fun getMaterialActivityLog(
        materialId: Long,
        pageQuery: PageQuery
    ): PagedData<MaterialActivityLog>

    suspend fun getLevelActivityLog(
        levelId: Long,
        pageQuery: PageQuery
    ): PagedData<MaterialActivityLog>

    suspend fun getStorageUsage(pageQuery: PageQuery): StorageUsage
}
