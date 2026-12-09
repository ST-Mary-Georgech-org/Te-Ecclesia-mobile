package com.teEcclesia.exams.presentation.screen.adminExamLevels

import com.teEcclesia.exams.domain.model.DeaconsSchoolLevelWithExamCount

interface AdminExamLevelsInteractionListener {
    fun onClickLevel(level: DeaconsSchoolLevelWithExamCount)
    fun onSelectRoleTab(tab: ExamsRoleTab)
    fun onClickExamManagers()
    fun onReload()
    fun onLoadMoreLevels()
}

