package com.levi.keepclose

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
