package br.dev.singular.overview.data.repository.season

import br.dev.singular.overview.data.network.source.IMediaRemoteDataSource
import br.dev.singular.overview.data.network.source.ISeasonRemoteDataSource
import br.dev.singular.overview.data.network.source.zipDataResults
import br.dev.singular.overview.data.util.mappers.dataToDomain.toDomain
import br.dev.singular.overview.domain.model.Season
import br.dev.singular.overview.domain.model.SeasonInput
import br.dev.singular.overview.domain.repository.GetByParam
import javax.inject.Inject

class SeasonRemoteRepository @Inject constructor(
    private val seasonDataSource: ISeasonRemoteDataSource,
    private val mediaDataSource: IMediaRemoteDataSource,
) : GetByParam<Season?, SeasonInput> {

    override suspend fun getByParam(param: SeasonInput): Season? = zipDataResults(
        first = { mediaDataSource.getTvShowById(param.tvShowId) },
        second = { seasonDataSource.getSeason(param.tvShowId, param.seasonNumber) },
    ) { tvShow, season ->
        season.toDomain(
            tvShowTitle = tvShow.betterName,
            numberOfSeasons = tvShow.numberOfSeasons,
        )
    }
}
