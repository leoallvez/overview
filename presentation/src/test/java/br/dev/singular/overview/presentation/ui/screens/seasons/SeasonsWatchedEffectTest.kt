package br.dev.singular.overview.presentation.ui.screens.seasons

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.dev.singular.overview.presentation.R
import br.dev.singular.overview.presentation.model.SeasonsWatchedNotice
import br.dev.singular.overview.presentation.ui.components.snackbar.UiSnackbarVisuals
import br.dev.singular.overview.presentation.ui.components.snackbar.style.UiSnackbarStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [30])
class SeasonsWatchedEffectTest {

    @get:Rule
    val rule = createComposeRule()

    private val context = RuntimeEnvironment.getApplication()
    private val snackbars = mutableListOf<UiSnackbarVisuals>()

    @Test
    fun `SeasonsWatchedEffect should show episode snackbar when episode item notice is emitted`() {
        // arrange
        val notice = SeasonsWatchedNotice.EpisodeItem(
            episodeNumber = 5,
            watchedCount = 5,
            totalCount = 10,
            seasonNumber = 2
        )

        // act
        rule.setContent {
            SeasonsWatchedEffect(
                watchedNotice = notice,
                onShow = { snackbars.add(it) }
            )
        }
        rule.waitForIdle()

        // assert
        assertEquals(1, snackbars.size)
        val visuals = snackbars.first()
        assertTrue(visuals is UiSnackbarVisuals.Close)
        assertEquals(context.getString(R.string.episode_watched_title, 5), visuals.title)
        assertEquals(context.getString(R.string.episode_watched_message, 5, 10, 2), visuals.message)
        assertEquals(UiSnackbarStyle.Success, visuals.style)
        assertEquals(UiSnackbarStyle.Success.defaultIcon, visuals.icon)
    }

    @Test
    fun `SeasonsWatchedEffect should show episode snackbar with simple message when episode details notice is emitted`() {
        // arrange
        val notice = SeasonsWatchedNotice.EpisodeDetails(
            episodeNumber = 5,
            watchedCount = 5,
            seasonNumber = 2
        )

        // act
        rule.setContent {
            SeasonsWatchedEffect(
                watchedNotice = notice,
                onShow = { snackbars.add(it) }
            )
        }
        rule.waitForIdle()

        // assert
        assertEquals(1, snackbars.size)
        val visuals = snackbars.first()
        assertTrue(visuals is UiSnackbarVisuals.Close)
        assertEquals(context.getString(R.string.episode_watched_title, 5), visuals.title)
        assertEquals(
            context.getString(R.string.episode_watched_message_simple, 5, 2),
            visuals.message
        )
        assertEquals(UiSnackbarStyle.Success, visuals.style)
        assertEquals(UiSnackbarStyle.Success.defaultIcon, visuals.icon)
    }

    @Test
    fun `SeasonsWatchedEffect should show season snackbar when season notice is emitted`() {
        // arrange
        val notice = SeasonsWatchedNotice.Season(
            seasonNumber = 2,
            totalCount = 10
        )

        // act
        rule.setContent {
            SeasonsWatchedEffect(
                watchedNotice = notice,
                onShow = { snackbars.add(it) }
            )
        }
        rule.waitForIdle()

        // assert
        assertEquals(1, snackbars.size)
        val visuals = snackbars.first()
        assertTrue(visuals is UiSnackbarVisuals.Close)
        assertEquals(context.getString(R.string.season_watched_title, 2), visuals.title)
        assertEquals(context.getString(R.string.season_watched_message, 10), visuals.message)
        assertEquals(UiSnackbarStyle.Success, visuals.style)
        assertEquals(UiSnackbarStyle.Success.defaultIcon, visuals.icon)
    }

    @Test
    fun `SeasonsWatchedEffect should not show any snackbar when notice is null`() {
        // act
        rule.setContent {
            SeasonsWatchedEffect(
                watchedNotice = null,
                onShow = { snackbars.add(it) }
            )
        }
        rule.waitForIdle()

        // assert
        assertTrue(snackbars.isEmpty())
    }
}
