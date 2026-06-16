package com.badmanners.murglar.lib.musopen.model

import com.badmanners.murglar.lib.core.model.artist.BaseArtist
import com.badmanners.murglar.lib.core.utils.contract.Model

@Model
class MusopenPeriod(
    id: String,
    val slug: String,
    name: String
) : BaseArtist(
    id            = id,
    name          = name,
    smallCoverUrl = null,
    bigCoverUrl   = null,
    serviceUrl    = "https://musopen.org/music/?period=$slug"
)
