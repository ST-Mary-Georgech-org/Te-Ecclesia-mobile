package com.teEcclesia.exams.domain.validation

object ExcelFileValidator {
    const val MAX_FILE_SIZE_BYTES = 5L * 1024L * 1024L
    private const val XLSX_EXTENSION = ".xlsx"

    fun validate(fileName: String, fileSizeBytes: Long): ExcelFileValidationError? {
        if (fileName.isBlank()) return ExcelFileValidationError.EMPTY_FILE_NAME
        if (!fileName.trim().lowercase().endsWith(XLSX_EXTENSION)) {
            return ExcelFileValidationError.INVALID_EXTENSION
        }
        if (fileSizeBytes <= 0L) return ExcelFileValidationError.EMPTY_FILE
        if (fileSizeBytes > MAX_FILE_SIZE_BYTES) return ExcelFileValidationError.FILE_TOO_LARGE
        return null
    }
}
