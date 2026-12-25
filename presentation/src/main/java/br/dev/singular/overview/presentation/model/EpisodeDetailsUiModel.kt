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
    val hasPrevious: Boolean,
    val hasNext: Boolean,
    val guestStars: ImmutableList<PersonUiModel>,
    val crew: ImmutableList<PersonUiModel>,
    @get:DrawableRes
    val previewDrawableRes: Int? = null,
)
