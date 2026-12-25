package br.dev.singular.overview.presentation.ui.screens.episode.interaction

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import br.dev.singular.overview.presentation.model.EpisodeDetailsInputUiModel
import br.dev.singular.overview.presentation.tagging.TagManager
import br.dev.singular.overview.presentation.tagging.params.TagCommon
import br.dev.singular.overview.presentation.ui.components.snackbar.UiSnackbarVisuals
import br.dev.singular.overview.presentation.ui.navigation.Destination
import br.dev.singular.overview.presentation.ui.navigation.INavigationWrapper

@Immutable
class EpisodeDetailsActions(
    private val navigation: INavigationWrapper? = null,
    private val handleIntent: (EpisodeDetailsIntent) -> Unit = {},
    private val onShowSnackbar: (UiSnackbarVisuals) -> Unit = {}
) {
    val tagPath: String = "/episode-details"

    fun onBack() {
        TagManager.logClick(customPath = tagPath, detail = TagCommon.Detail.BACK)
        navigation?.popBackStack()
    }

    fun onLoad(input: EpisodeDetailsInputUiModel) {
        handleIntent(EpisodeDetailsIntent.Load(input))
    }

    fun onLoad(tvShowId: Long, seasonNumber: Int, episodeNumber: Int) {
        onLoad(
            EpisodeDetailsInputUiModel(
                tvShowId = tvShowId,
                seasonNumber = seasonNumber,
                episodeNumber = episodeNumber,
            )
        )
    }

    fun onToggleWatched() {
        TagManager.logClick(customPath = tagPath, detail = "toggle_watched")
        handleIntent(EpisodeDetailsIntent.ToggleWatched)
    }

    fun onNextEpisode() {
        TagManager.logClick(customPath = tagPath, detail = "next_episode")
        handleIntent(EpisodeDetailsIntent.NextEpisode)
    }

    fun onPreviousEpisode() {
        TagManager.logClick(customPath = tagPath, detail = "previous_episode")
        handleIntent(EpisodeDetailsIntent.PreviousEpisode)
    }

    fun onWatched(visuals: UiSnackbarVisuals) {
        TagManager.logInteraction(customPath = tagPath, detail = "watched")
        onShowSnackbar(visuals)
        handleIntent(EpisodeDetailsIntent.DismissWatchedNotice)
    }

    fun onRefresh() {
        TagManager.logClick(customPath = tagPath, detail = TagCommon.Detail.REFRESH)
        handleIntent(EpisodeDetailsIntent.Refresh)
    }

    fun onLoginConfirm() {
        TagManager.logClick(customPath = tagPath, detail = "login-required-confirm")
        handleIntent(EpisodeDetailsIntent.DismissLoginAlert)
        navigation?.navigate(Destination.Favorites.route)
    }

    fun onLoginDismiss() {
        TagManager.logClick(customPath = tagPath, detail = "login-required-cancel")
        handleIntent(EpisodeDetailsIntent.DismissLoginAlert)
    }
}

@Composable
fun rememberEpisodeDetailsActions(
    navigation: INavigationWrapper? = null,
    handleIntent: (EpisodeDetailsIntent) -> Unit = {},
    onShowSnackbar: (UiSnackbarVisuals) -> Unit = {}
) = remember(navigation, handleIntent, onShowSnackbar) {
    EpisodeDetailsActions(navigation, handleIntent, onShowSnackbar)
}
