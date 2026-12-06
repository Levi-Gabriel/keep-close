package com.levi.keepclose.mapper

import com.levi.keepclose.core.Transaction
import com.levi.keepclose.dto.transaction.TransactionRequest
import com.levi.keepclose.dto.transaction.TransactionResponse
import com.levi.keepclose.error.ValidationException
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.DateTimeException
import java.time.LocalDate
import java.util.UUID

fun TransactionRequest.toModel(id: UUID): Transaction {
    val cleanDescription = description.trim()
    if (cleanDescription.isEmpty()) {
        throw ValidationException("A descrição da transação é obrigatória")
    }
    if (cleanDescription.length > 255) {
        throw ValidationException("A descrição deve ter no máximo 255 caracteres")
    }

    val parsedAmount = (amount.trim().toBigDecimalOrNull()
        ?: throw ValidationException("Valor inválido: use o formato -45.90"))
        .setScale(2, RoundingMode.HALF_UP)
    if (parsedAmount.signum() == 0) {
        throw ValidationException("O valor da transação não pode ser zero")
    }
    if (parsedAmount.abs() >= BigDecimal("1000000000000")) {   // limite do NUMERIC(14,2)
        throw ValidationException("Valor fora do limite permitido")
    }

    if (date.isBlank()) {
        throw ValidationException("A data da transação é obrigatória")
    }
    val parsedDate = try {
        LocalDate.parse(date.trim())
    } catch (e: DateTimeException) {
        throw ValidationException("Data inválida: use o formato yyyy-MM-dd")
    }

    if (accountId.isBlank()) {
        throw ValidationException("A conta da transação é obrigatória")
    }

    return Transaction(
        id = id,
        description = cleanDescription,
        amount = parsedAmount,
        date = parsedDate,
        accountId = accountId.trim().toUuidOrThrow(),
        categoryId = categoryId?.takeIf { it.isNotBlank() }?.trim()?.toUuidOrThrow()
    )
}

fun Transaction.toResponse() = TransactionResponse(
    id = id.toString(),
    description = description,
    amount = amount.toPlainString(),
    date = date.toString(),
    accountId = accountId.toString(),
    categoryId = categoryId?.toString()
)