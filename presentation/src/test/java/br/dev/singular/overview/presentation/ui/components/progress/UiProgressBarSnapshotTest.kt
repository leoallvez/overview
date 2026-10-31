package br.dev.singular.overview.presentation.ui.components.progress

import br.dev.singular.overview.presentation.ui.components.UiSnapshotTest
import org.junit.Test

private const val ANIMATION_DURATION_MILLIS = 4_000L

class UiProgressBarSnapshotTest : UiSnapshotTest(snapshotPackage = "components/progress") {

    @Test
    fun default() = snapshot {
        UiProgressBarPreview()
    }

    @Test
    fun animation() = gif(duration = ANIMATION_DURATION_MILLIS) {
        UiProgressBarAnimatedPreview()
    }
}
