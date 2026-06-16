package com.badmanners.murglar.lib.musopen.model

import com.badmanners.murglar.lib.core.model.artist.BaseArtist
import com.badmanners.murglar.lib.core.utils.contract.Model

@Model
class MusopenComposer(
    id: String,
    val slug: String,
    name: String,
    smallCoverUrl: String?,
    serviceUrl: String
) : BaseArtist(
    id            = id,
    name          = name,
    smallCoverUrl = smallCoverUrl,
    bigCoverUrl   = smallCoverUrl,
    serviceUrl    = serviceUrl
)
