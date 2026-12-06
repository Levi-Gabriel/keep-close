package com.levi.keepclose.dto.categoryRule

import kotlinx.serialization.Serializable

@Serializable
data class CategoryRuleResponse(
    val id: String,
    val keyword: String,
    val categoryId: String
)