package com.levi.keepclose.model

import com.levi.keepclose.AccountType
import java.math.BigDecimal
import java.util.UUID

data class Account(
    val id: UUID,
    val name: String,
    val type: AccountType,
    val initialBalance: BigDecimal,
    val balance: BigDecimal
) {
    fun hasNegativeBalance(): Boolean {
        return balance < BigDecimal.ZERO
    }
}