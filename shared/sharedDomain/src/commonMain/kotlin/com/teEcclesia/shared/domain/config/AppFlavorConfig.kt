package com.teEcclesia.shared.domain.config

data class AppFlavorConfig(
    val isDebug: Boolean,
    val isKidsVersion: Boolean,
    val isCameraSupported: Boolean,
    val isIdentityDocumentUploadEnabled: Boolean
)
