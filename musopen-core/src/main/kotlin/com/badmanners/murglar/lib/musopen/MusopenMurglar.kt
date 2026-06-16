package com.badmanners.murglar.lib.musopen

import com.badmanners.murglar.lib.core.localization.DefaultMessages
import com.badmanners.murglar.lib.core.localization.MessageException
import com.badmanners.murglar.lib.core.localization.RussianMessages
import com.badmanners.murglar.lib.core.log.LoggerMiddleware
import com.badmanners.murglar.lib.core.model.node.Node
import com.badmanners.murglar.lib.core.model.track.source.Bitrate
import com.badmanners.murglar.lib.core.model.track.source.Extension
import com.badmanners.murglar.lib.core.model.track.source.Source
import com.badmanners.murglar.lib.core.network.NetworkMiddleware
import com.badmanners.murglar.lib.core.notification.NotificationMiddleware
import com.badmanners.murglar.lib.core.preference.PreferenceMiddleware
import com.badmanners.murglar.lib.core.service.BaseMurglar
import com.badmanners.murglar.lib.musopen.api.MusopenApi
import com.badmanners.murglar.lib.musopen.localization.MusopenDefaultMessages
import com.badmanners.murglar.lib.musopen.localization.MusopenMessages
import com.badmanners.murglar.lib.musopen.localization.MusopenRussianMessages
import com.badmanners.murglar.lib.musopen.login.MusopenLoginResolver
import com.badmanners.murglar.lib.musopen.model.MusopenTrack
import com.badmanners.murglar.lib.musopen.node.MusopenNodeResolver

class MusopenMurglar(
    id: String,
    preferences: PreferenceMiddleware,
    network: NetworkMiddleware,
    notifications: NotificationMiddleware,
    logger: LoggerMiddleware
) : BaseMurglar<MusopenTrack, MusopenMessages>(
    id, MESSAGES, preferences, network, notifications, logger
) {
    companion object {
        val MESSAGES = mapOf(
            DefaultMessages.DEFAULT to MusopenDefaultMessages,
            RussianMessages.RUSSIAN to MusopenRussianMessages
        )
    }

    override val possibleFormats = listOf(Extension.MP3 to Bitrate.B_UNKNOWN)

    override val loginResolver = MusopenLoginResolver()

    val api = MusopenApi(network)

    override val nodeResolver = MusopenNodeResolver(this, messages)

    override suspend fun resolveSourceForUrl(track: MusopenTrack, source: Source) = source

    override suspend fun getTags(track: MusopenTrack, parent: Node?) =
        throw MessageException(messages.noTags)

    override suspend fun getTracksByMediaIds(mediaIds: List<String>): List<MusopenTrack> = emptyList()
}
