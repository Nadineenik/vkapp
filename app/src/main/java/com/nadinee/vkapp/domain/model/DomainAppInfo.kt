package com.nadinee.vkapp.domain.model

data class DomainAppInfo(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val iconUrl: String?,
    val isInWishlist: Boolean = false
)
