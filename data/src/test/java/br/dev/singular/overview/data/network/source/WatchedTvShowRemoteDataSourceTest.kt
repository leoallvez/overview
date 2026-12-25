package br.dev.singular.overview.data.network.source

import br.dev.singular.overview.data.model.WatchedTvShowData
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.EventListener
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

class WatchedTvShowRemoteDataSourceTest {

    private val firestore: FirebaseFirestore = mockk()
    private val watchedShows: CollectionReference = mockk()
    private val document: DocumentReference = mockk(relaxed = true)
    private val registration: ListenerRegistration = mockk(relaxed = true)

    private lateinit var sut: IWatchedTvShowRemoteDataSource

    @Before
    fun setup() {
        every {
            firestore.collection("users").document("uid").collection("watched_tv_shows")
        } returns watchedShows
        every { watchedShows.document(any()) } returns document
        sut = WatchedTvShowRemoteDataSource(firestore)
    }

    @Test
    fun `save should write the model in a document keyed by show id`() {
        // arrange
        val data = slot<Map<String, Any>>()
        every { document.set(capture(data)) } returns mockk(relaxed = true)
        val model = WatchedTvShowData(
            showId = 67070L,
            updatedAt = "1734912000000",
            watchedEpisodesBySeason = mapOf(1 to listOf(1, 2), 2 to listOf(1))
        )

        // act
        sut.save("uid", model)

        // assert
        verify(exactly = 1) { watchedShows.document("67070") }
        assertEquals(67070L, data.captured["show_id"])
        assertEquals("1734912000000", data.captured["updated_at"])
        assertEquals(
            mapOf("1" to listOf(1, 2), "2" to listOf(1)),
            data.captured["watched_episodes_by_season"]
        )
    }

    @Test
    fun `observe should map an existing document to WatchedTvShowData`() = runTest {
        // arrange
        val snapshot = mockk<DocumentSnapshot> {
            every { exists() } returns true
            every { id } returns "67070"
            every { getLong("show_id") } returns 67070L
            every { getString("updated_at") } returns "1734912000000"
            every { this@mockk.get("watched_episodes_by_season") } returns mapOf(
                "1" to listOf(1L, 2L),
                "2" to listOf(3L)
            )
        }
        mockSnapshotListener { it.onEvent(snapshot, null) }

        // act
        val result = sut.observe("uid", 67070L).first()

        // assert
        assertEquals(
            WatchedTvShowData(
                showId = 67070L,
                updatedAt = "1734912000000",
                watchedEpisodesBySeason = mapOf(1 to listOf(1, 2), 2 to listOf(3))
            ),
            result
        )
        verify(exactly = 1) { watchedShows.document("67070") }
    }

    @Test
    fun `observe should emit null when the document does not exist`() = runTest {
        // arrange
        val snapshot = mockk<DocumentSnapshot> {
            every { exists() } returns false
        }
        mockSnapshotListener { it.onEvent(snapshot, null) }

        // act
        val result = sut.observe("uid", 67070L).first()

        // assert
        assertNull(result)
    }

    @Test
    fun `observe should handle missing fields in the document`() = runTest {
        // arrange
        val snapshot = mockk<DocumentSnapshot> {
            every { exists() } returns true
            every { id } returns "67070"
            every { getLong("show_id") } returns null
            every { getString("updated_at") } returns null
            every { this@mockk.get("watched_episodes_by_season") } returns null
        }
        mockSnapshotListener { it.onEvent(snapshot, null) }

        // act
        val result = sut.observe("uid", 67070L).first()

        // assert
        assertEquals(
            WatchedTvShowData(
                showId = 67070L,
                updatedAt = "",
                watchedEpisodesBySeason = emptyMap()
            ),
            result
        )
    }

    @Test
    fun `observe should ignore non-numeric season keys and episode entries`() = runTest {
        // arrange
        val snapshot = mockk<DocumentSnapshot> {
            every { exists() } returns true
            every { id } returns "67070"
            every { getLong("show_id") } returns 67070L
            every { getString("updated_at") } returns "100"
            every { this@mockk.get("watched_episodes_by_season") } returns mapOf(
                "invalid" to listOf(1L),
                "1" to listOf(1L, "bad", 2)
            )
        }
        mockSnapshotListener { it.onEvent(snapshot, null) }

        // act
        val result = sut.observe("uid", 67070L).first()

        // assert
        assertEquals(mapOf(1 to listOf(1, 2)), result?.watchedEpisodesBySeason)
    }

    @Test
    fun `observe should remove the listener when the collection stops`() = runTest {
        // arrange
        val snapshot = mockk<DocumentSnapshot> {
            every { exists() } returns false
        }
        mockSnapshotListener { it.onEvent(snapshot, null) }

        // act
        sut.observe("uid", 67070L).first()

        // assert
        verify(exactly = 1) { registration.remove() }
    }

    @Test
    fun `observe should throw when the listener fails`() {
        // arrange
        val error = mockk<FirebaseFirestoreException>(relaxed = true)
        mockSnapshotListener { it.onEvent(null, error) }

        // act & assert
        assertThrows(FirebaseFirestoreException::class.java) {
            runTest { sut.observe("uid", 67070L).first() }
        }
    }

    private fun mockSnapshotListener(onListen: (EventListener<DocumentSnapshot>) -> Unit) {
        every { document.addSnapshotListener(any<EventListener<DocumentSnapshot>>()) } answers {
            onListen(firstArg())
            registration
        }
    }
}
