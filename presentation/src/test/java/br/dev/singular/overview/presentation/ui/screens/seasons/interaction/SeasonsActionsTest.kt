package br.dev.singular.overview.presentation.ui.screens.seasons.interaction

import br.dev.singular.overview.presentation.NavigationWrapperMock
import br.dev.singular.overview.presentation.tagging.TagManager
import br.dev.singular.overview.presentation.tagging.params.TagCommon
import br.dev.singular.overview.presentation.ui.components.snackbar.UiSnackbarVisuals
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SeasonsActionsTest {

    private val navigation = NavigationWrapperMock()
    private val handledIntents = mutableListOf<SeasonsIntent>()
    private val snackbars = mutableListOf<UiSnackbarVisuals>()
    private val sut = SeasonsActions(
        navigation = navigation,
        handleIntent = { handledIntents.add(it) },
        onShowSnackbar = { snackbars.add(it) }
    )

    @Before
    fun setup() {
        mockkObject(TagManager)
        justRun { TagManager.logClick(any(), any(), any()) }
        justRun { TagManager.logInteraction(any(), any()) }
    }

    @After
    fun tearDown() {
        unmockkObject(TagManager)
    }

    @Test
    fun `onBack should log click and pop the back stack`() {
        // act
        sut.onBack()

        // assert
        verify(exactly = 1) { TagManager.logClick(sut.tagPath, TagCommon.Detail.BACK) }
        assertTrue(navigation.wasPopBackStackCalled)
    }

    @Test
    fun `onLoad should dispatch Load intent`() {
        // act
        sut.onLoad(tvShowId = 67070L)

        // assert
        assertEquals(listOf(SeasonsIntent.Load(67070L)), handledIntents)
    }

    @Test
    fun `onSeasonSelected should dispatch SelectSeason intent`() {
        // act
        sut.onSeasonSelected(seasonNumber = 2)

        // assert
        assertEquals(listOf(SeasonsIntent.SelectSeason(2)), handledIntents)
        verify(exactly = 1) { TagManager.logClick(sut.tagPath, "season-selected") }
    }

    @Test
    fun `onEpisodeSelected should log click and navigate to EpisodeDetails route`() {
        // act
        sut.onEpisodeSelected(tvShowId = 100L, seasonNumber = 1, episodeNumber = 5)

        // assert
        verify(exactly = 1) { TagManager.logClick(sut.tagPath, "episode-selected") }
        assertEquals("episode-details/100/1/5", navigation.activeRoute)
    }

    @Test
    fun `onToggleWatched should dispatch ToggleEpisodeWatched intent`() {
        // act
        sut.onToggleWatched(episodeNumber = 3)

        // assert
        assertEquals(listOf(SeasonsIntent.ToggleEpisodeWatched(3)), handledIntents)
        verify(exactly = 1) { TagManager.logClick(sut.tagPath, "toggle-watched") }
    }

    @Test
    fun `onMarkSeason should dispatch MarkSeasonWatched intent`() {
        // act
        sut.onMarkSeason()

        // assert
        assertEquals(listOf(SeasonsIntent.MarkSeasonWatched), handledIntents)
        verify(exactly = 1) { TagManager.logClick(sut.tagPath, "mark-season-watched") }
    }

    @Test
    fun `onWatched should log interaction, show the snackbar and dismiss the notice`() {
        // arrange
        val visuals: UiSnackbarVisuals = mockk()

        // act
        sut.onWatched(visuals)

        // assert
        verify(exactly = 1) { TagManager.logInteraction(sut.tagPath, "watched") }
        assertEquals(listOf(visuals), snackbars)
        assertEquals(listOf<SeasonsIntent>(SeasonsIntent.DismissWatchedNotice), handledIntents)
    }

    @Test
    fun `onRefresh should dispatch Refresh intent`() {
        // act
        sut.onRefresh()

        // assert
        assertEquals(listOf(SeasonsIntent.Refresh), handledIntents)
        verify(exactly = 1) { TagManager.logClick(sut.tagPath, TagCommon.Detail.REFRESH) }
    }

    @Test
    fun `onLoginConfirm should dispatch DismissLoginAlert intent and navigate to Auth route`() {
        // act
        sut.onLoginConfirm()

        // assert
        assertEquals(listOf(SeasonsIntent.DismissLoginAlert), handledIntents)
        assertEquals("favorites", navigation.activeRoute)
        verify(exactly = 1) { TagManager.logClick(sut.tagPath, "login-required-confirm") }
    }

    @Test
    fun `onLoginDismiss should dispatch DismissLoginAlert intent`() {
        // act
        sut.onLoginDismiss()

        // assert
        assertEquals(listOf(SeasonsIntent.DismissLoginAlert), handledIntents)
        verify(exactly = 1) { TagManager.logClick(sut.tagPath, "login-required-cancel") }
    }
}
