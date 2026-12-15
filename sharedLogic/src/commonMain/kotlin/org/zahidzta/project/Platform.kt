package org.zahidzta.project

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform