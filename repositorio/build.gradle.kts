plugins {
    alias(libs.plugins.kotlin.jvm)
}

// Módulo Kotlin puro (sin Android): interfaces de repositorio e implementaciones
// que envuelven la fuente única de :datos.
kotlin {
    jvmToolchain(11)
}

dependencies {
    // api: las interfaces exponen Cliente/Producto/Pedido de :datos.
    api(project(":datos"))
    // StateFlow forma parte de la API pública de los repositorios.
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
}
