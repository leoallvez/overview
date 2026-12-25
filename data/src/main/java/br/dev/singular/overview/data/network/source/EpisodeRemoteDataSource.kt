package br.dev.singular.overview.data.network.source

import br.dev.singular.overview.data.model.EpisodeDetailsDataModel
import br.dev.singular.overview.data.network.TmdbApiService
import javax.inject.Inject

interface IEpisodeRemoteDataSource {
    suspend fun getEpisodeDetails(
        tvId: Long,
        seasonNumber: Int,
        episodeNumber: Int
    ): DataResult<EpisodeDetailsDataModel>
}

class EpisodeRemoteDataSource @Inject constructor(
    private val api: TmdbApiService
) : IEpisodeRemoteDataSource {

    override suspend fun getEpisodeDetails(
        tvId: Long,
        seasonNumber: Int,
        episodeNumber: Int
    ): DataResult<EpisodeDetailsDataModel> = responseToResult(
        api.getEpisodeDetails(tvId, seasonNumber, episodeNumber)
    )
}
