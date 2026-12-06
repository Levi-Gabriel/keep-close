package com.levi.keepclose.dto.categoryRule

import kotlinx.serialization.Serializable

@Serializable
data class CategoryRuleRequest (
    val keyword: String,
    val categoryId: String
)

