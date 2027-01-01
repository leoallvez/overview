package br.dev.singular.overview.domain.model

data class EpisodeDetails(
    val id: Long,
    val tvShowTitle: String,
    val episodeName: String,
    val overview: String,
    val airDate: String,
    val runtime: Int,
    val stillPath: String,
    val voteAverage: Double,
    val voteCount: Int,
    val credits: Credits,
    val videos: List<Video>,
    val seasonNumber: Int,
    val episodeNumber: Int,
)
