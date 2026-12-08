package com.teEcclesia.identity.presentation.screen.deaconsLevelsSettings

import com.teEcclesia.lookups.domain.model.LookupResponse

interface DeaconsSchoolLevelsSettingsInteractionListener {
    fun onLoadMore()
    fun onSearchQueryChanged(query: String)
    fun onClickAddLevel()
    fun onLevelNameChanged(name: String)
    fun onClickLevel(level: LookupResponse)
    fun onClickEditLevel(level: LookupResponse)
    fun onClickDeleteLevel(level: LookupResponse)
    fun onClickSaveLevel()
    fun onConfirmLevelDelete()
    fun onDismissSheet()
    fun onDismissConfirmDialog()
    fun onClickBack()
    fun onRetryLoad()
    fun onRefresh()
}
