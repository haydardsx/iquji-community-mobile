rootProject.name = "iquji-community-mobile"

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

dependencyResolutionManagement {
    @Suppress("UnstableApiUsage")
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    @Suppress("UnstableApiUsage")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

file("gradle/public-modules.txt").readLines().forEach { module ->
    include(":$module")
    project(":$module").projectDir = file("modules/ui/${if (module == "iquji-community-mobile-component") "widgets" else module}")
}

include(":demo")
project(":demo").projectDir = file("demo")
include(":demo:shared")
project(":demo:shared").projectDir = file("demo/shared")
