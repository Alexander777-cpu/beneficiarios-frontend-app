package pe.upeu.beneficiarios

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform