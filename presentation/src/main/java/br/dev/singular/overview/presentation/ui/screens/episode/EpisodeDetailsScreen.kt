package br.dev.singular.overview.presentation.ui.screens.episode

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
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
import br.dev.singular.overview.presentation.ui.components.style.UiImageStyle
import br.dev.singular.overview.presentation.ui.screens.common.ErrorScreen
import br.dev.singular.overview.presentation.ui.screens.common.UiStateResult
import br.dev.singular.overview.presentation.ui.screens.episode.interaction.EpisodeDetailsActions
import br.dev.singular.overview.presentation.ui.screens.episode.interaction.rememberEpisodeDetailsActions
import br.dev.singular.overview.presentation.ui.screens.media.MediaLoginAlert
import br.dev.singular.overview.presentation.ui.screens.seasons.SeasonsWatchedEffect
import br.dev.singular.overview.presentation.ui.theme.HighlightColor
import br.dev.singular.overview.presentation.ui.utils.UiScreenPreview
import br.dev.singular.overview.presentation.ui.utils.fakeEpisodeDetails
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Star

@Composable
fun EpisodeDetailsScreen(
    tvShowId: Long,
    seasonNumber: Int,
    episodeNumber: Int,
    uiState: UiState<EpisodeDetailsUiModel?>,
    actions: EpisodeDetailsActions,
    showAds: Boolean = true,
    loginRequired: Boolean = false,
    watchedNotice: SeasonsWatchedNotice? = null,
) {
    LaunchedEffect(tvShowId, seasonNumber, episodeNumber) {
        actions.onLoad(tvShowId, seasonNumber, episodeNumber)
    }

    SeasonsWatchedEffect(
        watchedNotice = watchedNotice,
        onShow = actions::onWatched,
    )

    UiStateResult(
        uiState = uiState,
        tagPath = actions.tagPath,
        onRefresh = actions::onRefresh
    ) { episode ->
        if (episode == null) {
            ErrorScreen(
                tagPath = actions.tagPath,
                onRefresh = actions::onRefresh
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
        MediaLoginAlert(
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

    UiScaffold(
        topBar = {
            UiTopAppBar(
                title = episode.title,
                subtitle = episode.subtitle,
                onBack = actions::onBack,
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_4x)),
            )
        },

    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            UiImage(
                url = episode.stillPath,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
                style = UiImageStyle(
                    errorDrawableRes = R.drawable.error_episode_placeholder,
                    previewDrawableRes = episode.previewDrawableRes ?: R.drawable.sample_episode,
                ),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.spacing_4x))
                    .padding(top = dimensionResource(R.dimen.spacing_4x)),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${episode.duration} · ${episode.airDate} · ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    UiIcon(
                        source = UiIconSource.vector(Lucide.Star),
                        color = HighlightColor,
                        modifier = Modifier.size(dimensionResource(R.dimen.spacing_3x))
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = episode.voteAverage,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = episode.voteCount,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                UiWatchedChip(
                    isWatched = episode.isWatched,
                    onClick = actions::onToggleWatched
                )
            }

            if (episode.overview.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.synopsis),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .padding(horizontal = dimensionResource(R.dimen.spacing_4x))
                        .padding(top = dimensionResource(R.dimen.spacing_6x))
                )
                Text(
                    text = episode.overview,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .padding(horizontal = dimensionResource(R.dimen.spacing_4x))
                        .padding(top = dimensionResource(R.dimen.spacing_2x))
                )
            }

            UiAdsMediumRectangle(
                prodBannerId = R.string.debug_banner,
                isVisible = showAds,
                modifier = Modifier
                    .padding(horizontal = dimensionResource(R.dimen.spacing_4x))
                    .padding(top = dimensionResource(R.dimen.spacing_6x))
            )

            if (episode.guestStars.isNotEmpty()) {
                UiPersonList(
                    title = stringResource(R.string.guest_stars),
                    people = episode.guestStars,
                    contentPadding = PaddingValues(
                        horizontal = dimensionResource(R.dimen.spacing_4x)
                    ),
                    modifier = Modifier
                        .padding(top = dimensionResource(R.dimen.spacing_6x))
                )
            }

            if (episode.crew.isNotEmpty()) {
                UiPersonList(
                    title = stringResource(R.string.crew),
                    people = episode.crew,
                    contentPadding = PaddingValues(
                        horizontal = dimensionResource(R.dimen.spacing_4x)
                    ),
                    modifier = Modifier
                        .padding(top = dimensionResource(R.dimen.spacing_6x))
                )
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_6x)))
        }
    }
}

@UiScreenPreview
@Composable
internal fun EpisodeDetailsScreenPreview() {
    EpisodeDetailsScreen(
        tvShowId = 1L,
        seasonNumber = 1,
        episodeNumber = 6,
        uiState = UiState.Success(fakeEpisodeDetails()),
        actions = rememberEpisodeDetailsActions(),
    )
}

@UiScreenPreview
@Composable
internal fun EpisodeDetailsScreenWatchedPreview() {
    EpisodeDetailsScreen(
        tvShowId = 1L,
        seasonNumber = 1,
        episodeNumber = 6,
        uiState = UiState.Success(fakeEpisodeDetails(isWatched = true)),
        actions = rememberEpisodeDetailsActions(),
    )
}

@UiScreenPreview
@Composable
internal fun EpisodeDetailsScreenLoadingPreview() {
    EpisodeDetailsScreen(
        tvShowId = 1L,
        seasonNumber = 1,
        episodeNumber = 6,
        uiState = UiState.Loading(),
        actions = rememberEpisodeDetailsActions(),
    )
}

@UiScreenPreview
@Composable
internal fun EpisodeDetailsScreenErrorPreview() {
    EpisodeDetailsScreen(
        tvShowId = 1L,
        seasonNumber = 1,
        episodeNumber = 6,
        uiState = UiState.Error(),
        actions = rememberEpisodeDetailsActions(),
    )
}
