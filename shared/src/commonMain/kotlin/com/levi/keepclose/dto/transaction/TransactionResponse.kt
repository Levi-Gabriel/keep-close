package com.levi.keepclose.dto.transaction

import kotlinx.serialization.Serializable
import java.util.Date

@Serializable
data class TransactionResponse (
    val id : String,
    val description : String,
    val amount : String,
    val date : String,
    val accountId : String,
    val categoryId : String?

)