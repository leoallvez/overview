package br.dev.singular.overview.presentation.ui.screens.seasons

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.res.stringResource
import br.dev.singular.overview.presentation.R
import br.dev.singular.overview.presentation.model.SeasonsWatchedNotice
import br.dev.singular.overview.presentation.ui.components.snackbar.UiSnackbarVisuals
import br.dev.singular.overview.presentation.ui.components.snackbar.style.UiSnackbarStyle

/**
 * An effect that notifies the user, through a snackbar, when an episode or an entire season
 * is marked as watched.
 *
 * @param watchedNotice The pending watched notification event, or null when idle.
 * @param onShow Callback that receives watched snackbar to display.
 */
@Composable
internal fun SeasonsWatchedEffect(
    watchedNotice: SeasonsWatchedNotice?,
    onShow: (UiSnackbarVisuals) -> Unit
) {
    val visuals = when (watchedNotice) {
        is SeasonsWatchedNotice.EpisodeItem -> UiSnackbarVisuals.Close(
            title = stringResource(R.string.episode_watched_title, watchedNotice.episodeNumber),
            message = stringResource(
                R.string.episode_watched_message,
                watchedNotice.watchedCount,
                watchedNotice.totalCount,
                watchedNotice.seasonNumber
            ),
            style = UiSnackbarStyle.Success
        )

        is SeasonsWatchedNotice.EpisodeDetails -> UiSnackbarVisuals.Close(
            title = stringResource(R.string.episode_watched_title, watchedNotice.episodeNumber),
            message = stringResource(
                R.string.episode_watched_message_simple,
                watchedNotice.watchedCount,
                watchedNotice.seasonNumber
            ),
            style = UiSnackbarStyle.Success
        )

        is SeasonsWatchedNotice.Season -> UiSnackbarVisuals.Close(
            title = stringResource(R.string.season_watched_title, watchedNotice.seasonNumber),
            message = stringResource(R.string.season_watched_message, watchedNotice.totalCount),
            style = UiSnackbarStyle.Success
        )

        else -> null
    }

    LaunchedEffect(watchedNotice) {
        visuals?.let { onShow(it) }
    }
}
