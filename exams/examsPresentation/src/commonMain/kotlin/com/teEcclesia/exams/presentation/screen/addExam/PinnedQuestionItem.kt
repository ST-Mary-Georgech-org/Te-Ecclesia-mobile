package com.teEcclesia.exams.presentation.screen.addExam

import com.teEcclesia.exams.domain.model.AdminBankQuestionSummary

data class PinnedQuestionItem(
    override val localId: Int,
    val question: AdminBankQuestionSummary
) : ExamStructureItem
