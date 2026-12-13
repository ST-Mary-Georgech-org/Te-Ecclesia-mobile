package com.teEcclesia.materials.presentation.screen.adminLevelMaterials

import com.teEcclesia.materials.domain.model.AdminMaterial
import com.teEcclesia.materials.domain.model.MaterialStatus

interface AdminLevelMaterialsInteractionListener {
    fun onSelectStatus(status: MaterialStatus?)
    fun onSearchQueryChange(query: String)
    fun onClickMaterial(material: AdminMaterial)
    fun onClickInsights(material: AdminMaterial)
    fun onClickActivityLog()
    fun onClickCreateMaterial()
    fun onReload()
    fun onLoadMore()
}
