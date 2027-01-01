package br.dev.singular.overview.presentation.ui.screens.episode

import br.dev.singular.overview.presentation.ui.components.UiScreenSnapshotTest
import org.junit.Test

class EpisodeDetailsSnapshotTest : UiScreenSnapshotTest(snapshotPackage = "screens/episode") {

    @Test
    fun default() = snapshot {
        EpisodeDetailsScreenPreview()
    }

    @Test
    fun watched() = snapshot {
        EpisodeDetailsScreenWatchedPreview()
    }

    @Test
    fun loading() = snapshot {
        EpisodeDetailsScreenLoadingPreview()
    }

    @Test
    fun error() = snapshot {
        EpisodeDetailsScreenErrorPreview()
    }

    @Test
    fun loginRequired() = snapshot {
        EpisodeDetailsScreenLoginRequiredPreview()
    }
}
