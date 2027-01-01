package br.dev.singular.overview.domain.usecase.season

import br.dev.singular.overview.domain.model.WatchedTvShow
import br.dev.singular.overview.domain.repository.ObserveByParam
import kotlinx.coroutines.flow.Flow

interface IObserveWatchedTvShowUseCase {
    operator fun invoke(showId: Long): Flow<WatchedTvShow?>
}

class ObserveWatchedTvShowUseCase(
    private val observer: ObserveByParam<WatchedTvShow?, Long>
) : IObserveWatchedTvShowUseCase {
    override fun invoke(showId: Long): Flow<WatchedTvShow?> {
        return observer.observeByParam(showId)
    }
}
