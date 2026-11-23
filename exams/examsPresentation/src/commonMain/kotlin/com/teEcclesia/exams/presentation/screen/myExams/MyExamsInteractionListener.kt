package com.teEcclesia.exams.presentation.screen.myExams

import com.teEcclesia.exams.domain.model.StudentExamSummary

interface MyExamsInteractionListener {
    fun onClickTakeExam(exam: StudentExamSummary)
    fun onReload()
    fun onLoadMoreExams()
}

