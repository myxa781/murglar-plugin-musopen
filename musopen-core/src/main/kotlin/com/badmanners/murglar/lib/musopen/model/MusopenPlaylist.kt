package com.badmanners.murglar.lib.musopen.model

import com.badmanners.murglar.lib.core.model.artist.BaseArtist
import com.badmanners.murglar.lib.core.utils.contract.Model

@Model
class MusopenPlaylist(
    id: String,
    title: String,
    iconUrl: String? = null
) : BaseArtist(
    id            = id,
    name          = title,
    smallCoverUrl = iconUrl,
    bigCoverUrl   = iconUrl,
    serviceUrl    = "https://musopen.org"
)
