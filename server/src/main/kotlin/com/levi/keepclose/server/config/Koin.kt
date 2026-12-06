package com.levi.keepclose.server.config

import com.levi.keepclose.repository.AccountRepository
import com.levi.keepclose.repository.CategoryRepository
import com.levi.keepclose.repository.CategoryRuleRepository
import com.levi.keepclose.repository.TransactionRepository
import com.levi.keepclose.service.CategoryService
import com.levi.keepclose.service.TransactionService
import io.ktor.server.application.*
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger
import javax.sql.DataSource

fun Application.configureKoin(dataSource: DataSource) {
    install(Koin) {
        slf4jLogger()
        modules(module {
            single<DataSource> { dataSource }

            // Repositórios
            singleOf(::AccountRepository)
            singleOf(::CategoryRepository)
            singleOf(::CategoryRuleRepository)
            singleOf(::TransactionRepository)

            // Serviços
            singleOf(::CategoryService)
            singleOf(::TransactionService)
        })
    }
}