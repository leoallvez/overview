package br.dev.singular.overview.di.domain

import br.dev.singular.overview.data.repository.DataStoreRepository
import br.dev.singular.overview.data.repository.PersonDetailsRepository
import br.dev.singular.overview.data.repository.SuggestionRepository
import br.dev.singular.overview.data.repository.catalog.CatalogQueryLocalRepository
import br.dev.singular.overview.data.repository.catalog.CatalogRemoteRepository
import br.dev.singular.overview.data.repository.catalog.CatalogRepository
import br.dev.singular.overview.data.repository.episode.EpisodeRemoteRepository
import br.dev.singular.overview.data.repository.genre.GenreLocalRepository
import br.dev.singular.overview.data.repository.genre.GenreRemoteRepository
import br.dev.singular.overview.data.repository.media.MediaFavoriteRepository
import br.dev.singular.overview.data.repository.media.MediaRemoteRepository
import br.dev.singular.overview.data.repository.media.MovieDetailsRemoteRepository
import br.dev.singular.overview.data.repository.media.TvShowDetailsRemoteRepository
import br.dev.singular.overview.data.repository.media.WatchedTvShowRepository
import br.dev.singular.overview.data.repository.prediction.PredictionRepository
import br.dev.singular.overview.data.repository.season.SeasonRemoteRepository
import br.dev.singular.overview.data.repository.user.UserRepository
import br.dev.singular.overview.di.data.CatalogTooltip
import br.dev.singular.overview.domain.usecase.CatalogQueryStateUseCase
import br.dev.singular.overview.domain.usecase.CatalogTooltipDismissedUseCase
import br.dev.singular.overview.domain.usecase.GetPersonDetailsByIdUseCase
import br.dev.singular.overview.domain.usecase.ICatalogQueryStateUseCase
import br.dev.singular.overview.domain.usecase.ICatalogTooltipDismissedUseCase
import br.dev.singular.overview.domain.usecase.IGetPersonDetailsByIdUseCase
import br.dev.singular.overview.domain.usecase.catalog.DeleteCatalogUseCase
import br.dev.singular.overview.domain.usecase.catalog.GetAllCatalogUseCase
import br.dev.singular.overview.domain.usecase.catalog.IDeleteCatalogUseCase
import br.dev.singular.overview.domain.usecase.catalog.IGetAllCatalogUseCase
import br.dev.singular.overview.domain.usecase.catalog.IRefreshCatalogUseCase
import br.dev.singular.overview.domain.usecase.catalog.RefreshCatalogUseCase
import br.dev.singular.overview.domain.usecase.episode.GetEpisodeDetailsUseCase
import br.dev.singular.overview.domain.usecase.episode.IGetEpisodeDetailsUseCase
import br.dev.singular.overview.domain.usecase.genre.FetchGenresByTypeUseCase
import br.dev.singular.overview.domain.usecase.genre.IFetchGenresByTypeUseCase
import br.dev.singular.overview.domain.usecase.genre.ISaveGenreUseCase
import br.dev.singular.overview.domain.usecase.genre.SaveGenreUseCase
import br.dev.singular.overview.domain.usecase.media.DiscoverRemoteMediasUseCase
import br.dev.singular.overview.domain.usecase.media.GetMovieDetailsByIdUseCase
import br.dev.singular.overview.domain.usecase.media.GetTvShowDetailsByIdUseCase
import br.dev.singular.overview.domain.usecase.media.IGetMovieDetailsByIdUseCase
import br.dev.singular.overview.domain.usecase.media.IGetRemoteMediasUseCase
import br.dev.singular.overview.domain.usecase.media.IGetTvShowDetailsByIdUseCase
import br.dev.singular.overview.domain.usecase.media.IObserveFavoritesUseCase
import br.dev.singular.overview.domain.usecase.media.IToggleFavoriteUseCase
import br.dev.singular.overview.domain.usecase.media.ObserveFavoritesUseCase
import br.dev.singular.overview.domain.usecase.media.SearchRemoteMediasUseCase
import br.dev.singular.overview.domain.usecase.media.ToggleFavoriteUseCase
import br.dev.singular.overview.domain.usecase.prediction.GetPredictionUseCase
import br.dev.singular.overview.domain.usecase.prediction.IGetPredictionUseCase
import br.dev.singular.overview.domain.usecase.season.GetSeasonUseCase
import br.dev.singular.overview.domain.usecase.season.IGetSeasonUseCase
import br.dev.singular.overview.domain.usecase.season.IMarkSeasonWatchedUseCase
import br.dev.singular.overview.domain.usecase.season.IObserveWatchedTvShowUseCase
import br.dev.singular.overview.domain.usecase.season.IToggleEpisodeWatchedUseCase
import br.dev.singular.overview.domain.usecase.season.MarkSeasonWatchedUseCase
import br.dev.singular.overview.domain.usecase.season.ObserveWatchedTvShowUseCase
import br.dev.singular.overview.domain.usecase.season.ToggleEpisodeWatchedUseCase
import br.dev.singular.overview.domain.usecase.suggestion.DeleteSuggestionsUseCase
import br.dev.singular.overview.domain.usecase.suggestion.GetAllSuggestionsUseCase
import br.dev.singular.overview.domain.usecase.suggestion.IDeleteSuggestionsUseCase
import br.dev.singular.overview.domain.usecase.suggestion.IGetAllSuggestionsUseCase
import br.dev.singular.overview.domain.usecase.user.IUserSessionUseCase
import br.dev.singular.overview.domain.usecase.user.UserSessionUseCase
import br.dev.singular.overview.presentation.di.domain.DiscoverMediaUseCase
import br.dev.singular.overview.presentation.di.domain.SearchMediaUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
class UseCaseModule {

    @Provides
    fun provideDeleteSuggestionsUseCase(
        repo: SuggestionRepository,
    ): IDeleteSuggestionsUseCase {
        return DeleteSuggestionsUseCase(getter = repo, deleter = repo)
    }

    @Provides
    fun provideGetAllSuggestionsUseCase(
        suggestionRepo: SuggestionRepository,
        mediaRepo: MediaRemoteRepository,
    ): IGetAllSuggestionsUseCase {
        return GetAllSuggestionsUseCase(
            getterSuggestion = suggestionRepo,
            getterMedia = mediaRepo,
        )
    }

    @Provides
    @DiscoverMediaUseCase
    fun provideDiscoverRemoteMediasUseCase(
        repo: MediaRemoteRepository,
    ): IGetRemoteMediasUseCase {
        return DiscoverRemoteMediasUseCase(getter = repo)
    }

    @Provides
    @SearchMediaUseCase
    fun provideSearchRemoteMediasUseCase(
        repo: MediaRemoteRepository,
    ): IGetRemoteMediasUseCase {
        return SearchRemoteMediasUseCase(getter = repo)
    }

    @Provides
    fun provideGetPersonDetailsByIdUseCase(
        repo: PersonDetailsRepository,
    ): IGetPersonDetailsByIdUseCase {
        return GetPersonDetailsByIdUseCase(getter = repo)
    }

    @Provides
    fun provideGetMovieDetailsByIdUseCase(
        repo: MovieDetailsRemoteRepository,
    ): IGetMovieDetailsByIdUseCase {
        return GetMovieDetailsByIdUseCase(getter = repo)
    }

    @Provides
    fun provideGetTvShowDetailsByIdUseCase(
        repo: TvShowDetailsRemoteRepository
    ): IGetTvShowDetailsByIdUseCase {
        return GetTvShowDetailsByIdUseCase(getter = repo)
    }

    @Provides
    fun provideGetAllCatalogUseCase(
        repo: CatalogRepository
    ): IGetAllCatalogUseCase {
        return GetAllCatalogUseCase(getter = repo)
    }

    @Provides
    fun provideSaveGenreUseCase(
        repoLocal: GenreLocalRepository,
        repoRemote: GenreRemoteRepository
    ): ISaveGenreUseCase {
        return SaveGenreUseCase(setter = repoLocal, getter = repoRemote)
    }

    @Provides
    fun provideFetchGenresByTypeUseCase(
        repo: GenreLocalRepository
    ): IFetchGenresByTypeUseCase {
        return FetchGenresByTypeUseCase(getter = repo)
    }

    @Provides
    fun provideDeleteCatalogUseCase(
        repo: CatalogRepository
    ): IDeleteCatalogUseCase {
        return DeleteCatalogUseCase(getter = repo, deleter = repo)
    }

    @Provides
    fun provideRefreshCatalogUseCase(
        repoLocal: CatalogRepository,
        repoRemote: CatalogRemoteRepository
    ): IRefreshCatalogUseCase {
        return RefreshCatalogUseCase(
            localGetter = repoLocal,
            remoteGetter = repoRemote,
            updater = repoLocal
        )
    }

    @Provides
    fun provideCatalogTooltipDismissedUseCase(
        @CatalogTooltip repo: DataStoreRepository<Boolean>
    ): ICatalogTooltipDismissedUseCase {
        return CatalogTooltipDismissedUseCase(getter = repo, updater = repo)
    }

    @Provides
    fun provideCatalogQueryUseCase(
        repo: CatalogQueryLocalRepository
    ): ICatalogQueryStateUseCase {
        return CatalogQueryStateUseCase(getter = repo, updater = repo, observer = repo)
    }

    @Provides
    fun provideUserSessionUseCase(
        repo: UserRepository
    ): IUserSessionUseCase {
        return UserSessionUseCase(observer = repo, authenticator = repo, executor = repo)
    }

    @Provides
    fun provideToggleFavoriteUseCase(
        userRepo: UserRepository,
        favoriteRepo: MediaFavoriteRepository
    ): IToggleFavoriteUseCase {
        return ToggleFavoriteUseCase(session = userRepo, updater = favoriteRepo)
    }

    @Provides
    fun provideObserveFavoritesUseCase(
        repo: MediaFavoriteRepository
    ): IObserveFavoritesUseCase {
        return ObserveFavoritesUseCase(observer = repo)
    }

    @Provides
    fun provideGetPredictionUseCase(
        repo: PredictionRepository,
        favoriteRepo: MediaFavoriteRepository
    ): IGetPredictionUseCase {
        return GetPredictionUseCase(getter = repo, favorites = favoriteRepo)
    }

    @Provides
    fun provideGetSeasonUseCase(
        repo: SeasonRemoteRepository
    ): IGetSeasonUseCase {
        return GetSeasonUseCase(getter = repo)
    }


    @Provides
    fun provideToggleEpisodeWatchedUseCase(
        repo: WatchedTvShowRepository
    ): IToggleEpisodeWatchedUseCase {
        return ToggleEpisodeWatchedUseCase(observer = repo, updater = repo)
    }

    @Provides
    fun provideMarkSeasonWatchedUseCase(
        repo: WatchedTvShowRepository
    ): IMarkSeasonWatchedUseCase {
        return MarkSeasonWatchedUseCase(observer = repo, updater = repo)
    }

    @Provides
    fun provideObserveWatchedTvShowUseCase(
        repo: WatchedTvShowRepository
    ): IObserveWatchedTvShowUseCase {
        return ObserveWatchedTvShowUseCase(observer = repo)
    }

    @Provides
    fun provideGetEpisodeDetailsUseCase(
        repo: EpisodeRemoteRepository
    ): IGetEpisodeDetailsUseCase {
        return GetEpisodeDetailsUseCase(getter = repo)
    }
}
