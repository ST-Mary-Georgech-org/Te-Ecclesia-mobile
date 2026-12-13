package com.teEcclesia.materials.data.dataSource.local.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface MaterialsDao {

    @Upsert
    suspend fun upsertMaterials(materials: List<CachedMaterialEntity>)

    @Upsert
    suspend fun upsertAttachments(attachments: List<CachedAttachmentEntity>)

    @Query("SELECT * FROM cached_materials ORDER BY pinnedByAdmin DESC, id DESC")
    suspend fun getAllMaterials(): List<CachedMaterialEntity>

    @Query("SELECT * FROM cached_materials WHERE levelId = :levelId ORDER BY pinnedByAdmin DESC, id DESC")
    suspend fun getMaterialsByLevel(levelId: Long): List<CachedMaterialEntity>

    @Query("SELECT * FROM cached_materials WHERE id = :materialId LIMIT 1")
    suspend fun getMaterialById(materialId: Long): CachedMaterialEntity?

    @Query("SELECT id FROM cached_materials")
    suspend fun getAllCachedMaterialIds(): List<Long>

    @Query("SELECT * FROM cached_attachments WHERE materialId = :materialId ORDER BY displayOrder ASC")
    suspend fun getAttachmentsForMaterial(materialId: Long): List<CachedAttachmentEntity>

    @Query("SELECT * FROM cached_attachments WHERE id IN (:attachmentIds)")
    suspend fun getAttachmentsByIds(attachmentIds: List<Long>): List<CachedAttachmentEntity>

    @Query("SELECT * FROM cached_attachments WHERE id = :attachmentId LIMIT 1")
    suspend fun getAttachmentById(attachmentId: Long): CachedAttachmentEntity?

    @Query("SELECT * FROM cached_attachments WHERE localOfflinePath IS NOT NULL")
    suspend fun getOfflineAttachments(): List<CachedAttachmentEntity>

    @Query("UPDATE cached_attachments SET localOfflinePath = :localPath WHERE id = :attachmentId")
    suspend fun updateLocalOfflinePath(attachmentId: Long, localPath: String?)

    @Query("DELETE FROM cached_attachments WHERE id IN (:attachmentIds)")
    suspend fun deleteAttachmentsByIds(attachmentIds: List<Long>)

    @Query("DELETE FROM cached_materials WHERE id = :materialId")
    suspend fun deleteMaterialById(materialId: Long)

    @Query("DELETE FROM cached_attachments WHERE materialId = :materialId")
    suspend fun deleteAttachmentsByMaterialId(materialId: Long)

    @Query("SELECT materialId FROM local_pinned_materials")
    suspend fun getAllPinnedMaterialIds(): List<Long>

    @Query("SELECT EXISTS(SELECT 1 FROM local_pinned_materials WHERE materialId = :materialId)")
    suspend fun isMaterialPinned(materialId: Long): Boolean

    @Upsert
    suspend fun insertPinnedMaterial(entity: LocalPinnedMaterialEntity)

    @Query("DELETE FROM local_pinned_materials WHERE materialId = :materialId")
    suspend fun deletePinnedMaterial(materialId: Long)
}
