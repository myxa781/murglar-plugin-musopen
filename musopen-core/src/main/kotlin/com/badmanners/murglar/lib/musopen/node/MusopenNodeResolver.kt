package com.badmanners.murglar.lib.musopen.node

import com.badmanners.murglar.lib.core.model.node.NamedPath
import com.badmanners.murglar.lib.core.model.node.Node
import com.badmanners.murglar.lib.core.model.node.NodeParameters.PagingType.ENDLESSLY_PAGEABLE
import com.badmanners.murglar.lib.core.model.node.NodeParameters.PagingType.NON_PAGEABLE
import com.badmanners.murglar.lib.core.model.node.NodeType
import com.badmanners.murglar.lib.core.model.node.Path
import com.badmanners.murglar.lib.core.node.BaseNodeResolver
import com.badmanners.murglar.lib.core.node.MappedEntity
import com.badmanners.murglar.lib.core.node.Root
import com.badmanners.murglar.lib.core.node.Search
import com.badmanners.murglar.lib.core.node.Track
import com.badmanners.murglar.lib.musopen.MusopenMurglar
import com.badmanners.murglar.lib.musopen.localization.MusopenMessages
import com.badmanners.murglar.lib.musopen.model.MusopenComposer
import com.badmanners.murglar.lib.musopen.model.MusopenPeriod
import com.badmanners.murglar.lib.musopen.model.MusopenTrack

class MusopenNodeResolver(
    murglar: MusopenMurglar,
    messages: MusopenMessages
) : BaseNodeResolver<MusopenMurglar, MusopenMessages>(murglar, messages) {

    private val api get() = murglar.api

    override val configurations = listOf(

        Root(
            pattern = "musopenPopular",
            name = messages::popular,
            paging = ENDLESSLY_PAGEABLE,
            hasSubdirectories = true,
            isOwn = false,
            contentNodeType = NodeType.TRACK,
            nodeContentSupplier = { p, page, _ ->
                api.fetchRecordings(api.popularUrl(), page ?: 1).tracks
                    .map { it.convertTrack(trackPath(p, it.id)) }
            }
        ),

        Root(
            pattern = "musopenComposers",
            name = messages::byComposer,
            paging = NON_PAGEABLE,
            hasSubdirectories = true,
            isOwn = false,
            contentNodeType = NodeType.ARTIST,
            nodeContentSupplier = { p, _, _ ->
                api.fetchComposers().map { it.convertComposer(composerPath(p, it)) }
            }
        ),

        MappedEntity(
            pattern = "musopenComposers/composer-<composerId>",
            paging = ENDLESSLY_PAGEABLE,
            hasSubdirectories = false,
            type = NodeType.ARTIST,
            contentNodeType = NodeType.TRACK,
            relatedPaths = { emptyList<NamedPath>() },
            like = null,
            nodeSupplier = { p, params ->
                val id = params["composerId"]!!
                MusopenComposer("composer-$id", id, id, null,
                    "https://musopen.org/music/?composer=$id").convertComposer(p)
            },
            nodeContentSupplier = { p, page, params ->
                val id = params["composerId"]!!
                api.fetchRecordings(api.composerUrl(id), page ?: 1).tracks
                    .map { it.convertTrack(trackPath(p, it.id)) }
            }
        ),

        Root(
            pattern = "musopenPeriods",
            name = messages::byPeriod,
            paging = NON_PAGEABLE,
            hasSubdirectories = true,
            isOwn = false,
            contentNodeType = NodeType.ARTIST,
            nodeContentSupplier = { p, _, _ ->
                api.staticPeriods().map { it.convertPeriod(periodPath(p, it)) }
            }
        ),

        MappedEntity(
            pattern = "musopenPeriods/period-<periodSlug>",
            paging = ENDLESSLY_PAGEABLE,
            hasSubdirectories = false,
            type = NodeType.ARTIST,
            contentNodeType = NodeType.TRACK,
            relatedPaths = { emptyList<NamedPath>() },
            like = null,
            nodeSupplier = { p, params ->
                val slug = params["periodSlug"]!!
                val name = api.staticPeriods().find { it.slug == slug }?.name ?: slug
                MusopenPeriod("period-$slug", slug, name).convertPeriod(p)
            },
            nodeContentSupplier = { p, page, params ->
                val slug = params["periodSlug"]!!
                api.fetchRecordings(api.periodUrl(slug), page ?: 1).tracks
                    .map { it.convertTrack(trackPath(p, it.id)) }
            }
        ),

        Search(
            pattern = "musopenSearch",
            name = messages::search,
            hasSubdirectories = false,
            contentNodeType = NodeType.TRACK,
            nodeContentSupplier = { p, page, params ->
                val q = params.getQuery().ifEmpty { return@Search emptyList() }
                api.fetchRecordings(api.searchUrl(q), page ?: 1).tracks
                    .map { it.convertTrack(trackPath(p, it.id)) }
            }
        ),

        Track(
            pattern = "*/track-<trackId>",
            relatedPaths = { emptyList<NamedPath>() },
            nodeSupplier = { p, params ->
                val id = params["trackId"]!!
                MusopenTrack(
                    id = "track-$id", title = id, composerName = "", performer = "",
                    pieceTitle = "", durationMs = 0L, smallCoverUrl = null,
                    sources = emptyList(), serviceUrl = ""
                ).convertTrack(p)
            }
        )
    )

    override suspend fun getTracksByMediaIds(mediaIds: List<String>): List<MusopenTrack> = emptyList()

    private fun trackPath(parent: Path, id: String): Path = parent.child(id)
    private fun composerPath(parent: Path, c: MusopenComposer): Path = parent.child("composer-${c.slug}")
    private fun periodPath(parent: Path, pr: MusopenPeriod): Path = parent.child("period-${pr.slug}")

    private fun composerPathFn(p: Path, @Suppress("UNUSED_PARAMETER") c: MusopenComposer): Path = p
    private fun MusopenComposer.convertComposer(p: Path) = convert(::composerPathFn, p)

    private fun periodPathFn(p: Path, @Suppress("UNUSED_PARAMETER") pr: MusopenPeriod): Path = p
    private fun MusopenPeriod.convertPeriod(p: Path) = convert(::periodPathFn, p)

    private fun trackPathFn(p: Path, @Suppress("UNUSED_PARAMETER") t: MusopenTrack): Path = p
    private fun MusopenTrack.convertTrack(p: Path) = convert(::trackPathFn, p)
}
