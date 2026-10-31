package br.dev.singular.overview.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreditsDataModel(
    val cast: List<PersonDataModel> = emptyList(),
    val crew: List<PersonDataModel> = emptyList(),
    @SerialName("guest_stars")
    val guests: List<PersonDataModel> = emptyList(),
)
