package br.dev.singular.overview.domain.model

data class Episode(
    val id: Long,
    val name: String,
    val episodeNumber: Int,
    val runtime: Int,
    val stillPath: String,
)
