package br.dev.singular.overview.presentation.ui.utils.mappers.domainToUi

import br.dev.singular.overview.domain.model.Episode
import br.dev.singular.overview.presentation.model.EpisodeUiModel
import br.dev.singular.overview.presentation.ui.utils.mappers.buildPosterURL
import br.dev.singular.overview.presentation.ui.utils.mappers.formatRuntime
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

internal fun Episode.toUi() = EpisodeUiModel(
    title = name,
    duration = formatRuntime(runtime),
    imageURL = buildPosterURL(stillPath),
    number = episodeNumber,
    previewDrawableRes = null,
)

internal fun List<Episode>.toUi(): ImmutableList<EpisodeUiModel> =
    map { it.toUi() }.toImmutableList()
