package com.teEcclesia.exams.presentation.screen.adminExamSubmissions

import com.teEcclesia.exams.domain.model.AdminSubmissionFilterStatus
import com.teEcclesia.exams.domain.model.AdminSubmissionSummary

interface AdminExamSubmissionsInteractionListener {
    fun onClickBack()
    fun onSelectFilter(filter: AdminSubmissionFilterStatus)
    fun onClickSubmission(submission: AdminSubmissionSummary)
    fun onReload()
    fun onLoadMore()
}
