package br.dev.singular.overview.presentation.ui.screens.episode.interaction

import br.dev.singular.overview.presentation.model.EpisodeDetailsInputUiModel

sealed interface EpisodeDetailsIntent {
    data class Load(val input: EpisodeDetailsInputUiModel) : EpisodeDetailsIntent
    data object Refresh : EpisodeDetailsIntent
    data object ToggleWatched : EpisodeDetailsIntent
    data object NextEpisode : EpisodeDetailsIntent
    data object PreviousEpisode : EpisodeDetailsIntent
    data object DismissLoginAlert : EpisodeDetailsIntent
    data object DismissWatchedNotice : EpisodeDetailsIntent
}
