package com.nadinee.vkapp.data.mapper

import com.nadinee.vkapp.data.dto.NetworkAppDto
import com.nadinee.vkapp.data.local.AppDetailsEntity
import com.nadinee.vkapp.domain.model.DomainAppInfo

fun AppDetailsEntity.toDomain(): DomainAppInfo {
    return DomainAppInfo(
        id = this.id,
        name = this.name,
        description = this.description,
        category = this.category,
        iconUrl = this.iconUrl,
        isInWishlist = this.isInWishlist // Здесь берем из БД
    )
}

fun DomainAppInfo.toEntity(): AppDetailsEntity {
    return AppDetailsEntity(
        id = this.id,
        name = this.name,
        description = this.description,
        category = this.category,
        iconUrl = this.iconUrl,
        isInWishlist = this.isInWishlist
    )
}

fun NetworkAppDto.toDomain(): DomainAppInfo {
    return DomainAppInfo(
        id = this.id,
        name = this.name,
        description = this.description ?: "Нет описания",
        category = this.category ?: "Без категории",
        iconUrl = this.iconUrl,
        isInWishlist = false // <-- ИСПРАВЛЕНИЕ: При загрузке из сети вишлист всегда false
    )
}
