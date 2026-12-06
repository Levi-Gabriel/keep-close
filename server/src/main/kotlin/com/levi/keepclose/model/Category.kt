package com.levi.keepclose.model

import com.levi.keepclose.CategoryType
import java.util.UUID


data class Category(
    val id: UUID,
    val name: String,
    val type: CategoryType,
) {
    init {
        require(name.isNotBlank()) { "Nome da categoria é obrigatório" }
        require(name.length <= 50) { "Nome da categoria muito longo" }
    }

    fun isExpense(): Boolean = type == CategoryType.EXPENSE
    fun isIncome(): Boolean = type == CategoryType.INCOME
}