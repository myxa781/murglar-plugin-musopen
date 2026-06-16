package com.badmanners.murglar.lib.musopen.localization

import com.badmanners.murglar.lib.core.localization.DefaultMessages
import com.badmanners.murglar.lib.core.localization.Messages
import com.badmanners.murglar.lib.core.localization.RussianMessages

interface MusopenMessages : Messages {
    override val popular: String
    val byComposer: String
    val byPeriod:   String
    val search:     String
    val noTags:     String
}

object MusopenDefaultMessages : DefaultMessages(), MusopenMessages {
    override val serviceName = "Musopen"
    override val popular     = "🔥 Popular"
    override val byComposer  = "🎼 By Composer"
    override val byPeriod    = "📅 By Period"
    override val search      = "Search"
    override val noTags      = "Tags are not supported"
}

object MusopenRussianMessages : RussianMessages(), MusopenMessages {
    override val serviceName = "Musopen"
    override val popular     = "🔥 Популярное"
    override val byComposer  = "🎼 По композитору"
    override val byPeriod    = "📅 По периоду"
    override val search      = "Поиск"
    override val noTags      = "Теги не поддерживаются"
}
