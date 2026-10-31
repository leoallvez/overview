package br.dev.singular.overview.presentation.ui.screens.media.tvshow

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import br.dev.singular.overview.presentation.R
import br.dev.singular.overview.presentation.UiState
import br.dev.singular.overview.presentation.model.MediaDetailsUiModel
import br.dev.singular.overview.presentation.ui.components.episodes.host.UiEpisodesCardHost
import br.dev.singular.overview.presentation.ui.screens.media.MediaDetailsBody
import br.dev.singular.overview.presentation.ui.screens.media.MediaDetailsToolBar
import br.dev.singular.overview.presentation.ui.screens.media.MediaLoginAlert
import br.dev.singular.overview.presentation.ui.screens.media.MediaUiStateResult
import br.dev.singular.overview.presentation.ui.screens.media.components.UiMediaInfoItem
import br.dev.singular.overview.presentation.ui.screens.media.tvshow.interaction.TvShowDetailsActions
import br.dev.singular.overview.presentation.ui.screens.media.tvshow.interaction.rememberTvShowDetailsActions
import br.dev.singular.overview.presentation.ui.theme.HighlightColor
import br.dev.singular.overview.presentation.ui.utils.UiScreenPreview
import br.dev.singular.overview.presentation.ui.utils.UiSnackbarPreview
import br.dev.singular.overview.presentation.ui.utils.fakeTvShowDetails
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/**
 * The entry point for the TV Show Details screen.
 * It handles the different UI states (Loading, Success, Error) and displays the TV show content.
 *
 * @param tvShowId The unique identifier of the TV show.
 * @param uiState The current state of the UI, providing the [MediaDetailsUiModel.TvShow] on success.
 * @param showAds Whether to show ads in this screen.
 * @param showAiPrediction Whether to show the AI taste prediction card in this screen.
 * @param loginRequired Whether to alert the user that liking a media requires signing in.
 * @param favoriteAdded Whether to notify the user that the media was added to the favorites.
 * @param actions The actions and intents that can be performed on this screen.
 */
@Composable
fun TvShowDetailsScreen(
    tvShowId: Long,
    uiState: UiState<MediaDetailsUiModel.TvShow?>,
    showAds: Boolean = false,
    showAiPrediction: Boolean = true,
    loginRequired: Boolean = false,
    favoriteAdded: Boolean = false,
    actions: TvShowDetailsActions
) {
    MediaUiStateResult(
        id = tvShowId,
        tagPath = actions.tagPath,
        onLoad = actions::onLoad,
        uiState = uiState,
    ) { tvShow ->
        MediaDetailsBody(
            showAds = showAds,
            showAiPrediction = showAiPrediction,
            model = tvShow,
            actions = actions,
            favoriteAdded = favoriteAdded,
            header = {
                MediaDetailsToolBar(
                    model = tvShow.metadata,
                    onBack = actions::onBack,
                    onLike = { actions.onLike(tvShow) }
                )
            },
            infoSlot = {
                UiMediaInfoItem(
                    label = stringResource(R.string.release_date),
                    value = tvShow.metadata.releaseDate
                )
                if (tvShow.runtimePerEpisode.isNotEmpty()) {
                    UiMediaInfoItem(
                        value = stringResource(
                            R.string.runtime_per_episode,
                            tvShow.runtimePerEpisode
                        )
                    )
                }
                UiMediaInfoItem(
                    label = stringResource(R.string.creator),
                    value = tvShow.creators.joinToString(),
                    color = HighlightColor
                )
            },
            extraSlot = {
                item {
                    UiEpisodesCardHost(
                        model = tvShow.episodesSummary,
                        onClick = { actions.onToSeasons(tvShow.metadata.id) },
                        modifier = Modifier
                            .padding(horizontal = dimensionResource(R.dimen.spacing_4x))
                            .padding(bottom = dimensionResource(R.dimen.spacing_2x))
                    )
                }
            }
        )
    }
    if (loginRequired) {
        MediaLoginAlert(
            onConfirm = actions::onLoginConfirm,
            onDismiss = actions::onLoginDismiss
        )
    }
}

@UiScreenPreview
@Composable
internal fun TvShowDetailsScreenPreview() {
    TvShowDetailsScreen(
        tvShowId = 1L,
        showAds = true,
        showAiPrediction = true,
        uiState = UiState.Success(data = fakeTvShowDetails()),
        actions = rememberTvShowDetailsActions()
    )
}

@UiScreenPreview
@Composable
internal fun TvShowDetailsScreenFavoriteAddedPreview() {
    val tvShow = fakeTvShowDetails()

    // Active Interactive mode to see the snackbar
    var favoriteAdded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            favoriteAdded = true
            delay(5_000.milliseconds)
            favoriteAdded = false
            delay(1_000.milliseconds)
        }
    }

    UiSnackbarPreview { hostState ->
        TvShowDetailsScreen(
            tvShowId = 1L,
            uiState = UiState.Success(
                data = tvShow.copy(metadata = tvShow.metadata.copy(isLiked = true))
            ),
            showAiPrediction = true,
            favoriteAdded = favoriteAdded,
            actions = rememberTvShowDetailsActions(onShowSnackbar = hostState::show)
        )
    }
}

@UiScreenPreview
@Composable
internal fun TvShowDetailsScreenLoadingPreview() {
    TvShowDetailsScreen(
        tvShowId = 1L,
        uiState = UiState.Loading(),
        actions = rememberTvShowDetailsActions()
    )
}

@UiScreenPreview
@Composable
internal fun TvShowDetailsScreenErrorPreview() {
    TvShowDetailsScreen(
        tvShowId = 1L,
        uiState = UiState.Error(),
        actions = rememberTvShowDetailsActions()
    )
}
