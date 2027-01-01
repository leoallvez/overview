package br.dev.singular.overview.presentation.model

import androidx.compose.runtime.Immutable

@Immutable
data class EpisodeInputUiModel(
    val tvShowId: Long,
    val seasonNumber: Int,
    val episodeNumber: Int,
)
