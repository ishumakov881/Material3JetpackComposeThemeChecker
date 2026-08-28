package com.ishumakov881.jctheme

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform