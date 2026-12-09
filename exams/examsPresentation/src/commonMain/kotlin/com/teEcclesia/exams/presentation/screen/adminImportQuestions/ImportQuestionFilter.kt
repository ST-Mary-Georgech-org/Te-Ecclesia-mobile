package com.teEcclesia.exams.presentation.screen.adminImportQuestions

import org.jetbrains.compose.resources.StringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.filter_all
import teecclesia.designsystem.generated.resources.filter_has_errors
import teecclesia.designsystem.generated.resources.filter_valid_only

enum class ImportQuestionFilter {
    ALL,
    VALID,
    INVALID
}

fun ImportQuestionFilter.toLabelResource(): StringResource {
    return when (this) {
        ImportQuestionFilter.ALL -> Res.string.filter_all
        ImportQuestionFilter.VALID -> Res.string.filter_valid_only
        ImportQuestionFilter.INVALID -> Res.string.filter_has_errors
    }
}
