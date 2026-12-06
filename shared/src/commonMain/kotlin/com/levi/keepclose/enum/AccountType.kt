package com.levi.keepclose

import kotlinx.serialization.Serializable

@Serializable
enum class AccountType (val label: String) {
    CHECKING("Conta corrente"),
    SAVINGS("Conta poupança"),
    CREDIT_CARD("Cartão de crédito"),
    CASH("Dinheiro"),
    INVESTMENT("Investimento")
}
