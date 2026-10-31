package br.dev.singular.overview.presentation.ui.screens.seasons.interaction

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import br.dev.singular.overview.presentation.tagging.TagManager
import br.dev.singular.overview.presentation.tagging.params.TagCommon
import br.dev.singular.overview.presentation.ui.components.snackbar.UiSnackbarVisuals
import br.dev.singular.overview.presentation.ui.navigation.Destination
import br.dev.singular.overview.presentation.ui.navigation.INavigationWrapper

@Immutable
class SeasonsActions(
    private val navigation: INavigationWrapper? = null,
    private val handleIntent: (SeasonsIntent) -> Unit = {},
    private val onShowSnackbar: (UiSnackbarVisuals) -> Unit = {}
) {
    val tagPath: String = "/seasons"

    fun onBack() {
        TagManager.logClick(customPath = tagPath, detail = TagCommon.Detail.BACK)
        navigation?.popBackStack()
    }

    fun onLoad(tvShowId: Long) = handleIntent(SeasonsIntent.Load(tvShowId))

    fun onSeasonSelected(seasonNumber: Int) {
        TagManager.logClick(customPath = tagPath, detail = "season-selected")
        handleIntent(SeasonsIntent.SelectSeason(seasonNumber))
    }

    fun onEpisodeSelected(tvShowId: Long, seasonNumber: Int, episodeNumber: Int) {
        TagManager.logClick(customPath = tagPath, detail = "episode-selected")
        navigation?.navigate(
            Destination.EpisodeDetails.editRoute(
                tvShowId = tvShowId,
                seasonNumber = seasonNumber,
                episodeNumber = episodeNumber
            )
        )
    }

    fun onToggleWatched(episodeNumber: Int) {
        TagManager.logClick(customPath = tagPath, detail = "toggle-watched")
        handleIntent(SeasonsIntent.ToggleEpisodeWatched(episodeNumber))
    }

    fun onMarkSeason() {
        TagManager.logClick(customPath = tagPath, detail = "mark-season-watched")
        handleIntent(SeasonsIntent.MarkSeasonWatched)
    }

    fun onWatched(visuals: UiSnackbarVisuals) {
        TagManager.logInteraction(customPath = tagPath, detail = "watched")
        onShowSnackbar(visuals)
        handleIntent(SeasonsIntent.DismissWatchedNotice)
    }

    fun onRefresh() {
        TagManager.logClick(customPath = tagPath, detail = TagCommon.Detail.REFRESH)
        handleIntent(SeasonsIntent.Refresh)
    }

    fun onLoginConfirm() {
        TagManager.logClick(customPath = tagPath, detail = "login-required-confirm")
        handleIntent(SeasonsIntent.DismissLoginAlert)
        navigation?.navigate(Destination.Favorites.route)
    }

    fun onLoginDismiss() {
        TagManager.logClick(customPath = tagPath, detail = "login-required-cancel")
        handleIntent(SeasonsIntent.DismissLoginAlert)
    }
}

@Composable
fun rememberSeasonsActions(
    navigation: INavigationWrapper? = null,
    handleIntent: (SeasonsIntent) -> Unit = {},
    onShowSnackbar: (UiSnackbarVisuals) -> Unit = {}
) = remember(navigation, handleIntent, onShowSnackbar) {
    SeasonsActions(navigation, handleIntent, onShowSnackbar)
}
