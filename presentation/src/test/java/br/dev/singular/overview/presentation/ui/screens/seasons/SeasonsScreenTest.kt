package br.dev.singular.overview.presentation.ui.screens.seasons

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.dev.singular.overview.presentation.R
import br.dev.singular.overview.presentation.createEpisodeMock
import br.dev.singular.overview.presentation.model.SeasonUiModel
import br.dev.singular.overview.presentation.ui.utils.mappers.domainToUi.toUi
import kotlinx.collections.immutable.toImmutableList
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [30])
class SeasonsScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private val context = RuntimeEnvironment.getApplication()

    @Test
    fun `UiSeasonProgress should display mark season when no episodes are watched`() {
        // arrange
        val season = createSeasonUiModel(
            episodeNumbers = listOf(1, 2, 3),
            watchedEpisodes = emptyList()
        )
        var markSeasonClicks = 0

        // act
        rule.setContent {
            UiSeasonProgress(
                visible = true,
                modifier = Modifier,
                season = season,
                onMarkSeason = { markSeasonClicks++ }
            )
        }

        // assert
        val button = rule.onNodeWithText(context.getString(R.string.mark_season))
        button.assertIsDisplayed()
        button.performClick()
        assertEquals(1, markSeasonClicks)
    }

    @Test
    fun `UiSeasonProgress should display mark season when only some episodes are watched`() {
        // arrange
        val season = createSeasonUiModel(
            episodeNumbers = listOf(1, 2, 3),
            watchedEpisodes = listOf(1, 2)
        )

        // act
        rule.setContent {
            UiSeasonProgress(
                visible = true,
                modifier = Modifier,
                season = season,
                onMarkSeason = {}
            )
        }

        // assert
        rule.onNodeWithText(context.getString(R.string.mark_season)).assertIsDisplayed()
        rule.onNodeWithText(context.getString(R.string.unmark_season)).assertDoesNotExist()
    }

    @Test
    fun `UiSeasonProgress should display mark season when episodes list is empty`() {
        // arrange
        val season = createSeasonUiModel(
            episodeNumbers = emptyList(),
            watchedEpisodes = emptyList()
        )

        // act
        rule.setContent {
            UiSeasonProgress(
                visible = true,
                modifier = Modifier,
                season = season,
                onMarkSeason = {}
            )
        }

        // assert
        rule.onNodeWithText(context.getString(R.string.mark_season)).assertIsDisplayed()
        rule.onNodeWithText(context.getString(R.string.unmark_season)).assertDoesNotExist()
    }

    @Test
    fun `UiSeasonProgress should display unmark season when all episodes are watched`() {
        // arrange
        val season = createSeasonUiModel(
            episodeNumbers = listOf(1, 2, 3),
            watchedEpisodes = listOf(1, 2, 3)
        )
        var markSeasonClicks = 0

        // act
        rule.setContent {
            UiSeasonProgress(
                visible = true,
                modifier = Modifier,
                season = season,
                onMarkSeason = { markSeasonClicks++ }
            )
        }

        // assert
        val button = rule.onNodeWithText(context.getString(R.string.unmark_season))
        button.assertIsDisplayed()
        rule.onNodeWithText(context.getString(R.string.mark_season)).assertDoesNotExist()
        button.performClick()
        assertEquals(1, markSeasonClicks)
    }

    private fun createSeasonUiModel(
        episodeNumbers: List<Int>,
        watchedEpisodes: List<Int>
    ) = SeasonUiModel(
        tvShowTitle = "Fleabag",
        numberOfSeasons = 2,
        selectedSeason = 1,
        episodes = episodeNumbers.map { createEpisodeMock(episodeNumber = it).toUi() }
            .toImmutableList(),
        watchedEpisodes = watchedEpisodes.toImmutableList(),
        progressPercentage = if (episodeNumbers.isEmpty()) {
            0f
        } else {
            watchedEpisodes.size.toFloat() / episodeNumbers.size.toFloat()
        },
        isEpisodesLoading = false
    )
}
