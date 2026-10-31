package br.dev.singular.overview.di.data.network

import br.dev.singular.overview.data.network.source.AuthRemoteDataSource
import br.dev.singular.overview.data.network.source.CatalogRemoteDataSource
import br.dev.singular.overview.data.network.source.EpisodeRemoteDataSource
import br.dev.singular.overview.data.network.source.FavoriteRemoteDataSource
import br.dev.singular.overview.data.network.source.GenreRemoteDataSource
import br.dev.singular.overview.data.network.source.IAuthRemoteDataSource
import br.dev.singular.overview.data.network.source.ICatalogRemoteDataSource
import br.dev.singular.overview.data.network.source.IEpisodeRemoteDataSource
import br.dev.singular.overview.data.network.source.IFavoriteRemoteDataSource
import br.dev.singular.overview.data.network.source.IGenreRemoteDataSource
import br.dev.singular.overview.data.network.source.IMediaRemoteDataSource
import br.dev.singular.overview.data.network.source.IPersonDetailsRemoteDataSource
import br.dev.singular.overview.data.network.source.IPredictionRemoteDataSource
import br.dev.singular.overview.data.network.source.ISeasonRemoteDataSource
import br.dev.singular.overview.data.network.source.ISuggestionRemoteDataSource
import br.dev.singular.overview.data.network.source.IVideoRemoteDataSource
import br.dev.singular.overview.data.network.source.IWatchedTvShowRemoteDataSource
import br.dev.singular.overview.data.network.source.MediaRemoteDataSource
import br.dev.singular.overview.data.network.source.PersonDetailsRemoteDataSource
import br.dev.singular.overview.data.network.source.PredictionRemoteDataSource
import br.dev.singular.overview.data.network.source.SeasonRemoteDataSource
import br.dev.singular.overview.data.network.source.SuggestionRemoteDataSource
import br.dev.singular.overview.data.network.source.VideoRemoteDataSource
import br.dev.singular.overview.data.network.source.WatchedTvShowRemoteDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RemoteDataSourceModule {

    @Binds
    abstract fun bindEpisodeDataSource(
        source: EpisodeRemoteDataSource
    ): IEpisodeRemoteDataSource

    @Binds
    abstract fun bindMediaRemoteDataSource(
        source: MediaRemoteDataSource
    ): IMediaRemoteDataSource

    @Binds
    abstract fun bindSuggestionRemoteDataSource(
        source: SuggestionRemoteDataSource
    ): ISuggestionRemoteDataSource

    @Binds
    abstract fun bindPersonDetailsRemoteDataSource(
        source: PersonDetailsRemoteDataSource
    ): IPersonDetailsRemoteDataSource

    @Binds
    abstract fun bindCatalogRemoteDataSource(
        source: CatalogRemoteDataSource
    ): ICatalogRemoteDataSource

    @Binds
    abstract fun bindGenreRemoteDataSource(
        source: GenreRemoteDataSource
    ): IGenreRemoteDataSource

    @Binds
    abstract fun bindVideoRemoteDataSource(
        source: VideoRemoteDataSource
    ): IVideoRemoteDataSource

    @Binds
    abstract fun bindAuthRemoteDataSource(
        source: AuthRemoteDataSource
    ): IAuthRemoteDataSource

    @Binds
    abstract fun bindFavoriteRemoteDataSource(
        source: FavoriteRemoteDataSource
    ): IFavoriteRemoteDataSource

    @Binds
    abstract fun bindPredictionRemoteDataSource(
        source: PredictionRemoteDataSource
    ): IPredictionRemoteDataSource

    @Binds
    abstract fun bindSeasonRemoteDataSource(
        source: SeasonRemoteDataSource
    ): ISeasonRemoteDataSource

    @Binds
    abstract fun bindWatchedTvShowRemoteDataSource(
        source: WatchedTvShowRemoteDataSource
    ): IWatchedTvShowRemoteDataSource
}
