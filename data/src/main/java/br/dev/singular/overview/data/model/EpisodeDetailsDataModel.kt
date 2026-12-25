package br.dev.singular.overview.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EpisodeDetailsDataModel(
    val id: Long = 0,
    val name: String = "",
    val overview: String = "",
    @SerialName(value = "air_date")
    val airDate: String = "",
    val runtime: Int = 0,
    @SerialName(value = "still_path")
    val stillPath: String = "",
    @SerialName(value = "vote_average")
    val voteAverage: Double = 0.0,
    @SerialName(value = "vote_count")
    val voteCount: Int = 0,
    @SerialName(value = "guest_stars")
    val guestStars: List<PersonDataModel> = emptyList(),
    val crew: List<PersonDataModel> = emptyList(),
)
