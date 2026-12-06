package com.levi.keepclose.routes

import com.levi.keepclose.dto.category.CategoryRequest
import com.levi.keepclose.error.EntityNotFoundException
import com.levi.keepclose.mapper.toModel
import com.levi.keepclose.mapper.toResponse
import com.levi.keepclose.repository.CategoryRepository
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

fun Route.categoryRoutes(repository: CategoryRepository) {

    route("/categories") {

        // SELECT: lista categorias
        get {
            call.respond(repository.findAll().map { it.toResponse() })
        }

        // SELECT: uma categoria
        get("/{id}") {
            val category = repository.findById(call.idParam())
                ?: throw EntityNotFoundException("Categoria não encontrada")
            call.respond(category.toResponse())
        }

        // INSERT: o id novo é gerado aqui
        post {
            val category = call.receive<CategoryRequest>().toModel(UUID.randomUUID())
            call.respond(HttpStatusCode.Created, repository.insert(category).toResponse())
        }

        // UPDATE: o id vem da URL
        put("/{id}") {
            val id = call.idParam()
            val category = call.receive<CategoryRequest>().toModel(id)
            if (!repository.update(category)) {
                throw EntityNotFoundException("Categoria não encontrada")
            }
            val updated = repository.findById(id)
                ?: throw EntityNotFoundException("Categoria não encontrada")
            call.respond(HttpStatusCode.OK, updated.toResponse())
        }

        // DELETE
        delete("/{id}") {
            if (!repository.delete(call.idParam())) {
                throw EntityNotFoundException("Categoria não encontrada")
            }
            call.respond(HttpStatusCode.NoContent)
        }
    }
}