package br.dev.singular.overview.presentation.ui.utils.mappers.uiToDomain

import br.dev.singular.overview.domain.model.EpisodeDetailsInput
import br.dev.singular.overview.presentation.model.EpisodeDetailsInputUiModel

internal fun EpisodeDetailsInputUiModel.toDomain(): EpisodeDetailsInput = EpisodeDetailsInput(
    tvShowId = tvShowId,
    tvShowTitle = tvShowTitle,
    seasonNumber = seasonNumber,
    episodeNumber = episodeNumber,
)
