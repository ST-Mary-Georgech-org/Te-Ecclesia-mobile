package com.teEcclesia.materials.presentation.screen.myMaterials

import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.materials.domain.model.MaterialAttachmentType
import com.teEcclesia.materials.domain.model.StudentMaterialSummary

interface MyMaterialsInteractionListener {
    fun onSearchQueryChange(query: String)
    fun onSelectAllFilter()
    fun onToggleBookmarkedOnly()
    fun onToggleUnstudiedOnly()
    fun onToggleOfflineOnly()
    fun onClickLevelFilter()
    fun onSelectLevel(level: LookupResponse)
    fun onDismissLevelSheet()
    fun onClickTopicFilter()
    fun onSelectTopic(topic: QuestionTopic?)
    fun onDismissTopicSheet()
    fun onClickLessonFilter()
    fun onSelectLesson(lesson: QuestionTopicLesson?)
    fun onDismissLessonSheet()
    fun onClickTypeFilter()
    fun onSelectType(type: MaterialAttachmentType?)
    fun onDismissTypeSheet()
    fun onClickMaterial(material: StudentMaterialSummary)
    fun onToggleStudied(material: StudentMaterialSummary)
    fun onToggleBookmark(material: StudentMaterialSummary)
    fun onReload()
    fun onLoadMore()
}
