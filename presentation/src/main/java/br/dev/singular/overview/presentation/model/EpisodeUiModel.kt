package br.dev.singular.overview.presentation.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable

@Immutable
data class EpisodeUiModel(
    val title: String,
    val duration: String,
    val imageURL: String,
    val number: Int,
    @get:DrawableRes
    val previewDrawableRes: Int?,
)
