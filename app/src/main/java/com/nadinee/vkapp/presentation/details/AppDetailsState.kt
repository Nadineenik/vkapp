package com.nadinee.vkapp.presentation.details

import com.nadinee.vkapp.domain.model.DomainAppInfo

sealed class AppDetailsState {
    object Loading : AppDetailsState()
    data class Content(
        val appDetails: DomainAppInfo,
        val installState: InstallState = InstallState.NotInstalled,
        val descriptionCollapsed: Boolean = false
    ) : AppDetailsState()
    object Error : AppDetailsState()
}
