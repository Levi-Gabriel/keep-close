package com.levi.keepclose.mapper

import com.levi.keepclose.dto.account.AccountRequest
import com.levi.keepclose.dto.account.AccountResponse
import com.levi.keepclose.error.ValidationException
import com.levi.keepclose.model.Account
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.UUID

fun AccountRequest.toModel(id: UUID): Account {
    val cleanName = name.trim()
    if (cleanName.isEmpty()) {
        throw ValidationException("O nome da conta é obrigatório")
    }
    if (cleanName.length > 100) {
        throw ValidationException("O nome da conta deve ter no máximo 100 caracteres")
    }

    val initial = initialBalance.trim().toBigDecimalOrNull()
        ?: throw ValidationException("Saldo inicial inválido: use o formato 1500.00")
    if (initial.abs() >= BigDecimal("1000000000000")) {   // limite do NUMERIC(14,2)
        throw ValidationException("Saldo inicial fora do limite permitido")
    }
    val scaled = initial.setScale(2, RoundingMode.HALF_UP)

    return Account(
        id = id,
        name = cleanName,
        type = type,
        initialBalance = scaled,
        balance = scaled   // provisório: o saldo real vem da view account_balance
    )
}

fun Account.toResponse() = AccountResponse(
    id = id.toString(),
    name = name,
    type = type,
    initialBalance = initialBalance.toPlainString(),
    balance = balance.toPlainString()
)