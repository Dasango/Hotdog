pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Hotdog"
include(":app")
include(":core:database")
include(":core:model")
include(":core:data")
include(":core:domain")
include(":core:designsystem")
include(":core:compartir")

include(":feature:auth")
include(":feature:inicio")
include(":feature:onboarding")
include(":feature:equipo")
include(":feature:clientes")
include(":feature:menu")
include(":feature:caja")
include(":feature:cocina")
include(":feature:ajustes")
include(":feature:productos")
include(":feature:inventario")
include(":feature:ventas")
