package br.dev.singular.overview.domain.model

data class EpisodeDetails(
    val id: Long,
    val name: String,
    val tvShowTitle: String,
    val overview: String,
    val airDate: String,
    val runtime: Int,
    val stillPath: String,
    val voteAverage: Double,
    val voteCount: Int,
    val guestStars: List<Person>,
    val crew: List<Person>,
    val seasonNumber: Int,
    val episodeNumber: Int,
)
