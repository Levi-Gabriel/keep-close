package com.levi.keepclose.dto.account

import com.levi.keepclose.AccountType
import kotlinx.serialization.Serializable

@Serializable
data class AccountResponse(
    val id: String,
    val name: String,
    val type: AccountType,
    val initialBalance: String,
    val balance: String
)