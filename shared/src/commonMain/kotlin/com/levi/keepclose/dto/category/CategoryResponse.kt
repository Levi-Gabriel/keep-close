package com.levi.keepclose.dto.category

import com.levi.keepclose.CategoryType
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class CategoryResponse(
    val id: String,
    val name: String,
    val type: CategoryType
)