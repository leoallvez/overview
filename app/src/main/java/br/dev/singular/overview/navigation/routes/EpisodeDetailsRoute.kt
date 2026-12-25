package br.dev.singular.overview.navigation.routes

import androidx.compose.runtime.collectAsState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import br.dev.singular.overview.navigation.FeatureFlags
import br.dev.singular.overview.navigation.NavArg
import br.dev.singular.overview.presentation.ui.components.snackbar.UiSnackbarHostState
import br.dev.singular.overview.presentation.ui.navigation.AnimationDurations
import br.dev.singular.overview.presentation.ui.navigation.Destination
import br.dev.singular.overview.presentation.ui.navigation.INavigationWrapper
import br.dev.singular.overview.presentation.ui.navigation.getApiId
import br.dev.singular.overview.presentation.ui.navigation.getInt
import br.dev.singular.overview.presentation.ui.navigation.rightExitTransition
import br.dev.singular.overview.presentation.ui.screens.episode.EpisodeDetailsScreen
import br.dev.singular.overview.presentation.ui.screens.episode.EpisodeDetailsViewModel
import br.dev.singular.overview.presentation.ui.screens.episode.interaction.rememberEpisodeDetailsActions

fun NavGraphBuilder.episodeDetailsRoute(
    navigation: INavigationWrapper,
    flags: FeatureFlags,
    snackbarHostState: UiSnackbarHostState
) {
    composable(
        route = Destination.EpisodeDetails.route,
        arguments = listOf(NavArg.ID, NavArg.SEASON_NUMBER, NavArg.EPISODE_NUMBER),
        exitTransition = { rightExitTransition(duration = AnimationDurations.SMALL) }
    ) { nav ->

        val viewModel = hiltViewModel<EpisodeDetailsViewModel>()

        EpisodeDetailsScreen(
            tvShowId = nav.getApiId(),
            seasonNumber = nav.getInt(key = Destination.SEASON_NUMBER_PARAM),
            episodeNumber = nav.getInt(key = Destination.EPISODE_NUMBER_PARAM),
            showAds = flags.showAds,
            uiState = viewModel.uiState.collectAsState().value,
            loginRequired = viewModel.loginRequired.collectAsState().value,
            watchedNotice = viewModel.watchedNotice.collectAsState().value,
            actions = rememberEpisodeDetailsActions(
                navigation = navigation,
                handleIntent = viewModel::handleIntent,
                onShowSnackbar = snackbarHostState::show
            )
        )
    }
}
