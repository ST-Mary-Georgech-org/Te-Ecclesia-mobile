package com.teEcclesia.exams.presentation.screen.addEditBankQuestion

sealed interface BankQuestionCopticTarget {
    data object QuestionText : BankQuestionCopticTarget
    data object Hint : BankQuestionCopticTarget
    data class AcceptedAnswer(val localId: Int) : BankQuestionCopticTarget
    data class OptionText(val localId: Int) : BankQuestionCopticTarget
    data class OptionMatchText(val localId: Int) : BankQuestionCopticTarget
}
