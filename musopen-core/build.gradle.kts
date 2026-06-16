plugins {
    alias(catalog.plugins.murglar.plugin.core)
}

murglarPlugin {
    id = "musopen"
    name = "Musopen"
    version = catalog.versions.murglar.musopen.map(String::toInt)
    entryPointClass = "com.badmanners.murglar.lib.musopen.MusopenMurglar"
}
