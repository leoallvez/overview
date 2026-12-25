package br.dev.singular.overview.data.repository.episode

import br.dev.singular.overview.data.network.source.DataResult
import br.dev.singular.overview.data.network.source.IEpisodeRemoteDataSource
import br.dev.singular.overview.data.util.mappers.dataToDomain.toDomain
import br.dev.singular.overview.domain.model.EpisodeDetails
import br.dev.singular.overview.domain.model.EpisodeDetailsInput
import br.dev.singular.overview.domain.repository.GetByParam
import javax.inject.Inject

class EpisodeRemoteRepository @Inject constructor(
    private val remoteDataSource: IEpisodeRemoteDataSource
) : GetByParam<EpisodeDetails?, EpisodeDetailsInput> {

    override suspend fun getByParam(param: EpisodeDetailsInput): EpisodeDetails? {
        val result = remoteDataSource.getEpisodeDetails(
            tvId = param.tvShowId,
            seasonNumber = param.seasonNumber,
            episodeNumber = param.episodeNumber
        )

        return when (result) {
            is DataResult.Success -> result.data.toDomain(
                tvShowTitle = param.tvShowTitle,
                seasonNumber = param.seasonNumber,
                episodeNumber = param.episodeNumber
            )
            is DataResult.Error -> null
        }
    }
}
