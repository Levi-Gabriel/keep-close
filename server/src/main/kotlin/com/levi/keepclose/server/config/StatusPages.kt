package com.levi.keepclose.server.config

import com.levi.keepclose.dto.ErrorResponse
import com.levi.keepclose.error.ConflictException
import com.levi.keepclose.error.EntityNotFoundException
import com.levi.keepclose.error.ValidationException
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import kotlinx.serialization.SerializationException

fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<ValidationException> { call, e ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse(e.message ?: "Requisição inválida"))
        }
        exception<BadRequestException> { call, e ->
            val detail = generateSequence<Throwable>(e) { it.cause }
                .firstOrNull { it is SerializationException }
                ?.message.orEmpty()
            val message = if (detail.contains("Enum")) {
                "Valor inválido em um campo de opções (por exemplo, tipo da categoria ou da conta)"
            } else {
                "Corpo da requisição inválido"
            }
            call.respond(HttpStatusCode.BadRequest, ErrorResponse(message))
        }
        exception<EntityNotFoundException> { call, e ->
            call.respond(HttpStatusCode.NotFound, ErrorResponse(e.message ?: "Não encontrado"))
        }
        exception<ConflictException> { call, e ->
            call.respond(HttpStatusCode.Conflict, ErrorResponse(e.message ?: "Conflito"))
        }
        exception<Throwable> { call, e ->
            call.application.log.error("Erro não tratado", e)
            call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Erro interno do servidor"))
        }
    }
}