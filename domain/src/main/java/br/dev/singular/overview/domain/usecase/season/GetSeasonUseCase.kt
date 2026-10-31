package br.dev.singular.overview.domain.usecase.season

import br.dev.singular.overview.domain.model.Season
import br.dev.singular.overview.domain.model.SeasonInput
import br.dev.singular.overview.domain.repository.GetByParam
import br.dev.singular.overview.domain.usecase.UseCaseState
import br.dev.singular.overview.domain.usecase.runSafely

interface IGetSeasonUseCase {
    suspend operator fun invoke(tvShowId: Long, seasonNumber: Int): UseCaseState<Season?>
}

class GetSeasonUseCase(
    private val getter: GetByParam<Season?, SeasonInput>
) : IGetSeasonUseCase {

    override suspend fun invoke(tvShowId: Long, seasonNumber: Int) = runSafely {
        getter.getByParam(
            SeasonInput(
                tvShowId = tvShowId,
                seasonNumber = seasonNumber,
            )
        )
    }
}
