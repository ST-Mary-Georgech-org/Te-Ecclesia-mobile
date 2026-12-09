package com.teEcclesia.exams.presentation.shared.util

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.openFileSaver
import io.github.vinceglb.filekit.write

object ExcelFileSaver {
    private const val XLSX_EXTENSION = "xlsx"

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
