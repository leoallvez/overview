package br.dev.singular.overview.data.network.source

import br.dev.singular.overview.data.model.EpisodeDetailsDataModel
import br.dev.singular.overview.data.model.EpisodeInputDataModel
import br.dev.singular.overview.data.network.TmdbApiService
import javax.inject.Inject

interface IEpisodeRemoteDataSource {
    suspend fun getEpisodeDetails(
        input: EpisodeInputDataModel
    ): DataResult<EpisodeDetailsDataModel>
}

class EpisodeRemoteDataSource @Inject constructor(
    private val api: TmdbApiService
) : IEpisodeRemoteDataSource {

    override suspend fun getEpisodeDetails(
        input: EpisodeInputDataModel
    ): DataResult<EpisodeDetailsDataModel> = responseToResult(
        api.getEpisodeDetails(input.tvShowId, input.seasonNumber, input.episodeNumber)
    )
}
