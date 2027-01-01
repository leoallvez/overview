package br.dev.singular.overview.presentation.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList

@Immutable
data class EpisodeDetailsUiModel(
    val title: String,
    val subtitle: String,
    val overview: String,
    val airDate: String,
    val duration: String,
    val stillPath: String,
    val voteAverage: String,
    val voteCount: String,
    val isWatched: Boolean,
    val credits: CreditsUiModel,
    val videos: ImmutableList<VideoUiModel>,
    @get:DrawableRes
    val previewDrawableRes: Int? = null,
)
