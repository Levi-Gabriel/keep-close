package com.levi.keepclose.app

import com.levi.keepclose.dto.HealthResponse
import com.levi.keepclose.repository.AccountRepository
import com.levi.keepclose.repository.CategoryRepository
import com.levi.keepclose.repository.CategoryRuleRepository
import com.levi.keepclose.repository.TransactionRepository
import com.levi.keepclose.routes.accountRoutes
import com.levi.keepclose.routes.categoryRoutes
import com.levi.keepclose.routes.categoryRuleRoutes
import com.levi.keepclose.routes.transactionRoutes
import com.levi.keepclose.server.config.configureDatabase
import com.levi.keepclose.server.config.configureKoin
import com.levi.keepclose.server.config.configureStatusPages
import com.levi.keepclose.service.TransactionService
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import com.levi.keepclose.server.config.configureSerialization
import org.koin.ktor.ext.inject

fun Application.module() {
    configureSerialization()
    val dataSource = configureDatabase()
    configureKoin(dataSource)
    configureStatusPages()

    val accountRepository by inject<AccountRepository>()
    val categoryRepository by inject<CategoryRepository>()
    val categoryRuleRepository by inject<CategoryRuleRepository>()
    val transactionRepository by inject<TransactionRepository>()
    val transactionService by inject<TransactionService>()

    routing {
        get("/health") {
            dataSource.connection.use { conn ->
                conn.createStatement().use { it.execute("SELECT 1") }
            }
            call.respond(HealthResponse("ok"))
        }

        accountRoutes(accountRepository)
        categoryRoutes(categoryRepository)
        categoryRuleRoutes(categoryRuleRepository, categoryRepository)
        transactionRoutes(transactionService, transactionRepository)
    }
}
