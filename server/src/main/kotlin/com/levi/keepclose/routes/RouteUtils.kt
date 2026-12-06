package com.levi.keepclose.routes

import com.levi.keepclose.error.ValidationException
import io.ktor.server.application.ApplicationCall
import java.util.UUID

// Lê o {id} da URL e converte para UUID (400 se for inválido)
internal fun ApplicationCall.idParam(): UUID {
    val raw = parameters["id"] ?: throw ValidationException("ID não informado")
    return try {
        UUID.fromString(raw)
    } catch (e: IllegalArgumentException) {
        throw ValidationException("ID inválido: $raw")
    }
}