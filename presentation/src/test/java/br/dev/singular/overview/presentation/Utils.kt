package br.dev.singular.overview.presentation

import androidx.compose.runtime.Composable
import androidx.navigation.NavOptionsBuilder
import br.dev.singular.overview.domain.model.Catalog
import br.dev.singular.overview.domain.model.Credits
import br.dev.singular.overview.domain.model.Episode
import br.dev.singular.overview.domain.model.EpisodeDetails
import br.dev.singular.overview.domain.model.Genre
import br.dev.singular.overview.domain.model.Media
import br.dev.singular.overview.domain.model.MediaType
import br.dev.singular.overview.domain.model.MovieDetails
import br.dev.singular.overview.domain.model.Person
import br.dev.singular.overview.domain.model.PersonDetails
import br.dev.singular.overview.domain.model.QueryState
import br.dev.singular.overview.domain.model.Season
import br.dev.singular.overview.domain.model.TvShowDetails
import br.dev.singular.overview.domain.model.User
import br.dev.singular.overview.domain.model.Video
import br.dev.singular.overview.presentation.model.CatalogUiModel
import br.dev.singular.overview.presentation.model.GenreUiModel
import br.dev.singular.overview.presentation.model.MediaUiModel
import br.dev.singular.overview.presentation.model.QueryUiState
import br.dev.singular.overview.presentation.ui.navigation.INavigationWrapper
import java.util.Date
import java.util.UUID

fun createCatalogMock() = Catalog(
    id = 1L,
    name = "Netflix",
    priority = 1,
    logoPath = "path/to/logo",
    display = true,
    lastUpdate = Date()
)

fun createGenreMock() = Genre(
    id = 1L,
    name = "Action",
    originalName = "Action"
)

fun createPersonDetailsMock() = PersonDetails(
    id = 1,
    job = "Actor",
    name = "Celeste Beaumont",
    birthday = "1982-01-01",
    deathDay = "2006-01-01",
    profilePath = "https://image.tmdb.org/t/p/original",
    biography = "Lorem ipsum dolor sit amet, consectetur adipiscing elit.",
    character = "Himself",
    placeOfBirth = "Modesto, California, USA",
    tvShows = listOf(),
    movies = listOf()
)

fun createCatalogUiModelMock() = CatalogUiModel(
    id = 1L,
    priority = 1,
    logoURL = "https://example.com/logo.png",
    name = "Netflix",
    previewDrawableRes = null,
    uiId = UUID.randomUUID().toString()
)

fun createGenreUiModelMock() = GenreUiModel(
    id = 1L,
    name = "Action",
    originalName = "Action"
)

fun createQueryUiStateMock() = QueryUiState(
    key = "key",
    type = br.dev.singular.overview.presentation.model.MediaUiType.MOVIE,
    query = "search",
    page = 2
)

fun createMediaMock() = Media(
    id = 1L,
    type = MediaType.MOVIE,
    title = "Title",
    isLiked = true,
    posterPath = "/poster",
    lastUpdate = Date()
)

fun createVideoMock() = Video(
    id = "1",
    key = "key",
    name = "Video Name"
)

fun createMovieDetailsMock() = MovieDetails(
    id = 1L,
    title = "Movie Title",
    originalTitle = "Original Title",
    releaseDate = "2020-01-01",
    runtime = 120,
    posterPath = "/poster.jpg",
    backdropPath = "/backdrop.jpg",
    overview = "Overview description",
    directors = listOf("Director 1", "Director 2"),
    genres = listOf(),
    credits = Credits(),
    videos = listOf(),
    catalogs = listOf(),
    similar = listOf()
)

fun createTvShowDetailsMock() = TvShowDetails(
    id = 1L,
    name = "TV Show Name",
    originalName = "Original Name",
    numberOfSeasons = 5,
    numberOfEpisodes = 50,
    episodeRuntime = listOf(45),
    firstAirDate = "2020-01-01",
    posterPath = "/poster.jpg",
    backdropPath = "/backdrop.jpg",
    overview = "Overview description",
    credits = Credits(),
    creators = listOf(),
    genres = listOf(),
    videos = listOf(),
    catalogs = listOf(),
    similar = listOf()
)

fun createQueryStateMock() = QueryState(
    key = "key",
    type = MediaType.MOVIE,
    query = "search",
    page = 2
)

fun createUserMock() = User(
    id = "uid",
    name = "Celeste Beaumont",
    email = "celeste@example.com",
    photoUrl = "https://example.com/photo.jpg"
)

fun createEpisodeMock(
    episodeNumber: Int = 1,
    runtime: Int = 27,
) = Episode(
    id = 1205142L,
    name = "Episode $episodeNumber",
    episodeNumber = episodeNumber,
    runtime = runtime,
    stillPath = "/vlFDprUHK2yNBDsbIXsFNP8ludv.jpg",
)

fun createSeasonMock(seasonNumber: Int = 1) = Season(
    id = 78415L,
    tvShowTitle = "Fleabag",
    numberOfSeasons = 2,
    name = "Season $seasonNumber",
    seasonNumber = seasonNumber,
    episodes = listOf(createEpisodeMock()),
)

fun createEpisodeDetailsMock() = EpisodeDetails(
    id = 1,
    episodeName = "name",
    tvShowTitle = "tvShowTitle",
    overview = "overview",
    airDate = "2023-01-01",
    runtime = 45,
    stillPath = "/still.jpg",
    voteAverage = 8.5,
    voteCount = 100,
    credits = Credits(
        guests = listOf(
            Person(id = 1, name = "guest", order = 1, job = "", character = "", profilePath = "")
        ),
        crew = listOf(
            Person(id = 2, name = "crew", order = 2, job = "", character = "", profilePath = "")
        ),
    ),
    videos = listOf(),
    seasonNumber = 1,
    episodeNumber = 1
)

class NavigationWrapperMock : INavigationWrapper {

    var wasNavigateCalled = false
    var wasPopBackStackCalled = false

    override var activeRoute: String? = null

    override val startDestinationId = 0

    var lastNavOptionsBuilder: (NavOptionsBuilder.() -> Unit)? = null

    override fun navigate(
        route: String,
        builder: NavOptionsBuilder.() -> Unit
    ) {
        activeRoute = route
        wasNavigateCalled = true
        lastNavOptionsBuilder = builder
    }

    override fun toHome() {}
    override fun popBackStack() {
        wasPopBackStackCalled = true
    }

    override fun toMediaDetails(media: MediaUiModel) {}

    @Composable
    override fun getCurrentRoute() = activeRoute
}