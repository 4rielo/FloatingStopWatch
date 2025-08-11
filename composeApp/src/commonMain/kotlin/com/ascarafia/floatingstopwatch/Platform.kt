package com.ascarafia.floatingstopwatch

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform