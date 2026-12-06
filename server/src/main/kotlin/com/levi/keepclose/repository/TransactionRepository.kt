package com.levi.keepclose.repository

import com.levi.keepclose.CategoryType
import com.levi.keepclose.core.Transaction
import com.levi.keepclose.error.ValidationException
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException
import java.sql.Types
import java.time.LocalDate
import java.util.UUID
import javax.sql.DataSource

class TransactionRepository(private val dataSource: DataSource) {

    private val columns =
        "transaction_id, description, amount, transaction_date, account_id, category_id"

    private fun ResultSet.toTransaction() = Transaction(
        id = getObject("transaction_id", UUID::class.java),
        description = getString("description"),
        amount = getBigDecimal("amount"),
        date = getObject("transaction_date", LocalDate::class.java),
        accountId = getObject("account_id", UUID::class.java),
        categoryId = getObject("category_id", UUID::class.java)   // null se NULL no banco
    )

    // category_id é opcional: UUID nulo precisa de setNull
    private fun PreparedStatement.setNullableUuid(index: Int, value: UUID?) {
        if (value == null) setNull(index, Types.OTHER) else setObject(index, value)
    }

    // 23503 = foreign_key_violation (conta ou categoria inexistente)
    private fun SQLException.isForeignKeyViolation() = sqlState == "23503"

    private fun missingReference() =
        ValidationException("A conta ou a categoria informada não existe")

    // SELECT com filtros opcionais (conta, categoria, período, sem categoria)
    fun findAll(
        accountId: UUID? = null,
        categoryId: UUID? = null,
        from: LocalDate? = null,
        to: LocalDate? = null,
        onlyUncategorized: Boolean = false
    ): List<Transaction> = dataSource.connection.use { conn ->
        val conditions = mutableListOf<String>()
        val params = mutableListOf<Any>()

        accountId?.let { conditions += "account_id = ?"; params += it }
        categoryId?.let { conditions += "category_id = ?"; params += it }
        from?.let { conditions += "transaction_date >= ?"; params += it }
        to?.let { conditions += "transaction_date <= ?"; params += it }
        if (onlyUncategorized) conditions += "category_id IS NULL"

        val where = if (conditions.isEmpty()) "" else "WHERE " + conditions.joinToString(" AND ")

        conn.prepareStatement(
            """
            SELECT $columns
            FROM transactions
            $where
            ORDER BY transaction_date DESC, transaction_id DESC
            """
        ).use { ps ->
            params.forEachIndexed { i, p -> ps.setObject(i + 1, p) }
            ps.executeQuery().use { rs ->
                buildList { while (rs.next()) add(rs.toTransaction()) }
            }
        }
    }

    // SELECT: uma transação
    fun findById(id: UUID): Transaction? = dataSource.connection.use { conn ->
        conn.prepareStatement(
            """
            SELECT $columns
            FROM transactions
            WHERE transaction_id = ?
            """
        ).use { ps ->
            ps.setObject(1, id)
            ps.executeQuery().use { rs -> if (rs.next()) rs.toTransaction() else null }
        }
    }

    // INSERT
    fun insert(transaction: Transaction): Transaction = dataSource.connection.use { conn ->
        try {
            conn.prepareStatement(
                """
                INSERT INTO transactions
                    (transaction_id, description, amount, transaction_date, account_id, category_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """
            ).use { ps ->
                ps.setObject(1, transaction.id)
                ps.setString(2, transaction.description)
                ps.setBigDecimal(3, transaction.amount)
                ps.setObject(4, transaction.date)
                ps.setObject(5, transaction.accountId)
                ps.setNullableUuid(6, transaction.categoryId)
                ps.executeUpdate()
            }
        } catch (e: SQLException) {
            if (e.isForeignKeyViolation()) throw missingReference()
            throw e
        }
        transaction
    }

    // UPDATE (retorna false se o id não existe)
    fun update(transaction: Transaction): Boolean = dataSource.connection.use { conn ->
        try {
            conn.prepareStatement(
                """
                UPDATE transactions
                SET description = ?, amount = ?, transaction_date = ?,
                    account_id = ?, category_id = ?
                WHERE transaction_id = ?
                """
            ).use { ps ->
                ps.setString(1, transaction.description)
                ps.setBigDecimal(2, transaction.amount)
                ps.setObject(3, transaction.date)
                ps.setObject(4, transaction.accountId)
                ps.setNullableUuid(5, transaction.categoryId)
                ps.setObject(6, transaction.id)
                ps.executeUpdate() > 0
            }
        } catch (e: SQLException) {
            if (e.isForeignKeyViolation()) throw missingReference()
            throw e
        }
    }

    // DELETE (retorna false se o id não existe)
    fun delete(id: UUID): Boolean = dataSource.connection.use { conn ->
        conn.prepareStatement("DELETE FROM transactions WHERE transaction_id = ?").use { ps ->
            ps.setObject(1, id)
            ps.executeUpdate() > 0
        }
    }

    // UPDATE em lote: categoriza as transações sem categoria pela regra mais específica
    // (palavra-chave mais longa) cujo tipo combine com o sinal do valor.
    // Retorna quantas transações foram categorizadas.
    fun categorizeUncategorized(): Int = dataSource.connection.use { conn ->
        conn.prepareStatement(
            """
            UPDATE transactions t
            SET category_id = m.category_id
            FROM (
                SELECT DISTINCT ON (t2.transaction_id)
                       t2.transaction_id, r.category_id
                FROM transactions t2
                JOIN category_rule r
                     ON POSITION(LOWER(r.keyword) IN LOWER(t2.description)) > 0
                JOIN category c ON c.category_id = r.category_id
                WHERE t2.category_id IS NULL
                  AND ((c.type = 'EXPENSE' AND t2.amount < 0)
                    OR (c.type = 'INCOME'  AND t2.amount > 0))
                ORDER BY t2.transaction_id, LENGTH(r.keyword) DESC
            ) m
            WHERE t.transaction_id = m.transaction_id
            """
        ).use { ps -> ps.executeUpdate() }
    }

    // Regra mais específica (palavra-chave mais longa) que combine com a descrição
// e cuja categoria seja do tipo informado
    fun findCategoryIdByRule(description: String, type: CategoryType): UUID? =
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                """
            SELECT r.category_id
            FROM category_rule r
            JOIN category c ON c.category_id = r.category_id
            WHERE POSITION(LOWER(r.keyword) IN LOWER(?)) > 0
              AND c.type = ?
            ORDER BY LENGTH(r.keyword) DESC
            LIMIT 1
            """
            ).use { ps ->
                ps.setString(1, description)
                ps.setString(2, type.name)
                ps.executeQuery().use { rs ->
                    if (rs.next()) rs.getObject("category_id", UUID::class.java) else null
                }
            }
        }
}