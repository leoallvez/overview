package br.dev.singular.overview.domain.model

data class WatchedTvShow(
    val showId: Long,
    val updatedAt: String,
    val watchedEpisodesBySeason: Map<Int, List<Int>>
) {
    fun geEpisodes(season: Int) =
        watchedEpisodesBySeason.getOrDefault(season, emptyList())

    fun isEpisodeWatched(input: EpisodeInput): Boolean =
        geEpisodes(input.seasonNumber).contains(input.episodeNumber)
}
