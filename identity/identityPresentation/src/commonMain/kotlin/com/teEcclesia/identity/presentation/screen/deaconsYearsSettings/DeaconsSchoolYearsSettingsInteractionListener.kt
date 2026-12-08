package com.teEcclesia.identity.presentation.screen.deaconsYearsSettings

import com.teEcclesia.lookups.domain.model.LookupResponse

interface DeaconsSchoolYearsSettingsInteractionListener {
    fun onLoadMore()
    fun onSearchQueryChanged(query: String)
    fun onClickAddYear()
    fun onYearNameChanged(name: String)
    fun onClickYear(year: LookupResponse)
    fun onClickEditYear(year: LookupResponse)
    fun onClickDeleteYear(year: LookupResponse)
    fun onClickSaveYear()
    fun onConfirmYearDelete()
    fun onDismissSheet()
    fun onDismissConfirmDialog()
    fun onClickBack()
    fun onRetryLoad()
    fun onRefresh()
}
