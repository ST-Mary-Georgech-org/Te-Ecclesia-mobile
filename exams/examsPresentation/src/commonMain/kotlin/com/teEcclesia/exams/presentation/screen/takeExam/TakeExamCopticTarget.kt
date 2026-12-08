package com.teEcclesia.exams.presentation.screen.takeExam

sealed interface TakeExamCopticTarget {
    data class TextAnswer(val questionId: Long) : TakeExamCopticTarget
    data class BlankAnswer(val questionId: Long, val blankIndex: Int) : TakeExamCopticTarget
}
