package com.teEcclesia.exams.presentation.screen.adminImportDirectGrades

import org.jetbrains.compose.resources.StringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.filter_all
import teecclesia.designsystem.generated.resources.filter_has_errors
import teecclesia.designsystem.generated.resources.filter_updates_existing
import teecclesia.designsystem.generated.resources.filter_valid_only

enum class ImportDirectGradeFilter {
    ALL,
    VALID,
    INVALID,
    UPDATES_EXISTING
}

fun ImportDirectGradeFilter.toLabelResource(): StringResource {
    return when (this) {
        ImportDirectGradeFilter.ALL -> Res.string.filter_all
        ImportDirectGradeFilter.VALID -> Res.string.filter_valid_only
        ImportDirectGradeFilter.INVALID -> Res.string.filter_has_errors
        ImportDirectGradeFilter.UPDATES_EXISTING -> Res.string.filter_updates_existing
    }
}
