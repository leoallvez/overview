package br.dev.singular.overview.data.model

data class WatchedTvShowData(
    val showId: Long,
    val updatedAt: String,
    val watchedEpisodesBySeason: Map<Int, List<Int>>
)
