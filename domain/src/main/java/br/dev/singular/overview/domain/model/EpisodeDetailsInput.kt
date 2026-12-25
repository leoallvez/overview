package br.dev.singular.overview.domain.model

data class EpisodeDetailsInput(
    val tvShowId: Long,
    val tvShowTitle: String,
    val seasonNumber: Int,
    val episodeNumber: Int,
)
