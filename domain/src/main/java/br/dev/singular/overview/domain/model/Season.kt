package br.dev.singular.overview.domain.model

data class Season(
    val id: Long,
    val tvShowTitle: String,
    val numberOfSeasons: Int,
    val name: String,
    val seasonNumber: Int,
    val episodes: List<Episode>,
)
