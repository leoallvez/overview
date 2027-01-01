package br.dev.singular.overview.data.model

import br.dev.singular.overview.data.network.response.ListResponse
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
    @SerialName(value = "season_number")
    val seasonNumber: Int = 0,
    @SerialName(value = "episode_number")
    val episodeNumber: Int = 0,
    val credits: CreditsDataModel = CreditsDataModel(),
    val videos: ListResponse<VideoDataModel> = ListResponse(),
)
