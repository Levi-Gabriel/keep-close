package com.levi.keepclose.mapper

import com.levi.keepclose.error.ValidationException
import java.util.UUID
fun String.toUuidOrThrow(): UUID =
    try {
        UUID.fromString(this)
    } catch (e: IllegalArgumentException) {
        throw ValidationException("ID inválido: $this")
    }