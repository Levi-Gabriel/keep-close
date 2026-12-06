package com.levi.keepclose.routes

import com.levi.keepclose.dto.transaction.CategorizeResponse
import com.levi.keepclose.dto.transaction.TransactionRequest
import com.levi.keepclose.error.EntityNotFoundException
import com.levi.keepclose.error.ValidationException
import com.levi.keepclose.mapper.toModel
import com.levi.keepclose.mapper.toResponse
import com.levi.keepclose.mapper.toUuidOrThrow
import com.levi.keepclose.repository.TransactionRepository
import com.levi.keepclose.service.TransactionService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import java.time.DateTimeException
import java.time.LocalDate
import java.util.UUID

fun Route.transactionRoutes(
    service: TransactionService,
    repository: TransactionRepository
) {
    route("/transactions") {

        // SELECT: lista com filtros opcionais
        // ?accountId=&categoryId=&from=2026-12-01&to=2026-12-31&uncategorized=true
        get {
            val from = call.queryDate("from")
            val to = call.queryDate("to")
            if (from != null && to != null && from.isAfter(to)) {
                throw ValidationException("A data inicial deve ser anterior à data final")
            }

            val list = repository.findAll(
                accountId = call.queryUuid("accountId"),
                categoryId = call.queryUuid("categoryId"),
                from = from,
                to = to,
                onlyUncategorized = call.request.queryParameters["uncategorized"].toBoolean()
            )
            call.respond(list.map { it.toResponse() })
        }

        // SELECT: uma transação
        get("/{id}") {
            val transaction = repository.findById(call.idParam())
                ?: throw EntityNotFoundException("Transação não encontrada")
            call.respond(transaction.toResponse())
        }

        // INSERT (sem categoria: o serviço tenta preencher pelas regras)
        post {
            val transaction = call.receive<TransactionRequest>().toModel(UUID.randomUUID())
            call.respond(HttpStatusCode.Created, service.create(transaction).toResponse())
        }

        // UPDATE em lote: categoriza todas as transações sem categoria
        post("/categorize") {
            call.respond(CategorizeResponse(service.categorizeUncategorized()))
        }

        // UPDATE
        put("/{id}") {
            val transaction = call.receive<TransactionRequest>().toModel(call.idParam())
            call.respond(service.update(transaction).toResponse())
        }

        // DELETE
        delete("/{id}") {
            if (!repository.delete(call.idParam())) {
                throw EntityNotFoundException("Transação não encontrada")
            }
            call.respond(HttpStatusCode.NoContent)
        }
    }
}

// Query param opcional convertido para UUID (400 se inválido)
private fun ApplicationCall.queryUuid(name: String): UUID? =
    request.queryParameters[name]?.takeIf { it.isNotBlank() }?.trim()?.toUuidOrThrow()

// Query param opcional convertido para LocalDate (400 se inválido)
private fun ApplicationCall.queryDate(name: String): LocalDate? =
    request.queryParameters[name]?.takeIf { it.isNotBlank() }?.let {
        try {
            LocalDate.parse(it.trim())
        } catch (e: DateTimeException) {
            throw ValidationException("Parâmetro '$name' inválido: use o formato yyyy-MM-dd")
        }
    }