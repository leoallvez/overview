package br.dev.singular.overview.data.network.source

import br.dev.singular.overview.data.model.WatchedTvShowData
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import timber.log.Timber
import javax.inject.Inject

interface IWatchedTvShowRemoteDataSource {
    fun save(userId: String, model: WatchedTvShowData)
    fun observe(userId: String, showId: Long): Flow<WatchedTvShowData?>
}

class WatchedTvShowRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) : IWatchedTvShowRemoteDataSource {

    override fun save(userId: String, model: WatchedTvShowData) {
        document(userId, model.showId)
            .set(model.toDocument())
            .addOnFailureListener { Timber.e(it) }
    }

    override fun observe(userId: String, showId: Long): Flow<WatchedTvShowData?> = callbackFlow {
        val registration = document(userId, showId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                } else if (snapshot != null) {
                    trySend(if (snapshot.exists()) snapshot.toData() else null)
                }
            }
        awaitClose { registration.remove() }
    }

    private fun document(userId: String, showId: Long) =
        firestore.collection(USERS)
            .document(userId)
            .collection(WATCHED_TV_SHOWS)
            .document(showId.toString())

    private fun WatchedTvShowData.toDocument() = mapOf(
        SHOW_ID to showId,
        UPDATED_AT to updatedAt,
        WATCHED_EPISODES_BY_SEASON to watchedEpisodesBySeason
            .mapKeys { (season, _) -> season.toString() }
    )

    private fun DocumentSnapshot.toData(): WatchedTvShowData {
        val rawMap = get(WATCHED_EPISODES_BY_SEASON) as? Map<*, *>
        val watchedBySeason = rawMap.orEmpty().mapNotNull { (key, value) ->
            val seasonNumber = key?.toString()?.toIntOrNull() ?: return@mapNotNull null
            val episodes = (value as? List<*>)
                .orEmpty()
                .mapNotNull { (it as? Number)?.toInt() }
            seasonNumber to episodes
        }.toMap()

        return WatchedTvShowData(
            showId = getLong(SHOW_ID) ?: id.toLongOrNull() ?: 0L,
            updatedAt = getString(UPDATED_AT).orEmpty(),
            watchedEpisodesBySeason = watchedBySeason
        )
    }

    private companion object {
        const val USERS = "users"
        const val WATCHED_TV_SHOWS = "watched_tv_shows"
        const val SHOW_ID = "show_id"
        const val UPDATED_AT = "updated_at"
        const val WATCHED_EPISODES_BY_SEASON = "watched_episodes_by_season"
    }
}
