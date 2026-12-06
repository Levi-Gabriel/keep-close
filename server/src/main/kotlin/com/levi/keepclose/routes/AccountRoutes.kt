package com.levi.keepclose.routes

import com.levi.keepclose.dto.account.AccountRequest
import com.levi.keepclose.error.EntityNotFoundException
import com.levi.keepclose.mapper.toModel
import com.levi.keepclose.mapper.toResponse
import com.levi.keepclose.repository.AccountRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import java.util.UUID

fun Route.accountRoutes(repository: AccountRepository) {
    route("/accounts") {

        // SELECT: lista contas com saldo (view account_balance)
        get {
            call.respond(repository.findAll().map { it.toResponse() })
        }

        // SELECT: uma conta
        get("/{id}") {
            val account = repository.findById(call.idParam())
                ?: throw EntityNotFoundException("Conta não encontrada")
            call.respond(account.toResponse())
        }

        // INSERT: o id novo é gerado aqui
        post {
            val account = call.receive<AccountRequest>().toModel(UUID.randomUUID())
            call.respond(HttpStatusCode.Created, repository.insert(account).toResponse())
        }

        // UPDATE: o id vem da URL
        put("/{id}") {
            val id = call.idParam()
            val account = call.receive<AccountRequest>().toModel(id)
            if (!repository.update(account)) {
                throw EntityNotFoundException("Conta não encontrada")
            }
            val updated = repository.findById(id)
                ?: throw EntityNotFoundException("Conta não encontrada")
            call.respond(updated.toResponse())
        }

        // DELETE
        delete("/{id}") {
            if (!repository.delete(call.idParam())) {
                throw EntityNotFoundException("Conta não encontrada")
            }
            call.respond(HttpStatusCode.NoContent)
        }
    }
}