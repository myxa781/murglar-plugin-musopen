package com.badmanners.murglar.lib.musopen.model

import com.badmanners.murglar.lib.core.model.node.NodeType
import com.badmanners.murglar.lib.core.model.track.BaseTrack
import com.badmanners.murglar.lib.core.model.track.source.Source
import com.badmanners.murglar.lib.core.utils.contract.Model

@Model
class MusopenTrack(
    id: String,
    title: String,
    composerName: String,
    performer: String,
    pieceTitle: String,
    durationMs: Long,
    smallCoverUrl: String?,
    sources: List<Source>,
    serviceUrl: String,
    override val nodeType: String = NodeType.TRACK
) : BaseTrack(
    id               = id,
    title            = title,
    subtitle         = performer.ifBlank { null },
    artistIds        = emptyList(),
    artistNames      = listOf(composerName),
    albumId          = null,
    albumName        = pieceTitle,
    albumReleaseDate = null,
    indexInAlbum     = null,
    volumeNumber     = null,
    durationMs       = durationMs,
    genre            = null,
    explicit         = false,
    gain             = null,
    peak             = null,
    sources          = sources,
    mediaId          = id,
    smallCoverUrl    = smallCoverUrl,
    bigCoverUrl      = smallCoverUrl,
    serviceUrl       = serviceUrl
)
