package com.levi.keepclose.service

import com.levi.keepclose.CategoryType
import com.levi.keepclose.core.Transaction
import com.levi.keepclose.error.EntityNotFoundException
import com.levi.keepclose.error.ValidationException
import com.levi.keepclose.repository.CategoryRepository
import com.levi.keepclose.repository.TransactionRepository

class TransactionService(
    private val transactions: TransactionRepository,
    private val categories: CategoryRepository
) {

    // Na criação, se não veio categoria, tenta preencher pelas regras
    fun create(transaction: Transaction): Transaction {
        val toSave = if (transaction.categoryId != null) {
            validateSign(transaction)
            transaction
        } else {
            val type = if (transaction.amount.signum() < 0) CategoryType.EXPENSE else CategoryType.INCOME
            transaction.copy(categoryId = transactions.findCategoryIdByRule(transaction.description, type))
        }
        return transactions.insert(toSave)
    }

    // Na edição, a categoria enviada é respeitada (null = sem categoria, sem regra automática)
    fun update(transaction: Transaction): Transaction {
        validateSign(transaction)
        if (!transactions.update(transaction)) {
            throw EntityNotFoundException("Transação não encontrada")
        }
        return transactions.findById(transaction.id)
            ?: throw EntityNotFoundException("Transação não encontrada")
    }

    fun categorizeUncategorized(): Int = transactions.categorizeUncategorized()

    // Despesa precisa de valor negativo e receita de valor positivo
    private fun validateSign(transaction: Transaction) {
        val categoryId = transaction.categoryId ?: return
        val category = categories.findById(categoryId)
            ?: throw ValidationException("A categoria informada não existe")

        val valid = when (category.type) {
            CategoryType.EXPENSE -> transaction.amount.signum() < 0
            CategoryType.INCOME -> transaction.amount.signum() > 0
        }
        if (!valid) {
            val expected = if (category.type == CategoryType.EXPENSE) "negativo" else "positivo"
            throw ValidationException(
                "Categoria '${category.name}' é de ${category.type.name}: o valor deve ser $expected"
            )
        }
    }
}