package br.dev.singular.overview.data.util.mappers.dataToDomain

import br.dev.singular.overview.data.model.EpisodeDetailsDataModel
import br.dev.singular.overview.domain.model.EpisodeDetails

fun EpisodeDetailsDataModel.toDomain(
    tvShowTitle: String
) = EpisodeDetails(
    id = id,
    episodeName = name,
    tvShowTitle = tvShowTitle,
    overview = overview,
    airDate = airDate,
    runtime = runtime,
    stillPath = stillPath,
    voteAverage = voteAverage,
    voteCount = voteCount,
    credits = credits.toDomain(),
    videos = videos.results.toDomain(),
    seasonNumber = seasonNumber,
    episodeNumber = episodeNumber,
)
