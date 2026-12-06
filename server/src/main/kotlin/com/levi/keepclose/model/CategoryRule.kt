package com.levi.keepclose.model

import java.util.UUID

data class CategoryRule(
    val id: UUID,
    val keyword: String,
    val categoryId: UUID // <-- Adicionado para ligar a regra à categoria
) {
    init {
        // Regra de negócio: A palavra-chave não pode ser vazia ou em branco
        require(keyword.isNotBlank()) { "A palavra-chave não pode ser vazia" }
        // Regra de negócio: Evitar keywords gigantes (espelhando o VARCHAR(100))
        require(keyword.length <= 100) { "A palavra-chave deve ter no máximo 100 caracteres" }
    }
}