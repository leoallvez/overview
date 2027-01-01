package br.dev.singular.overview.presentation.ui.screens.episode

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import br.dev.singular.overview.presentation.R
import br.dev.singular.overview.presentation.UiState
import br.dev.singular.overview.presentation.model.EpisodeDetailsUiModel
import br.dev.singular.overview.presentation.model.SeasonsWatchedNotice
import br.dev.singular.overview.presentation.ui.components.UiAdsMediumRectangle
import br.dev.singular.overview.presentation.ui.components.UiImage
import br.dev.singular.overview.presentation.ui.components.UiScaffold
import br.dev.singular.overview.presentation.ui.components.episodes.chip.UiWatchedChip
import br.dev.singular.overview.presentation.ui.components.icon.UiIcon
import br.dev.singular.overview.presentation.ui.components.icon.style.UiIconSource
import br.dev.singular.overview.presentation.ui.components.navigation.UiTopAppBar
import br.dev.singular.overview.presentation.ui.components.person.UiPersonList
import br.dev.singular.overview.presentation.ui.components.shimmer.UiShimmerProvider
import br.dev.singular.overview.presentation.ui.components.style.UiImageStyle
import br.dev.singular.overview.presentation.ui.components.text.UiParagraph
import br.dev.singular.overview.presentation.ui.components.text.UiText
import br.dev.singular.overview.presentation.ui.components.text.UiTitle
import br.dev.singular.overview.presentation.ui.components.video.UiVideoList
import br.dev.singular.overview.presentation.ui.screens.common.ErrorScreen
import br.dev.singular.overview.presentation.ui.screens.common.UiStateResult
import br.dev.singular.overview.presentation.ui.screens.episode.interaction.EpisodeDetailsActions
import br.dev.singular.overview.presentation.ui.screens.episode.interaction.rememberEpisodeDetailsActions
import br.dev.singular.overview.presentation.ui.screens.seasons.SeasonsWatchedEffect
import br.dev.singular.overview.presentation.ui.theme.Background
import br.dev.singular.overview.presentation.ui.theme.HighlightColor
import br.dev.singular.overview.presentation.ui.utils.UiScreenPreview
import br.dev.singular.overview.presentation.ui.utils.fakeEpisodeDetails
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Star

@Composable
fun EpisodeDetailsScreen(
    uiState: UiState<EpisodeDetailsUiModel?>,
    actions: EpisodeDetailsActions,
    showAds: Boolean = true,
    loginRequired: Boolean = false,
    watchedNotice: SeasonsWatchedNotice? = null,
) {
    LaunchedEffect(Unit) {
        actions.onLoad()
    }

    SeasonsWatchedEffect(
        watchedNotice = watchedNotice,
        onShow = actions::onWatched,
    )

    UiStateResult(
        uiState = uiState,
        tagPath = actions.tagPath,
        onRefresh = actions::onRefresh,
        loadingContent = {
            EpisodeDetailsSkeletonScreen(
                tagPath = actions.tagPath,
            )
        },
    ) { episode ->
        if (episode == null) {
            ErrorScreen(
                tagPath = actions.tagPath,
                onRefresh = actions::onRefresh,
            )
        } else {
            EpisodeDetailsContent(
                episode = episode,
                showAds = showAds,
                actions = actions,
            )
        }
    }

    if (loginRequired) {
        EpisodeDetailsLoginAlert(
            onConfirm = actions::onLoginConfirm,
            onDismiss = actions::onLoginDismiss,
        )
    }
}

@Composable
private fun EpisodeDetailsContent(
    episode: EpisodeDetailsUiModel,
    showAds: Boolean,
    actions: EpisodeDetailsActions,
) {
    val horizontalPadding = dimensionResource(R.dimen.spacing_4x)
    UiScaffold(
        padding = PaddingValues(),
        topBar = {
            UiTopAppBar(
                title = episode.title,
                subtitle = episode.subtitle,
                modifier = Modifier.padding(horizontal = horizontalPadding),
                onBack = actions::onBack,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .padding(padding),
            verticalArrangement = Arrangement
                .spacedBy(dimensionResource(R.dimen.spacing_2x)),
        ) {
            item {
                UiImage(
                    url = episode.stillPath,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
                    style = UiImageStyle(
                        errorDrawableRes = R.drawable.error_episode_placeholder,
                        previewDrawableRes = episode.previewDrawableRes,
                    ),
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement
                            .spacedBy(dimensionResource(R.dimen.spacing_1x)),
                        modifier = Modifier
                            .semantics(mergeDescendants = true) {},
                    ) {
                        UiText(
                            text = if (episode.duration.isNotBlank()) {
                                stringResource(
                                    R.string.episode_info_format,
                                    episode.duration,
                                    episode.airDate,
                                )
                            } else {
                                episode.airDate
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        UiIcon(
                            source = UiIconSource.vector(Lucide.Star),
                            color = HighlightColor,
                            modifier = Modifier.size(dimensionResource(R.dimen.spacing_3x)),
                        )
                        UiText(
                            text = episode.voteAverage,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        UiText(
                            text = episode.voteCount,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    UiWatchedChip(
                        isWatched = episode.isWatched,
                        onClick = actions::onToggleWatched,
                    )
                }
            }

            if (episode.overview.isNotEmpty()) {
                item {
                    Synopsis(
                        synopsis = episode.overview,
                        modifier = Modifier.padding(horizontal = horizontalPadding),
                    )
                }
            }

            if (showAds) {
                item {
                    UiAdsMediumRectangle(
                        prodBannerId = R.string.episode_details_banner,
                        modifier = Modifier.padding(horizontal = horizontalPadding),
                        isVisible = true,
                    )
                }
            }

            if (episode.videos.isNotEmpty()) {
                item {
                    UiVideoList(
                        videos = episode.videos,
                        onClick = actions::onToVideoPlayer,
                        contentPadding = PaddingValues(horizontal = horizontalPadding),
                    )
                }
            }

            if (episode.credits.cast.isNotEmpty()) {
                item {
                    UiPersonList(
                        title = stringResource(R.string.cast),
                        people = episode.credits.cast,
                        contentPadding = PaddingValues(horizontal = horizontalPadding),
                        onClick = actions::onToPersonDetails
                    )
                }
            }

            if (episode.credits.guests.isNotEmpty()) {
                item {
                    UiPersonList(
                        title = stringResource(R.string.guest_stars),
                        people = episode.credits.guests,
                        contentPadding = PaddingValues(horizontal = horizontalPadding),
                        onClick = actions::onToPersonDetails
                    )
                }
            }

            if (episode.credits.crew.isNotEmpty()) {
                item {
                    UiPersonList(
                        title = stringResource(R.string.crew),
                        people = episode.credits.crew,
                        contentPadding = PaddingValues(horizontal = horizontalPadding),
                        onClick = actions::onToPersonDetails
                    )
                }
            }
        }
    }
}

@Composable
private fun Synopsis(
    synopsis: String,
    modifier: Modifier,
) {
    if (synopsis.isNotEmpty()) {
        Column(
            modifier = modifier
        ) {
            UiTitle(text = stringResource(R.string.synopsis))
            UiParagraph(text = synopsis)
        }
    }
}

@UiScreenPreview
@Composable
internal fun EpisodeDetailsScreenPreview() {
    EpisodeDetailsScreenBasePreview(
        uiState = UiState.Success(fakeEpisodeDetails()),
    )
}

@UiScreenPreview
@Composable
internal fun EpisodeDetailsScreenWatchedPreview() {
    EpisodeDetailsScreenBasePreview(
        uiState = UiState.Success(fakeEpisodeDetails(isWatched = true)),
    )
}

@UiScreenPreview
@Composable
internal fun EpisodeDetailsScreenLoadingPreview() {
    UiShimmerProvider {
        EpisodeDetailsScreenBasePreview(
            uiState = UiState.Loading(),
        )
    }
}

@UiScreenPreview
@Composable
internal fun EpisodeDetailsScreenErrorPreview() {
    EpisodeDetailsScreenBasePreview(
        uiState = UiState.Error(),
    )
}

@UiScreenPreview
@Composable
internal fun EpisodeDetailsScreenLoginRequiredPreview() {
    EpisodeDetailsScreenBasePreview(
        uiState = UiState.Success(fakeEpisodeDetails()),
        loginRequired = true,
    )
}

@Composable
private fun EpisodeDetailsScreenBasePreview(
    uiState: UiState<EpisodeDetailsUiModel?>,
    loginRequired: Boolean = false,
) {
    EpisodeDetailsScreen(
        uiState = uiState,
        loginRequired = loginRequired,
        actions = rememberEpisodeDetailsActions(),
    )
}
