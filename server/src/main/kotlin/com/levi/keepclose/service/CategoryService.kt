package com.levi.keepclose.service

import com.levi.keepclose.dto.category.CategoryRequest
import com.levi.keepclose.error.ConflictException
import com.levi.keepclose.error.EntityNotFoundException
import com.levi.keepclose.mapper.toModel
import com.levi.keepclose.model.Category
import com.levi.keepclose.repository.CategoryRepository
import com.levi.keepclose.repository.CategoryRuleRepository // Supondo que você já criou
import java.util.UUID

class CategoryService(
    private val categoryRepository: CategoryRepository,
    private val categoryRuleRepository: CategoryRuleRepository // Injetando a dependência
) {

    // READ
    fun findAll(): List<Category> {
        return categoryRepository.findAll()
    }

    fun findById(id: UUID): Category {
        return categoryRepository.findById(id)
            ?: throw EntityNotFoundException("Categoria não encontrada")
    }

    // CREATE
    fun create(request: CategoryRequest): Category {
        // A validação já foi feita na rota (validated()).
        // Aqui geramos o ID e transformamos em Model.
        val categoryToCreate = request.toModel(UUID.randomUUID())

        // Salva no banco (o repositório lança ConflictException se o nome já existir)
        return categoryRepository.insert(categoryToCreate)
    }

    // UPDATE
    fun update(id: UUID, request: CategoryRequest): Category {
        // 1. Verifica se a categoria existe antes de tentar atualizar
        // (Isso evita um erro genérico do banco, mas pode ser omitido se o repositório já tratar)
        val existing = categoryRepository.findById(id)
            ?: throw EntityNotFoundException("Categoria não encontrada")

        val categoryToUpdate = request.toModel(id)

        // 2. Tenta atualizar no banco
        if (!categoryRepository.update(categoryToUpdate)) {
            throw EntityNotFoundException("Categoria não encontrada")
        }

        // 3. Retorna o objeto atualizado (poderíamos buscar do banco de novo, mas já temos os dados)
        return categoryToUpdate
    }

    // DELETE
    fun delete(id: UUID) {
        // 1. Verifica se a categoria existe
        val existing = categoryRepository.findById(id)
            ?: throw EntityNotFoundException("Categoria não encontrada")

        // 2. REGRA DE NEGÓCIO EXTRA (Exemplo):
        // Não permitir deletar uma categoria se ela for usada por alguma regra
        // (ou se tiver transações, no futuro).
        // O ideal é que o banco faça isso via ON DELETE RESTRICT/CASCADE,
        // mas se você quiser checar em código antes:
        val rules = categoryRuleRepository.findByCategoryId(id)
        if (rules.isNotEmpty()) {
            throw ConflictException("Não é possível deletar uma categoria que possui regras de categorização")
        }

        // 3. Deleta no banco
        val deleted = categoryRepository.delete(id)
        if (!deleted) {
            throw EntityNotFoundException("Categoria não encontrada")
        }
    }
}