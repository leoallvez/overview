package br.dev.singular.overview.presentation.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class CreditsUiModel(
    val crew: ImmutableList<PersonUiModel>,
    val cast: ImmutableList<PersonUiModel>,
    val guests: ImmutableList<PersonUiModel> = persistentListOf(),
)
