package br.dev.singular.overview.presentation.ui.components.progress

import androidx.annotation.DimenRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import br.dev.singular.overview.presentation.R
import br.dev.singular.overview.presentation.ui.theme.HighlightColor
import br.dev.singular.overview.presentation.ui.theme.ProgressTrackColor
import br.dev.singular.overview.presentation.ui.theme.WarningColor
import br.dev.singular.overview.presentation.ui.utils.UiComponentPreview
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private const val PROGRESS_VISIBILITY_THRESHOLD = 0.001f
private val PreviewStepDelay = 800.milliseconds
private val PreviewProgressSteps = listOf(0f, 0.3f, 0.7f, 1f, 0f)

private val ProgressAnimationSpec = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
    visibilityThreshold = PROGRESS_VISIBILITY_THRESHOLD
)

/**
 * A horizontal bar that smoothly animates its filled width proportionally to a progress value.
 *
 * @param progress The progress between 0 and 1. Values outside this range are clamped.
 * @param modifier The modifier to be applied to this component.
 * @param heightRes The dimension resource for the bar height.
 * @param trackColor The color of the unfilled track.
 * @param progressColor The color of the filled portion.
 */
@Composable
internal fun UiProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    @DimenRes heightRes: Int = R.dimen.progress_bar_height,
    trackColor: Color = ProgressTrackColor,
    progressColor: Color = HighlightColor
) {
    val targetFraction = progress.coerceIn(0f, 1f)
    val animatedFraction = animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = ProgressAnimationSpec,
        label = "UiProgressBarProgress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(heightRes))
            .background(trackColor)
            .drawBehind {
                val barWidth = size.width * animatedFraction.value
                val startX = if (layoutDirection == LayoutDirection.Rtl) {
                    size.width - barWidth
                } else {
                    0f
                }
                drawRect(
                    color = progressColor,
                    topLeft = Offset(x = startX, y = 0f),
                    size = Size(width = barWidth, height = size.height)
                )
            }
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(targetFraction, 0f..1f)
            }
    )
}

@UiComponentPreview
@Composable
internal fun UiProgressBarPreview() {
    Column(
        modifier = Modifier.padding(dimensionResource(R.dimen.spacing_4x)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_4x))
    ) {
        UiProgressBar(progress = 0f)
        UiProgressBar(progress = 0.08f)
        UiProgressBar(progress = 0.5f)
        UiProgressBar(progress = 1f)
        UiProgressBar(
            progress = 0.5f,
            heightRes = R.dimen.spacing_1x,
            progressColor = WarningColor
        )
    }
}

@UiComponentPreview
@Composable
internal fun UiProgressBarAnimatedPreview() {
    var progress by remember { mutableFloatStateOf(PreviewProgressSteps.first()) }

    LaunchedEffect(Unit) {
        while (true) {
            PreviewProgressSteps.forEach { step ->
                progress = step
                delay(PreviewStepDelay)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.spacing_4x)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_4x))
    ) {
        UiProgressBar(progress = progress)
        UiProgressBar(
            progress = progress,
            heightRes = R.dimen.spacing_1x,
            progressColor = WarningColor
        )
    }
}
