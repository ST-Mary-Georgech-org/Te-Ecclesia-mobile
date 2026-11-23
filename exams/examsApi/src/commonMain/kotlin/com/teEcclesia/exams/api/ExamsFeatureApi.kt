package com.teEcclesia.exams.api

import androidx.compose.runtime.Stable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey

@Stable
interface ExamsFeatureApi {
    operator fun invoke(): (NavKey) -> NavEntry<NavKey>
}

