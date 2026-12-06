package com.levi.keepclose.error

/** Base das exceções de negócio. O StatusPages as converte em respostas HTTP. */
sealed class AppException(message: String, cause: Throwable? = null) :
    RuntimeException(message, cause)

/** Dados inválidos enviados pelo cliente -> HTTP 400 */
class ValidationException(message: String) : AppException(message)

/** Registro que não existe -> HTTP 404 */
class EntityNotFoundException(message: String) : AppException(message)

/** Conflito com o estado atual (nome duplicado, FK em uso) -> HTTP 409 */
class ConflictException(message: String, cause: Throwable? = null) : AppException(message, cause)