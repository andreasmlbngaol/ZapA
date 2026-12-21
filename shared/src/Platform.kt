package id.andreasmlbngaol.zap_a

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
