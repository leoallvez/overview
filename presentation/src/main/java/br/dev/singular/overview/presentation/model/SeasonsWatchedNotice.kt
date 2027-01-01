package br.dev.singular.overview.presentation.model

import androidx.compose.runtime.Immutable

@Immutable
sealed interface SeasonsWatchedNotice {

    @Immutable
    data class EpisodeItem(
        val episodeNumber: Int,
        val watchedCount: Int,
        val totalCount: Int,
        val seasonNumber: Int
    ) : SeasonsWatchedNotice

    @Immutable
    data class EpisodeDetails(
        val episodeNumber: Int,
        val watchedCount: Int,
        val seasonNumber: Int
    ) : SeasonsWatchedNotice

    @Immutable
    data class Season(
        val seasonNumber: Int,
        val totalCount: Int
    ) : SeasonsWatchedNotice
}
