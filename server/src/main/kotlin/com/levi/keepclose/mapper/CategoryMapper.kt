package com.levi.keepclose.mapper

import com.levi.keepclose.dto.category.CategoryRequest
import com.levi.keepclose.dto.category.CategoryResponse
import com.levi.keepclose.error.ValidationException
import com.levi.keepclose.model.Category
import java.util.UUID

fun CategoryRequest.toModel(id: UUID): Category {
    val cleanName = name.trim()
    if (cleanName.isEmpty()) {
        throw ValidationException("O nome da categoria é obrigatório")
    }
    if (cleanName.length > 100) {
        throw ValidationException("O nome da categoria deve ter no máximo 100 caracteres")
    }
    return Category(id = id, name = cleanName, type = type)
}

fun Category.toResponse() = CategoryResponse(
    id = id.toString(),
    name = name,
    type = type
)