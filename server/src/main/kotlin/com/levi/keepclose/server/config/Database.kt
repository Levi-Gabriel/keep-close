package main.kotlin.com.levi.keepclose.server.config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.application.*
import org.flywaydb.core.Flyway
import org.jetbrains.exposed.sql.Database

fun Application.configureDatabase() {
    val config = enviroment.config
    val dataSource = HikariDataSource(HikariConfig().apply {
        jdbcUrl = config.property("database.url").getString()
        username = config.property("database.user").getString()
        password = config.property("database.password").getString()
        driverClassName = "org.postgresql.Driver"
        maximumPoolSize = 5
    })

    Flyway.configure().dataSOurce(dataSource).load().migrate()

    Database.connect(dataSource)

}