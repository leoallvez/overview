package br.dev.singular.overview.domain.usecase.episode

import br.dev.singular.overview.domain.model.EpisodeDetails
import br.dev.singular.overview.domain.model.EpisodeDetailsInput
import br.dev.singular.overview.domain.repository.GetByParam
import br.dev.singular.overview.domain.usecase.UseCaseState
import br.dev.singular.overview.domain.usecase.runSafely

interface IGetEpisodeDetailsUseCase {
    suspend operator fun invoke(input: EpisodeDetailsInput): UseCaseState<EpisodeDetails?>
}

class GetEpisodeDetailsUseCase(
    private val getter: GetByParam<EpisodeDetails?, EpisodeDetailsInput>
) : IGetEpisodeDetailsUseCase {

    override suspend fun invoke(input: EpisodeDetailsInput): UseCaseState<EpisodeDetails?> = runSafely {
        getter.getByParam(input)
    }
}
