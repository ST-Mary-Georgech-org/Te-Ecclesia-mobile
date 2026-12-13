package com.teEcclesia.materials.presentation.screen.adminMaterialInsights

import org.jetbrains.compose.resources.StringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.insights_tab_activity
import teecclesia.designsystem.generated.resources.insights_tab_overview
import teecclesia.designsystem.generated.resources.insights_tab_students

enum class InsightsTab {
    OVERVIEW,
    STUDENTS,
    ACTIVITY
}

fun InsightsTab.toLabelResource(): StringResource = when (this) {
    InsightsTab.OVERVIEW -> Res.string.insights_tab_overview
    InsightsTab.STUDENTS -> Res.string.insights_tab_students
    InsightsTab.ACTIVITY -> Res.string.insights_tab_activity
}
