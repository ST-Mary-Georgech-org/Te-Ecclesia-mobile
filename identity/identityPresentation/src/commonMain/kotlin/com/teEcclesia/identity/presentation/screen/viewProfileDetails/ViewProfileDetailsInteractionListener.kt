package com.teEcclesia.identity.presentation.screen.viewProfileDetails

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
}
