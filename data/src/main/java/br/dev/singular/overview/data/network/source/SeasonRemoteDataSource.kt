package br.dev.singular.overview.data.network.source

import br.dev.singular.overview.data.model.SeasonDataModel
import br.dev.singular.overview.data.network.TmdbApiService
import javax.inject.Inject

interface ISeasonRemoteDataSource {
    suspend fun getSeason(tvShowId: Long, seasonNumber: Int): DataResult<SeasonDataModel>
}

class SeasonRemoteDataSource @Inject constructor(
    private val api: TmdbApiService
) : ISeasonRemoteDataSource {

    override suspend fun getSeason(
        tvShowId: Long,
        seasonNumber: Int
    ): DataResult<SeasonDataModel> {
        val response = api.getTvShowSeason(tvId = tvShowId, seasonNumber = seasonNumber)
        return responseToResult(response)
    }
}
