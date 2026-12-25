package br.dev.singular.overview.data.repository.media

import br.dev.singular.overview.data.network.source.IAuthRemoteDataSource
import br.dev.singular.overview.data.network.source.IWatchedTvShowRemoteDataSource
import br.dev.singular.overview.data.util.mappers.dataToDomain.toDomain
import br.dev.singular.overview.data.util.mappers.domainToData.toData
import br.dev.singular.overview.domain.model.WatchedTvShow
import br.dev.singular.overview.domain.repository.ObserveByParam
import br.dev.singular.overview.domain.repository.Update
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject

class WatchedTvShowRepository @Inject constructor(
    private val authDataSource: IAuthRemoteDataSource,
    private val remoteDataSource: IWatchedTvShowRemoteDataSource
) : ObserveByParam<WatchedTvShow?, Long>, Update<WatchedTvShow> {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeByParam(param: Long): Flow<WatchedTvShow?> {
        return authDataSource.observe()
            .map { it?.id }
            .distinctUntilChanged()
            .flatMapLatest { userId ->
                if (userId == null) flowOf(null) else observeWatched(userId, param)
            }
    }

    override suspend fun update(item: WatchedTvShow) {
        val userId = currentUserId()
        remoteDataSource.save(userId, item.toData())
    }

    private fun observeWatched(userId: String, showId: Long): Flow<WatchedTvShow?> {
        return remoteDataSource.observe(userId, showId)
            .map { it?.toDomain() }
            .catch {
                Timber.e(it)
                emit(null)
            }
    }

    private fun currentUserId(): String {
        return checkNotNull(authDataSource.currentUser()) { "Authenticated user not found" }.id
    }
}
