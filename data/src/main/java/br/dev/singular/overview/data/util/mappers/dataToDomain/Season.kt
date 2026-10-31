package br.dev.singular.overview.data.util.mappers.dataToDomain

import br.dev.singular.overview.data.model.SeasonDataModel
import br.dev.singular.overview.domain.model.Season

internal fun SeasonDataModel.toDomain(
    tvShowTitle: String = "",
    numberOfSeasons: Int = 0,
) = Season(
    id = id,
    tvShowTitle = tvShowTitle,
    numberOfSeasons = numberOfSeasons,
    name = name,
    seasonNumber = seasonNumber,
    episodes = episodes.toDomain(),
)
