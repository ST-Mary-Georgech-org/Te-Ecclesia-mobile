package com.teEcclesia.exams.presentation.screen.adminImportQuestions

import com.teEcclesia.exams.domain.model.ParsedImportQuestionItem
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionType

interface AdminImportQuestionsInteractionListener {
    fun onClickBack()
    fun onClickDownloadTemplate()
    fun onClickSelectExcelFile()
    fun onSelectFilter(filter: ImportQuestionFilter)
    fun onToggleNewTopicsExpanded()
    fun onClickEditItem(item: ParsedImportQuestionItem)
    fun onClickRemoveItem(item: ParsedImportQuestionItem)
    fun onClickExcludeInvalidRows()
    fun onClickConfirmImport()
    fun onDismissEditSheet()
    fun onSaveEditSheet()
    fun onEditDraftTopicNameChange(value: String)
    fun onEditDraftLessonNumberChange(value: String)
    fun onEditDraftLessonTitleChange(value: String)
    fun onEditDraftQuestionTypeChange(type: QuestionType)
    fun onEditDraftDifficultyChange(difficulty: QuestionDifficulty)
    fun onEditDraftQuestionTextChange(value: String)
    fun onEditDraftBasePointsChange(value: String)
    fun onEditDraftHintChange(value: String)
    fun onEditDraftCorrectBooleanChange(value: Boolean)
    fun onEditDraftAutoGradedChange(value: Boolean)
    fun onEditDraftAllowedFileTypesChange(value: String)
    fun onEditDraftMaxAudioDurationChange(value: String)
    fun onEditDraftOptionTextChange(index: Int, text: String)
    fun onEditDraftOptionMatchTextChange(index: Int, matchText: String)
    fun onEditDraftOptionCorrectToggle(index: Int)
    fun onEditDraftAddOption()
    fun onEditDraftRemoveOption(index: Int)
    fun onEditDraftAcceptedAnswerChange(index: Int, text: String)
    fun onEditDraftAddAcceptedAnswer()
    fun onEditDraftRemoveAcceptedAnswer(index: Int)
}
