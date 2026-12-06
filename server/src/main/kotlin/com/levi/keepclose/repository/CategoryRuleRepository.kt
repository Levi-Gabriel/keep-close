package com.levi.keepclose.repository

import com.levi.keepclose.error.ConflictException
import com.levi.keepclose.model.CategoryRule
import java.sql.ResultSet
import java.sql.SQLException
import java.util.UUID
import javax.sql.DataSource

class CategoryRuleRepository(private val dataSource: DataSource) {

    private fun ResultSet.toCategoryRule() = CategoryRule(
        id = getObject("rule_id", UUID::class.java),
        keyword = getString("keyword"),
        categoryId = getObject("category_id", UUID::class.java)
    )
    // 23505 = unique_violation no PostgreSQL (keyword duplicada)
    private fun SQLException.isUniqueViolation() = sqlState == "23505"

    // SELECT: todas as regras
    fun findAll(): List<CategoryRule> = dataSource.connection.use { conn ->
        conn.prepareStatement(
            """
            SELECT rule_id, keyword, category_id
            FROM category_rule
            ORDER BY keyword
            """
        ).use { ps ->
            ps.executeQuery().use { rs ->
                buildList { while (rs.next()) add(rs.toCategoryRule()) }
            }
        }
    }

    // SELECT: uma regra por ID
    fun findById(id: UUID): CategoryRule? = dataSource.connection.use { conn ->
        conn.prepareStatement(
            """
            SELECT rule_id, keyword, category_id
            FROM category_rule
            WHERE rule_id = ?
            """
        ).use { ps ->
            ps.setObject(1, id)
            ps.executeQuery().use { rs ->
                if (rs.next()) rs.toCategoryRule() else null
            }
        }
    }

    // SELECT: regras de uma categoria específica (útil para o Service)
    fun findByCategoryId(categoryId: UUID): List<CategoryRule> = dataSource.connection.use { conn ->
        conn.prepareStatement(
            """
            SELECT rule_id, keyword, category_id
            FROM category_rule
            WHERE category_id = ?
            ORDER BY keyword
            """
        ).use { ps ->
            ps.setObject(1, categoryId)
            ps.executeQuery().use { rs ->
                buildList { while (rs.next()) add(rs.toCategoryRule()) }
            }
        }
    }

    // INSERT
    fun insert(rule: CategoryRule): CategoryRule = dataSource.connection.use { conn ->
        try {
            conn.prepareStatement(
                """
                INSERT INTO category_rule (rule_id, keyword, category_id)
                VALUES (?, ?, ?)
                """
            ).use { ps ->
                ps.setObject(1, rule.id)
                ps.setString(2, rule.keyword)
                ps.setObject(3, rule.categoryId)
                ps.executeUpdate()
            }
        } catch (e: SQLException) {
            if (e.isUniqueViolation()) {
                throw ConflictException("A palavra-chave '${rule.keyword}' já está associada a outra categoria.")
            }
            throw e
        }
        rule
    }

    // UPDATE (retorna false se o id não existe)
    fun update(rule: CategoryRule): Boolean = dataSource.connection.use { conn ->
        try {
            conn.prepareStatement(
                """
                UPDATE category_rule
                SET keyword = ?, category_id = ?
                WHERE rule_id = ?
                """
            ).use { ps ->
                ps.setString(1, rule.keyword)
                ps.setObject(2, rule.categoryId)
                ps.setObject(3, rule.id)
                ps.executeUpdate() > 0
            }
        } catch (e: SQLException) {
            if (e.isUniqueViolation()) {
                throw ConflictException("A palavra-chave '${rule.keyword}' já está associada a outra categoria.")
            }
            throw e
        }
    }

    // DELETE (retorna false se o id não existe)
    fun delete(id: UUID): Boolean = dataSource.connection.use { conn ->
        conn.prepareStatement("DELETE FROM category_rule WHERE rule_id = ?").use { ps ->
            ps.setObject(1, id)
            ps.executeUpdate() > 0
        }
    }
}