package com.teEcclesia.materials.data.dataSource.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AddLinkAttachmentRequestDto(
    @SerialName("title")
    val title: String,
    @SerialName("url")
    val url: String
)
