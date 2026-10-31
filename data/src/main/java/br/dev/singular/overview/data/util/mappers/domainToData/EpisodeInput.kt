package br.dev.singular.overview.data.util.mappers.domainToData

import br.dev.singular.overview.data.model.EpisodeInputDataModel
import br.dev.singular.overview.domain.model.EpisodeInput

internal fun EpisodeInput.toData() = EpisodeInputDataModel(
    tvShowId = tvShowId,
    seasonNumber = seasonNumber,
    episodeNumber = episodeNumber,
)
