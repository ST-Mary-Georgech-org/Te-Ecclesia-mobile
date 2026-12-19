package com.teEcclesia.designsystem.utils

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.openFileSaver
import io.github.vinceglb.filekit.write

object ExcelFileSaver {
    private const val XLSX_EXTENSION = "xlsx"
    private const val INVALID_FILE_NAME_CHARS = "/\\:*?\"<>|"

    fun buildSafeFileName(title: String, fallback: String, suffix: String): String {
        val sanitizedTitle = buildString {
            title.trim().forEach { ch ->
                if (ch in INVALID_FILE_NAME_CHARS) {
                    append('-')
                } else {
                    append(ch)
                }
            }
        }.trim('-', ' ')
        val baseName = sanitizedTitle.ifBlank { fallback }
        return "$baseName-$suffix.$XLSX_EXTENSION"
    }

    suspend fun saveExcelFile(suggestedName: String, bytes: ByteArray): Boolean {
        val cleanName = suggestedName.removeSuffix(".$XLSX_EXTENSION")
        val targetFile = FileKit.openFileSaver(
            suggestedName = cleanName,
            extension = XLSX_EXTENSION
        ) ?: return false
        targetFile.write(bytes)
        return true
    }
}
