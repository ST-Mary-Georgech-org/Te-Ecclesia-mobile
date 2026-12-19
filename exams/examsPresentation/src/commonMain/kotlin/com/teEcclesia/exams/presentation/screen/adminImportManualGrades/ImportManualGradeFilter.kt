package com.teEcclesia.exams.presentation.screen.adminImportManualGrades

import org.jetbrains.compose.resources.StringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.filter_all
import teecclesia.designsystem.generated.resources.filter_has_errors
import teecclesia.designsystem.generated.resources.filter_updates_existing
import teecclesia.designsystem.generated.resources.filter_valid_only

enum class ImportManualGradeFilter {
    ALL,
    VALID,
    INVALID,
    UPDATES_EXISTING
}

fun ImportManualGradeFilter.toLabelResource(): StringResource {
    return when (this) {
        ImportManualGradeFilter.ALL -> Res.string.filter_all
        ImportManualGradeFilter.VALID -> Res.string.filter_valid_only
        ImportManualGradeFilter.INVALID -> Res.string.filter_has_errors
        ImportManualGradeFilter.UPDATES_EXISTING -> Res.string.filter_updates_existing
    }
}
