package com.teEcclesia.materials.presentation.di

import com.teEcclesia.materials.api.MaterialsFeatureApi
import com.teEcclesia.materials.presentation.api.MaterialsFeatureApiImpl
import com.teEcclesia.materials.presentation.screen.adminLevelActivityLog.AdminLevelActivityLogViewModel
import com.teEcclesia.materials.presentation.screen.adminLevelMaterials.AdminLevelMaterialsViewModel
import com.teEcclesia.materials.presentation.screen.adminMaterialEditor.AdminMaterialEditorViewModel
import com.teEcclesia.materials.presentation.screen.adminMaterialInsights.AdminMaterialInsightsViewModel
import com.teEcclesia.materials.presentation.screen.adminStorageUsage.AdminStorageUsageViewModel
import com.teEcclesia.materials.presentation.screen.materialDetails.MaterialDetailsViewModel
import com.teEcclesia.materials.presentation.screen.myMaterials.MyMaterialsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val materialsPresentationModule = module {
    single<MaterialsFeatureApi> { MaterialsFeatureApiImpl() }
    viewModel {
        MyMaterialsViewModel(
            materialRepository = get(),
            lookupRepository = get(),
            authorizationService = get()
        )
    }
    viewModel { params ->
        MaterialDetailsViewModel(
            materialId = params.get(0),
            initialTitle = params.get(1),
            materialRepository = get(),
            offlineMediaStorage = get()
        )
    }
    viewModel { params ->
        AdminLevelMaterialsViewModel(
            levelId = params.get(0),
            levelName = params.get(1),
            materialRepository = get()
        )
    }
    viewModel { params ->
        AdminMaterialEditorViewModel(
            levelId = params.get(0),
            levelName = params.get(1),
            initialMaterialId = params.values.getOrNull(2) as? Long,
            materialRepository = get(),
            examRepository = get(),
            lookupRepository = get(),
            offlineMediaStorage = get(),
            appFlavorConfig = get()
        )
    }
    viewModel { params ->
        AdminMaterialInsightsViewModel(
            materialId = params.get(0),
            materialTitle = params.get(1),
            materialRepository = get(),
            lookupRepository = get()
        )
    }
    viewModel { params ->
        AdminLevelActivityLogViewModel(
            levelId = params.get(0),
            levelName = params.get(1),
            materialRepository = get()
        )
    }
    viewModel {
        AdminStorageUsageViewModel(
            materialRepository = get()
        )
    }
}
