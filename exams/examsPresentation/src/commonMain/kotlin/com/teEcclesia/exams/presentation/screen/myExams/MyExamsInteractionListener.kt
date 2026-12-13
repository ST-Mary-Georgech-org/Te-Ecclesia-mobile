package com.teEcclesia.exams.presentation.screen.myExams

import com.teEcclesia.exams.domain.model.LocalExamDraft
import com.teEcclesia.exams.domain.model.StudentExamSummary
import com.teEcclesia.exams.presentation.screen.adminExamLevels.ExamsRoleTab

interface MyExamsInteractionListener {
    fun onSelectStudyTab(tab: StudyTab)
    fun onClickTakeExam(exam: StudentExamSummary)
    fun onClickViewResult(exam: StudentExamSummary)
    fun onSelectRoleTab(tab: ExamsRoleTab)
    fun onRetryPendingSubmission(draft: LocalExamDraft)
    fun onReload()
    fun onLoadMoreExams()
}

