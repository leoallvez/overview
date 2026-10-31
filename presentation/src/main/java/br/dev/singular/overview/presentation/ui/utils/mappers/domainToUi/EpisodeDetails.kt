package br.dev.singular.overview.presentation.ui.utils.mappers.domainToUi

import br.dev.singular.overview.domain.model.EpisodeDetails
import br.dev.singular.overview.domain.model.WatchedTvShow
import br.dev.singular.overview.presentation.model.EpisodeDetailsUiModel
import br.dev.singular.overview.presentation.model.EpisodeInputUiModel
import br.dev.singular.overview.presentation.ui.utils.DateHelper
import br.dev.singular.overview.presentation.ui.utils.mappers.buildImageFullURL
import br.dev.singular.overview.presentation.ui.utils.mappers.formatRuntime
import br.dev.singular.overview.presentation.ui.utils.mappers.formatVoteAverage
import br.dev.singular.overview.presentation.ui.utils.mappers.uiToDomain.toDomain

fun EpisodeDetails.toUi(
    isWatched: Boolean,
): EpisodeDetailsUiModel = EpisodeDetailsUiModel(
    title = episodeName,
    subtitle = "S$seasonNumber · E$episodeNumber",
    overview = overview,
    airDate = DateHelper(airDate).formattedDate(),
    duration = formatRuntime(runtime),
    stillPath = buildImageFullURL(stillPath),
    voteAverage = formatVoteAverage(voteAverage),
    voteCount = "($voteCount)",
    isWatched = isWatched,
    credits = credits.toUi(),
    videos = videos.toUi(),
)

fun EpisodeDetails.toUi(
    watchedTvShow: WatchedTvShow?,
    input: EpisodeInputUiModel,
): EpisodeDetailsUiModel = toUi(
    isWatched = watchedTvShow.isEpisodeWatched(input),
)

fun WatchedTvShow?.isEpisodeWatched(input: EpisodeInputUiModel): Boolean =
    this?.isEpisodeWatched(input.toDomain()) == true
