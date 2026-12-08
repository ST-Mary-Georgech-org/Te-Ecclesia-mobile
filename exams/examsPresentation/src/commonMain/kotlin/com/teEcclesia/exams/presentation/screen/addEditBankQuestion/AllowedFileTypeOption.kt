package com.teEcclesia.exams.presentation.screen.addEditBankQuestion

import org.jetbrains.compose.resources.StringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.file_type_any
import teecclesia.designsystem.generated.resources.file_type_images
import teecclesia.designsystem.generated.resources.file_type_pdf

enum class AllowedFileTypeOption(val backendValue: String) {
    ANY("IMAGE,PDF"),
    IMAGES("IMAGE"),
    PDF("PDF");

    fun toLabelResource(): StringResource {
        return when (this) {
            ANY -> Res.string.file_type_any
            IMAGES -> Res.string.file_type_images
            PDF -> Res.string.file_type_pdf
        }
    }

    companion object {
        fun fromBackendValue(value: String?): AllowedFileTypeOption {
            return when (value?.uppercase()) {
                "IMAGE" -> IMAGES
                "PDF" -> PDF
                else -> ANY
            }
        }
    }
}
