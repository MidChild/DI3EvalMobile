package org.diiage.evald3avril

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform