package com.levi.keepclose.dto.account

import com.levi.keepclose.AccountType
import kotlinx.serialization.Serializable

@Serializable
data class AccountRequest(
    val name: String,
    val type: AccountType,
    val initialBalance: String
)