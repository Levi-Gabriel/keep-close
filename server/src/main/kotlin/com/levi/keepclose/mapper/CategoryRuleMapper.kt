package com.levi.keepclose.mapper

import com.levi.keepclose.dto.categoryRule.CategoryRuleRequest
import com.levi.keepclose.dto.categoryRule.CategoryRuleResponse
import com.levi.keepclose.error.ValidationException
import com.levi.keepclose.model.CategoryRule
import java.util.UUID

fun CategoryRuleRequest.toModel(id: UUID): CategoryRule {
    val cleanKeyword = keyword.trim()
    if (cleanKeyword.isEmpty()) {
        throw ValidationException("A palavra-chave é obrigatória")
    }
    if (cleanKeyword.length < 2) {
        throw ValidationException("A palavra-chave deve ter pelo menos 2 caracteres")
    }
    if (cleanKeyword.length > 100) {
        throw ValidationException("A palavra-chave deve ter no máximo 100 caracteres")
    }

    if (categoryId.isBlank()) {
        throw ValidationException("A categoria da regra é obrigatória")
    }

    return CategoryRule(
        id = id,
        keyword = cleanKeyword,
        categoryId = categoryId.trim().toUuidOrThrow()
    )
}

fun CategoryRule.toResponse() = CategoryRuleResponse(
    id = id.toString(),
    keyword = keyword,
    categoryId = categoryId.toString()
)