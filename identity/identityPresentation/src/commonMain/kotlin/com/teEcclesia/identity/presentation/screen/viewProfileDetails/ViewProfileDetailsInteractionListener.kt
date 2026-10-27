package com.teEcclesia.identity.presentation.screen.viewProfileDetails

import com.teEcclesia.identity.domain.model.UserSummary

interface ViewProfileDetailsInteractionListener {
    fun onClickBack()
    fun onNextStep()
    fun onPreviousStep()
    fun onRefresh()
    fun onClickProfileImage()
    fun onClickIdentityCertificate()
    fun onClickOrdinationCertificate()
    fun onDismissImageViewer()
    fun onDismissPdfViewer()
    fun onRetryPdfViewer()
    fun onClickChild(child: UserSummary)
    fun onClickPartner(partner: UserSummary)
}
