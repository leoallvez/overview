package br.dev.singular.overview.data.repository.episode

import br.dev.singular.overview.data.network.source.IEpisodeRemoteDataSource
import br.dev.singular.overview.data.network.source.IMediaRemoteDataSource
import br.dev.singular.overview.data.network.source.zipDataResults
import br.dev.singular.overview.data.util.mappers.dataToDomain.toDomain
import br.dev.singular.overview.data.util.mappers.domainToData.toData
import br.dev.singular.overview.domain.model.EpisodeDetails
import br.dev.singular.overview.domain.model.EpisodeInput
import br.dev.singular.overview.domain.repository.GetByParam
import javax.inject.Inject

class EpisodeRemoteRepository @Inject constructor(
    private val episodeDataSource: IEpisodeRemoteDataSource,
    private val mediaDataSource: IMediaRemoteDataSource,
) : GetByParam<EpisodeDetails?, EpisodeInput> {

    override suspend fun getByParam(param: EpisodeInput): EpisodeDetails? = zipDataResults(
        first = { mediaDataSource.getTvShowById(param.tvShowId) },
        second = { episodeDataSource.getEpisodeDetails(param.toData()) },
    ) { tvShow, episode ->
        episode.toDomain(tvShowTitle = tvShow.betterName)
    }
}
