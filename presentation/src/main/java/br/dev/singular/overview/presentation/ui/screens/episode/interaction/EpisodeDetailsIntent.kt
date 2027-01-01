package br.dev.singular.overview.presentation.ui.screens.episode.interaction

sealed interface EpisodeDetailsIntent {
    data object Load : EpisodeDetailsIntent
    data object Refresh : EpisodeDetailsIntent
    data object ToggleWatched : EpisodeDetailsIntent
    data object DismissLoginAlert : EpisodeDetailsIntent
    data object DismissWatchedNotice : EpisodeDetailsIntent
}
