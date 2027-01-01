package br.dev.singular.overview.presentation.ui.utils.mappers.uiToDomain

import br.dev.singular.overview.domain.model.EpisodeInput
import br.dev.singular.overview.presentation.model.EpisodeInputUiModel

internal fun EpisodeInputUiModel.toDomain() = EpisodeInput(
    tvShowId = tvShowId,
    seasonNumber = seasonNumber,
    episodeNumber = episodeNumber,
)
