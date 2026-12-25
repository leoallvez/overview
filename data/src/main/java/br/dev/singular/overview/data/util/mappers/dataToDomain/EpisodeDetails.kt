package br.dev.singular.overview.data.util.mappers.dataToDomain

import br.dev.singular.overview.data.model.EpisodeDetailsDataModel
import br.dev.singular.overview.domain.model.EpisodeDetails

fun EpisodeDetailsDataModel.toDomain(
    tvShowTitle: String,
    seasonNumber: Int,
    episodeNumber: Int
): EpisodeDetails = EpisodeDetails(
    id = id,
    name = name,
    tvShowTitle = tvShowTitle,
    overview = overview,
    airDate = airDate,
    runtime = runtime,
    stillPath = stillPath,
    voteAverage = voteAverage,
    voteCount = voteCount,
    guestStars = guestStars.map { it.toDomain() },
    crew = crew.map { it.toDomain() },
    seasonNumber = seasonNumber,
    episodeNumber = episodeNumber,
)
