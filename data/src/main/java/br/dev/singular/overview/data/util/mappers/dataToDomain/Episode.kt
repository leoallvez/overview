package br.dev.singular.overview.data.util.mappers.dataToDomain

import br.dev.singular.overview.data.model.EpisodeDataModel
import br.dev.singular.overview.domain.model.Episode

internal fun EpisodeDataModel.toDomain() = Episode(
    id = id,
    name = name,
    episodeNumber = episodeNumber,
    runtime = runtime,
    stillPath = stillPath,
)

internal fun List<EpisodeDataModel>.toDomain() = map { it.toDomain() }
