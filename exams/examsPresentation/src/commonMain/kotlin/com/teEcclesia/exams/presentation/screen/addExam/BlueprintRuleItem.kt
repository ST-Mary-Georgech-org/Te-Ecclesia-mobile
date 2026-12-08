package com.teEcclesia.exams.presentation.screen.addExam

import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.exams.domain.model.QuestionType

data class BlueprintRuleItem(
    override val localId: Int,
    val topic: QuestionTopic?,
    val selectedLessons: List<QuestionTopicLesson>,
    val questionType: QuestionType?,
    val difficulty: QuestionDifficulty?,
    val questionCount: Int
) : ExamStructureItem
