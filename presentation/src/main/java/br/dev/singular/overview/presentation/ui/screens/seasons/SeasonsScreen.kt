package br.dev.singular.overview.presentation.ui.screens.seasons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import br.dev.singular.overview.presentation.R
import br.dev.singular.overview.presentation.UiState
import br.dev.singular.overview.presentation.model.SeasonUiModel
import br.dev.singular.overview.presentation.model.SeasonsWatchedNotice
import br.dev.singular.overview.presentation.ui.components.UiAnimatedVisibility
import br.dev.singular.overview.presentation.ui.components.UiChip
import br.dev.singular.overview.presentation.ui.components.UiDivider
import br.dev.singular.overview.presentation.ui.components.UiScaffold
import br.dev.singular.overview.presentation.ui.components.episodes.item.UiEpisodeItem
import br.dev.singular.overview.presentation.ui.components.episodes.item.UiEpisodeItemSkeleton
import br.dev.singular.overview.presentation.ui.components.navigation.UiTopAppBar
import br.dev.singular.overview.presentation.ui.components.progress.UiProgressBar
import br.dev.singular.overview.presentation.ui.components.text.UiText
import br.dev.singular.overview.presentation.ui.screens.common.ErrorScreen
import br.dev.singular.overview.presentation.ui.screens.common.UiStateResult
import br.dev.singular.overview.presentation.ui.screens.seasons.interaction.SeasonsActions
import br.dev.singular.overview.presentation.ui.screens.seasons.interaction.rememberSeasonsActions
import br.dev.singular.overview.presentation.ui.theme.HighlightColor
import br.dev.singular.overview.presentation.ui.theme.SubtitleTextColor
import br.dev.singular.overview.presentation.ui.utils.UiScreenPreview
import br.dev.singular.overview.presentation.ui.utils.UiSnackbarPreview
import br.dev.singular.overview.presentation.ui.utils.fakeSeasonsScreenUiModel
import br.dev.singular.overview.presentation.ui.utils.rememberCollapseScrollConnection
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/**
 * The entry point for the Seasons screen.
 * It displays the seasons and episodes of a TV show, allowing users to track watched progress.
 *
 * @param tvShowId The unique identifier of the TV show.
 * @param uiState The current state of the UI, providing the [SeasonUiModel] on success.
 * @param loginRequired Whether to alert the user that marking watched episodes requires signing in.
 * @param watchedNotice The pending watched snackbar notification, or null when idle.
 * @param actions The actions and intents that can be performed on this screen.
 */
@Composable
fun SeasonsScreen(
    tvShowId: Long,
    uiState: UiState<SeasonUiModel?>,
    loginRequired: Boolean = false,
    watchedNotice: SeasonsWatchedNotice? = null,
    actions: SeasonsActions,
) {
    LaunchedEffect(tvShowId) {
        actions.onLoad(tvShowId)
    }

    UiStateResult(
        uiState = uiState,
        tagPath = actions.tagPath,
        onRefresh = actions::onRefresh,
        loadingContent = {
            SeasonsSkeletonScreen(tagPath = actions.tagPath)
        }
    ) { season ->
        if (season == null) {
            ErrorScreen(tagPath = actions.tagPath, onRefresh = actions::onRefresh)
        } else {
            SeasonsContent(
                tvShowId = tvShowId,
                season = season,
                watchedNotice = watchedNotice,
                actions = actions
            )
        }
    }

    if (loginRequired) {
        SeasonsLoginAlert(
            onConfirm = actions::onLoginConfirm,
            onDismiss = actions::onLoginDismiss
        )
    }
}

/**
 * Displays the loaded content of the Seasons screen, including the season selector, progress bar,
 * episode list and watched snackbar feedback.
 *
 * @param season The loaded [SeasonUiModel] for the selected season.
 * @param watchedNotice The pending watched snackbar notification, or null when idle.
 * @param actions The actions and intents that can be performed on this screen.
 */
@Composable
internal fun SeasonsContent(
    tvShowId: Long = 0L,
    season: SeasonUiModel,
    watchedNotice: SeasonsWatchedNotice? = null,
    actions: SeasonsActions
) {
    var isCollapsed by rememberSaveable { mutableStateOf(false) }

    val nestedScrollConnection = rememberCollapseScrollConnection {
        isCollapsed = it
    }

    val listState = rememberLazyListState()

    SeasonsWatchedEffect(
        watchedNotice = watchedNotice,
        onShow = actions::onWatched
    )

    LaunchedEffect(season.selectedSeason) {
        listState.scrollToItem(0)
    }

    UiScaffold(
        padding = PaddingValues(),
        modifier = Modifier.nestedScroll(nestedScrollConnection),
        topBar = {
            UiTopAppBar(
                title = season.tvShowTitle,
                subtitle = stringResource(R.string.episodes_title),
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_4x)),
                onBack = actions::onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            UiSeasonSelector(
                numberOfSeasons = season.numberOfSeasons,
                selectedSeason = season.selectedSeason,
            ) { seasonNumber ->
                actions.onSeasonSelected(seasonNumber)
            }
            UiSeasonProgress(
                season = season,
                visible = !isCollapsed,
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_4x)),
                onMarkSeason = actions::onMarkSeason
            )
            UiDivider(visible = isCollapsed)
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = dimensionResource(R.dimen.spacing_4x)),
                contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.spacing_20x))
            ) {
                if (season.isEpisodesLoading) {
                    items(20) {
                        UiEpisodeItemSkeleton(
                            modifier = Modifier
                                .padding(vertical = dimensionResource(R.dimen.spacing_1x))
                        )
                    }
                } else {
                    items(
                        items = season.episodes,
                        key = { it.number }
                    ) { episode ->
                        UiEpisodeItem(
                            model = episode,
                            isWatched = season.watchedEpisodes.contains(episode.number),
                            modifier = Modifier.padding(vertical = dimensionResource(R.dimen.spacing_1x)),
                            onClick = {
                                actions.onEpisodeSelected(
                                    tvShowId = tvShowId,
                                    seasonNumber = season.selectedSeason,
                                    episodeNumber = episode.number
                                )
                            },
                            onToggleWatched = {
                                actions.onToggleWatched(episodeNumber = episode.number)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun UiSeasonSelector(
    numberOfSeasons: Int,
    selectedSeason: Int,
    onClick: (seasonNumber: Int) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.spacing_2x)),
        contentPadding = PaddingValues(start = dimensionResource(R.dimen.spacing_4x)),
        horizontalArrangement = Arrangement
            .spacedBy(dimensionResource(R.dimen.spacing_2x))
    ) {
        items(
            count = numberOfSeasons,
            key = { index -> index }
        ) { index ->
            val seasonNumber = index + 1
            UiChip(
                text = stringResource(R.string.season_number, seasonNumber),
                activated = selectedSeason == seasonNumber,
                onClick = { onClick.invoke(seasonNumber) }
            )
        }
    }
}

@Composable
internal fun UiSeasonProgress(
    visible: Boolean,
    modifier: Modifier,
    season: SeasonUiModel,
    onMarkSeason: () -> Unit
) {
    UiAnimatedVisibility(visible = visible) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(bottom = dimensionResource(R.dimen.spacing_2x))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                UiText(
                    text = stringResource(
                        R.string.season_progress,
                        season.watchedEpisodes.size,
                        season.episodes.size
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SubtitleTextColor
                )
                TextButton(
                    onClick = onMarkSeason,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    UiText(
                        text = stringResource(
                            if (season.isAllWatched) {
                                R.string.unmark_season
                            } else {
                                R.string.mark_season
                            }
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        color = HighlightColor,
                        isBold = true
                    )
                }
            }

            UiProgressBar(
                progress = season.progressPercentage,
                heightRes = R.dimen.spacing_1x
            )
        }
    }
}

@UiScreenPreview
@Composable
internal fun SeasonsScreenPreview() {
    SeasonsScreen(
        tvShowId = 1L,
        uiState = UiState.Success(fakeSeasonsScreenUiModel()),
        actions = rememberSeasonsActions()
    )
}

@UiScreenPreview
@Composable
internal fun SeasonsScreenLoadingSeasonsPreview() {
    SeasonsScreen(
        tvShowId = 1L,
        uiState = UiState.Success(fakeSeasonsScreenUiModel(isEpisodesLoading = true)),
        actions = rememberSeasonsActions()
    )
}

@UiScreenPreview
@Composable
internal fun SeasonsScreenAllWatchedPreview() {
    SeasonsScreen(
        tvShowId = 1L,
        uiState = UiState.Success(fakeSeasonsScreenUiModel(isAllWatched = true)),
        actions = rememberSeasonsActions()
    )
}

@UiScreenPreview
@Composable
internal fun SeasonsScreenEpisodeWatchedPreview() {
    var watchedNotice by remember { mutableStateOf<SeasonsWatchedNotice?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            watchedNotice = SeasonsWatchedNotice.EpisodeItem(
                episodeNumber = 5,
                watchedCount = 5,
                totalCount = 50,
                seasonNumber = 1
            )
            delay(5_000.milliseconds)
            watchedNotice = null
            delay(1_000.milliseconds)
        }
    }

    UiSnackbarPreview { hostState ->
        SeasonsScreen(
            tvShowId = 1L,
            uiState = UiState.Success(fakeSeasonsScreenUiModel()),
            watchedNotice = watchedNotice,
            actions = rememberSeasonsActions(onShowSnackbar = hostState::show)
        )
    }
}

@UiScreenPreview
@Composable
internal fun SeasonsScreenSeasonWatchedPreview() {
    var watchedNotice by remember { mutableStateOf<SeasonsWatchedNotice?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            watchedNotice = SeasonsWatchedNotice.Season(
                seasonNumber = 1,
                totalCount = 50
            )
            delay(5_000.milliseconds)
            watchedNotice = null
            delay(1_000.milliseconds)
        }
    }

    UiSnackbarPreview { hostState ->
        SeasonsScreen(
            tvShowId = 1L,
            uiState = UiState.Success(fakeSeasonsScreenUiModel(isAllWatched = true)),
            watchedNotice = watchedNotice,
            actions = rememberSeasonsActions(onShowSnackbar = hostState::show)
        )
    }
}
