pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "MistRealm"
include(":app", ":core:model", ":core:plugin-api", ":core:plugin-runtime", ":core:renderer", ":design-system")
