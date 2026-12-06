package com.levi.keepclose.dto.category

import com.levi.keepclose.CategoryType
import kotlinx.serialization.Serializable

@Serializable
data class CategoryRequest (
    val name: String,
    val type: CategoryType
)

