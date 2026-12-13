package com.teEcclesia.exams.presentation.screen.myExams

import org.jetbrains.compose.resources.StringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.exams_tab_title
import teecclesia.designsystem.generated.resources.materials_tab_title

enum class StudyTab {
    MATERIALS,
    EXAMS
}

fun StudyTab.toLabelResource(): StringResource {
    return when (this) {
        StudyTab.MATERIALS -> Res.string.materials_tab_title
        StudyTab.EXAMS -> Res.string.exams_tab_title
    }
}
