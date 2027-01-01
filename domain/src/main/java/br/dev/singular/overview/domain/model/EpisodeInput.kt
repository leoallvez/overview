package br.dev.singular.overview.domain.model

data class EpisodeInput(
    val tvShowId: Long,
    val seasonNumber: Int,
    val episodeNumber: Int,
)
