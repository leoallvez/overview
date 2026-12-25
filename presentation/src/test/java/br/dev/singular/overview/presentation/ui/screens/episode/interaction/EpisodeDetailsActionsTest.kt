package br.dev.singular.overview.presentation.ui.screens.episode.interaction

import br.dev.singular.overview.presentation.model.EpisodeDetailsInputUiModel
import br.dev.singular.overview.presentation.ui.components.snackbar.UiSnackbarVisuals
import br.dev.singular.overview.presentation.ui.navigation.Destination
import br.dev.singular.overview.presentation.ui.navigation.INavigationWrapper
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test

class EpisodeDetailsActionsTest {

    private val navigation: INavigationWrapper = mockk(relaxed = true)
    private val handleIntent: (EpisodeDetailsIntent) -> Unit = mockk(relaxed = true)
    private val onShowSnackbar: (UiSnackbarVisuals) -> Unit = mockk(relaxed = true)
    private val actions = EpisodeDetailsActions(
        navigation = navigation,
        handleIntent = handleIntent,
        onShowSnackbar = onShowSnackbar
    )

    @Test
    fun `onLoad sends Load intent`() {
        val input = EpisodeDetailsInputUiModel(1L, "", 1, 1)
        actions.onLoad(input)
        verify { handleIntent(EpisodeDetailsIntent.Load(input)) }
    }

    @Test
    fun `onBack calls popBackStack`() {
        actions.onBack()
        verify { navigation.popBackStack() }
    }

    @Test
    fun `onToggleWatched sends ToggleWatched intent`() {
        actions.onToggleWatched()
        verify { handleIntent(EpisodeDetailsIntent.ToggleWatched) }
    }

    @Test
    fun `onNextEpisode sends NextEpisode intent`() {
        actions.onNextEpisode()
        verify { handleIntent(EpisodeDetailsIntent.NextEpisode) }
    }

    @Test
    fun `onPreviousEpisode sends PreviousEpisode intent`() {
        actions.onPreviousEpisode()
        verify { handleIntent(EpisodeDetailsIntent.PreviousEpisode) }
    }

    @Test
    fun `onLoginConfirm sends DismissLoginAlert intent and navigates to favorites`() {
        actions.onLoginConfirm()
        verify { handleIntent(EpisodeDetailsIntent.DismissLoginAlert) }
        verify { navigation.navigate(Destination.Favorites.route) }
    }

    @Test
    fun `onLoginDismiss sends DismissLoginAlert intent`() {
        actions.onLoginDismiss()
        verify { handleIntent(EpisodeDetailsIntent.DismissLoginAlert) }
    }

    @Test
    fun `onWatched calls onShowSnackbar and sends DismissWatchedNotice intent`() {
        val visuals: UiSnackbarVisuals = mockk()
        actions.onWatched(visuals)
        verify { onShowSnackbar(visuals) }
        verify { handleIntent(EpisodeDetailsIntent.DismissWatchedNotice) }
    }

    @Test
    fun `onRefresh sends Refresh intent`() {
        actions.onRefresh()
        verify { handleIntent(EpisodeDetailsIntent.Refresh) }
    }
}
