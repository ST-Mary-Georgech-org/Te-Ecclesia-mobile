package com.teEcclesia.materials.presentation.screen.adminStorageUsage

import com.teEcclesia.materials.domain.model.LargestAttachment

interface AdminStorageUsageInteractionListener {
    fun onClickBack()
    fun onRefresh()
    fun onRetry()
    fun onLoadMore()
    fun onClickAttachment(attachment: LargestAttachment)
}
