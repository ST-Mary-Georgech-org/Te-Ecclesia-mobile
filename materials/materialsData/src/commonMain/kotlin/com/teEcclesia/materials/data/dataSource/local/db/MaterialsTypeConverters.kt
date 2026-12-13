package com.teEcclesia.materials.data.dataSource.local.db

import androidx.room.TypeConverter
import com.teEcclesia.materials.domain.model.MaterialAttachmentType
import com.teEcclesia.materials.domain.model.MaterialLinkProvider

class MaterialsTypeConverters {

    @TypeConverter
    fun fromAttachmentType(type: MaterialAttachmentType): String = type.name

    @TypeConverter
    fun toAttachmentType(value: String): MaterialAttachmentType =
        MaterialAttachmentType.valueOf(value)

    @TypeConverter
    fun fromLinkProvider(provider: MaterialLinkProvider?): String? = provider?.name

    @TypeConverter
    fun toLinkProvider(value: String?): MaterialLinkProvider? =
        value?.let { MaterialLinkProvider.valueOf(it) }
}
