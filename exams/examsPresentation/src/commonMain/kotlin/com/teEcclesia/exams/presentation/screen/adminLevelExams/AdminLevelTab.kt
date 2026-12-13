package com.teEcclesia.exams.presentation.screen.adminLevelExams

import org.jetbrains.compose.resources.StringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.materials_tab_title
import teecclesia.designsystem.generated.resources.tab_exams
import teecclesia.designsystem.generated.resources.tab_question_bank

enum class AdminLevelTab {
    MATERIALS,
    EXAMS,
    QUESTION_BANK
}

fun AdminLevelTab.toLabelResource(): StringResource {
    return when (this) {
        AdminLevelTab.MATERIALS -> Res.string.materials_tab_title
        AdminLevelTab.EXAMS -> Res.string.tab_exams
        AdminLevelTab.QUESTION_BANK -> Res.string.tab_question_bank
    }
}
