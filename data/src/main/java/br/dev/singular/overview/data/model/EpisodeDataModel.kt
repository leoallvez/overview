package br.dev.singular.overview.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EpisodeDataModel(
    val id: Long = 0,
    val name: String = "",
    @SerialName(value = "episode_number")
    val episodeNumber: Int = 0,
    val runtime: Int = 0,
    @SerialName(value = "still_path")
    val stillPath: String = "",
)
