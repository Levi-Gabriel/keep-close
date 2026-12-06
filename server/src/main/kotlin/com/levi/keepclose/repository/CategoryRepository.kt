package com.levi.keepclose.repository

import com.levi.keepclose.CategoryType
import com.levi.keepclose.error.ConflictException
import com.levi.keepclose.model.Category
import java.sql.ResultSet
import java.sql.SQLException
import java.util.UUID
import javax.sql.DataSource

class CategoryRepository(private val dataSource: DataSource) {

    private fun ResultSet.toCategory() = Category(
        id = getObject("category_id", UUID::class.java),
        name = getString("name"),
        type = CategoryType.valueOf(getString("type"))
    )

    // 23505 = unique_violation (nome de categoria duplicado)
    private fun SQLException.isUniqueViolation() = sqlState == "23505"

    // 23503 = foreign_key_violation (categoria em uso)
    private fun SQLException.isForeignKeyViolation() = sqlState == "23503"

    private fun duplicate(name: String) =
        ConflictException("Já existe uma categoria chamada '$name'")

    // SELECT
    fun findAll(): List<Category> = dataSource.connection.use { conn ->
        conn.prepareStatement(
            """
            SELECT category_id, name, type
            FROM category
            ORDER BY name
            """
        ).use { ps ->
            ps.executeQuery().use { rs ->
                buildList { while (rs.next()) add(rs.toCategory()) }
            }
        }
    }

    fun findById(id: UUID): Category? = dataSource.connection.use { conn ->
        conn.prepareStatement(
            """
            SELECT category_id, name, type
            FROM category
            WHERE category_id = ?
            """
        ).use { ps ->
            ps.setObject(1, id)
            ps.executeQuery().use { rs ->
                if (rs.next()) rs.toCategory() else null
            }
        }
    }

    // INSERT
    fun insert(category: Category): Category = dataSource.connection.use { conn ->
        try {
            conn.prepareStatement(
                """
                INSERT INTO category (category_id, name, type)
                VALUES (?, ?, ?)
                """
            ).use { ps ->
                ps.setObject(1, category.id)
                ps.setString(2, category.name)
                ps.setObject(3, category.type.name, java.sql.Types.OTHER)
                ps.executeUpdate()
            }
        } catch (e: SQLException) {
            if (e.isUniqueViolation()) throw duplicate(category.name)
            throw e
        }
        category
    }

    // UPDATE (retorna false se o id não existe)
    fun update(category: Category): Boolean = dataSource.connection.use { conn ->
        try {
            conn.prepareStatement(
                """
                UPDATE category
                SET name = ?, type = ?
                WHERE category_id = ?
                """
            ).use { ps ->
                ps.setString(1, category.name)
                ps.setObject(2, category.type.name, java.sql.Types.OTHER)
                ps.setObject(3, category.id)
                ps.executeUpdate() > 0
            }
        } catch (e: SQLException) {
            if (e.isUniqueViolation()) throw duplicate(category.name)
            throw e
        }
    }

    // DELETE (retorna false se o id não existe)
    fun delete(id: UUID): Boolean = dataSource.connection.use { conn ->
        try {
            conn.prepareStatement("DELETE FROM category WHERE category_id = ?").use { ps ->
                ps.setObject(1, id)
                ps.executeUpdate() > 0
            }
        } catch (e: SQLException) {
            if (e.isForeignKeyViolation()) {
                throw ConflictException("A categoria está em uso e não pode ser excluída")
            }
            throw e
        }
    }
}