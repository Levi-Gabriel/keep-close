package main.kotlin.com.levi.keepclose.server.config

import io.ktor.server.application.*
import org.koin.dsl.module
import org.koin.ktor.plugin.Koin

val appModule = module {
    // Vá registrando conforme criar os arquivos, por exemplo:
    // singleOf(::AccountRepository)
    // singleOf(::CategorizationService)
}

fun Application.configureKoin() {
    install(Koin) {
        modules(appModule)
    }
}