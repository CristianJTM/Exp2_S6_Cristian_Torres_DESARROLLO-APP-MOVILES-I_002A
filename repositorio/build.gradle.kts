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

    testImplementation(libs.junit)
}
