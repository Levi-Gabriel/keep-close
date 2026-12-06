package com.levi.keepclose

import kotlinx.serialization.Serializable
@Serializable
enum class CategoryType (val label: String) {
    INCOME("Receita"),
    EXPENSE("Despesa")
}
