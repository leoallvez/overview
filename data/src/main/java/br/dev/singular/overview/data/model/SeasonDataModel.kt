package br.dev.singular.overview.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SeasonDataModel(
    val id: Long = 0,
    val name: String = "",
    @SerialName(value = "season_number")
    val seasonNumber: Int = 0,
    val episodes: List<EpisodeDataModel> = emptyList(),
)
