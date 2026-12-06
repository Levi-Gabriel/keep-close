package com.levi.keepclose.repository

import com.levi.keepclose.AccountType
import com.levi.keepclose.model.Account
import java.sql.ResultSet
import java.sql.SQLException
import java.util.UUID
import javax.sql.DataSource

class AccountRepository(private val dataSource: DataSource) {
    fun ResultSet.toAccount(): Account = Account(
        id = getObject("account_id", UUID::class.java),
        name = getString("name"),
        type = AccountType.valueOf(getString("type")),
        initialBalance = getBigDecimal("initial_balance"),
        balance = getBigDecimal("balance")
    )
    fun findAll(): List<Account> = dataSource.connection.use { conn ->
        conn.prepareStatement(
            "SELECT account_id, name, type, initial_balance, balance FROM account_balance ORDER BY name"
        ).use { ps ->
            ps.executeQuery().use { rs ->
                buildList { while (rs.next()) add(rs.toAccount()) }
            }
        }
    }

    fun findById(id: UUID): Account? = dataSource.connection.use { conn ->
        conn.prepareStatement(
            "SELECT account_id, name, type, initial_balance, balance FROM account_balance WHERE account_id = ?"
        ).use { ps ->
            ps.setObject(1, id)
            ps.executeQuery().use { rs -> if (rs.next()) rs.toAccount() else null }
        }
    }

    fun insert(account: Account): Account {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "INSERT INTO account (account_id, name, type, initial_balance) VALUES (?, ?, ?, ?)"
            ).use { ps ->
                ps.setObject(1, account.id)
                ps.setString(2, account.name)
                ps.setString(3, account.type.name)
                ps.setBigDecimal(4, account.initialBalance)
                ps.executeUpdate()
            }
        }
        return findById(account.id) ?: error("Conta recém-criada não encontrada")
    }

    fun update(account: Account): Boolean = dataSource.connection.use { conn ->
        conn.prepareStatement(
            "UPDATE account SET name = ?, type = ?, initial_balance = ? WHERE account_id = ?"
        ).use { ps ->
            ps.setString(1, account.name)
            ps.setString(2, account.type.name)
            ps.setBigDecimal(3, account.initialBalance)
            ps.setObject(4, account.id)
            ps.executeUpdate() > 0
        }
    }

    fun delete(id: UUID): Boolean = dataSource.connection.use { conn ->
        try {
            conn.prepareStatement("DELETE FROM account WHERE account_id = ?").use { ps ->
                ps.setObject(1, id)
                ps.executeUpdate() > 0
            }
        } catch (e: SQLException) {
            if (e.sqlState == "23503") { // FK violation
                // O repositório apenas repassa o erro técnico, a regra de negócio fica no Service
                throw e
            }
            throw e
        }
    }
}