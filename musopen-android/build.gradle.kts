plugins {
    alias(catalog.plugins.murglar.plugin.android)
}

murglarAndroidPlugin {
    id = "musopen"
    name = "Musopen"
    version = catalog.versions.murglar.musopen.map(String::toInt)
    entryPointClass = "com.badmanners.murglar.lib.musopen.MusopenMurglar"
}

dependencies {
    implementation(project(":musopen-core"))
}

android {
    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
}
