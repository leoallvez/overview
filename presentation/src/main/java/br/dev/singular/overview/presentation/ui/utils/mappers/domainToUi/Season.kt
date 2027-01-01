package br.dev.singular.overview.presentation.ui.utils.mappers.domainToUi

import br.dev.singular.overview.domain.model.Season
import br.dev.singular.overview.presentation.model.SeasonUiModel
import kotlinx.collections.immutable.persistentListOf

internal fun Season.toUi() = SeasonUiModel(
    tvShowTitle = tvShowTitle,
    numberOfSeasons = numberOfSeasons,
    selectedSeason = seasonNumber,
    episodes = episodes.toUi(),
    watchedEpisodes = persistentListOf(),
    progressPercentage = 0f,
    isEpisodesLoading = false,
)
