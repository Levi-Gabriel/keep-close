package com.levi.keepclose.core

import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class Transaction (
    val id: UUID,
    val description: String,
    val amount: BigDecimal,
    val date: LocalDate,
    val accountId: UUID,
    val categoryId: UUID?
) {

}