package com.levi.keepclose.routes

import com.levi.keepclose.dto.categoryRule.CategoryRuleRequest
import com.levi.keepclose.error.EntityNotFoundException
import com.levi.keepclose.mapper.toModel
import com.levi.keepclose.mapper.toResponse
import com.levi.keepclose.repository.CategoryRepository
import com.levi.keepclose.repository.CategoryRuleRepository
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

fun Route.categoryRuleRoutes(
    repository: CategoryRuleRepository,
    categoryRepository: CategoryRepository
) {
    route("/rules") {

        // SELECT: lista regras
        get {
            call.respond(repository.findAll().map { it.toResponse() })
        }

        // SELECT: uma regra
        get("/{id}") {
            val rule = repository.findById(call.idParam())
                ?: throw EntityNotFoundException("Regra não encontrada")
            call.respond(rule.toResponse())
        }

        // INSERT: o id novo é gerado aqui
        post {
            val rule = call.receive<CategoryRuleRequest>().toModel(UUID.randomUUID())
            categoryRepository.findById(rule.categoryId)
                ?: throw EntityNotFoundException("Categoria não encontrada")
            call.respond(HttpStatusCode.Created, repository.insert(rule).toResponse())
        }

        // UPDATE: o id vem da URL
        put("/{id}") {
            val id = call.idParam()
            val rule = call.receive<CategoryRuleRequest>().toModel(id)
            categoryRepository.findById(rule.categoryId)
                ?: throw EntityNotFoundException("Categoria não encontrada")
            if (!repository.update(rule)) {
                throw EntityNotFoundException("Regra não encontrada")
            }
            val updated = repository.findById(id)
                ?: throw EntityNotFoundException("Regra não encontrada")
            call.respond(HttpStatusCode.OK, updated.toResponse())
        }

        // DELETE
        delete("/{id}") {
            if (!repository.delete(call.idParam())) {
                throw EntityNotFoundException("Regra não encontrada")
            }
            call.respond(HttpStatusCode.NoContent)
        }
    }
}