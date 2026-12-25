package br.dev.singular.overview.presentation.ui.utils.mappers.domainToUi

import br.dev.singular.overview.domain.model.EpisodeDetails
import br.dev.singular.overview.presentation.model.EpisodeDetailsUiModel

fun EpisodeDetails.toUi(
    isWatched: Boolean,
    hasPrevious: Boolean,
    hasNext: Boolean
): EpisodeDetailsUiModel = EpisodeDetailsUiModel(
    title = name,
    subtitle = "$tvShowTitle · S$seasonNumber · E$episodeNumber",
    overview = overview,
    airDate = airDate, // It could be formatted if needed
    duration = if (runtime > 0) "${runtime}min" else "",
    stillPath = stillPath,
    voteAverage = voteAverage.toString(),
    voteCount = "($voteCount)",
    isWatched = isWatched,
    hasPrevious = hasPrevious,
    hasNext = hasNext,
    guestStars = guestStars.toUi(),
    crew = crew.toUi(),
)
