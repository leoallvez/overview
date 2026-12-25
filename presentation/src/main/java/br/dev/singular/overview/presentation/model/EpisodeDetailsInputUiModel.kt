package br.dev.singular.overview.presentation.model

import androidx.compose.runtime.Immutable

@Immutable
data class EpisodeDetailsInputUiModel(
    val tvShowId: Long,
    val tvShowTitle: String = "",
    val seasonNumber: Int,
    val episodeNumber: Int,
)
