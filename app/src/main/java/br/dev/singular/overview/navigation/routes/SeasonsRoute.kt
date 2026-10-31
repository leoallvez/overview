package br.dev.singular.overview.navigation.routes

import androidx.compose.runtime.collectAsState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import br.dev.singular.overview.navigation.NavArg
import br.dev.singular.overview.presentation.ui.components.snackbar.UiSnackbarHostState
import br.dev.singular.overview.presentation.ui.navigation.AnimationDurations
import br.dev.singular.overview.presentation.ui.navigation.Destination
import br.dev.singular.overview.presentation.ui.navigation.INavigationWrapper
import br.dev.singular.overview.presentation.ui.navigation.getApiId
import br.dev.singular.overview.presentation.ui.navigation.rightExitTransition
import br.dev.singular.overview.presentation.ui.screens.seasons.SeasonsScreen
import br.dev.singular.overview.presentation.ui.screens.seasons.SeasonsViewModel
import br.dev.singular.overview.presentation.ui.screens.seasons.interaction.rememberSeasonsActions

fun NavGraphBuilder.seasonsRoute(
    navigation: INavigationWrapper,
    snackbarHostState: UiSnackbarHostState
) {
    composable(
        route = Destination.Seasons.route,
        arguments = listOf(NavArg.ID),
        exitTransition = { rightExitTransition(duration = AnimationDurations.SMALL) }
    ) { navBackStackEntry ->
        val viewModel = hiltViewModel<SeasonsViewModel>()

        SeasonsScreen(
            tvShowId = navBackStackEntry.getApiId(),
            uiState = viewModel.uiState.collectAsState().value,
            loginRequired = viewModel.loginRequired.collectAsState().value,
            watchedNotice = viewModel.watchedNotice.collectAsState().value,
            actions = rememberSeasonsActions(
                navigation = navigation,
                handleIntent = viewModel::handleIntent,
                onShowSnackbar = snackbarHostState::show
            )
        )
    }
}
