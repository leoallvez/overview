package br.dev.singular.overview.presentation.ui.screens.episode

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.dp
import br.dev.singular.overview.presentation.R
import br.dev.singular.overview.presentation.tagging.params.TagStatus
import br.dev.singular.overview.presentation.ui.components.UiScaffold
import br.dev.singular.overview.presentation.ui.components.episodes.chip.UiWatchedChipSkeleton
import br.dev.singular.overview.presentation.ui.components.person.UiPersonListSkeleton
import br.dev.singular.overview.presentation.ui.components.shimmer.UiShimmerBox
import br.dev.singular.overview.presentation.ui.components.shimmer.UiShimmerProvider
import br.dev.singular.overview.presentation.ui.components.text.UiTextSkeleton
import br.dev.singular.overview.presentation.ui.screens.common.TrackScreenView
import br.dev.singular.overview.presentation.ui.theme.Background
import br.dev.singular.overview.presentation.ui.utils.UiScreenPreview

/**
 * A skeleton loader screen for [EpisodeDetailsScreen].
 *
 * @param modifier The [Modifier] to be applied to this skeleton screen.
 * @param tagPath The path for analytics tagging.
 */
@Composable
fun EpisodeDetailsSkeletonScreen(
    modifier: Modifier = Modifier,
    tagPath: String = "",
) {
    val horizontalPadding = dimensionResource(R.dimen.spacing_4x)

    TrackScreenView(tagPath, status = TagStatus.LOADING)

    UiScaffold(
        padding = PaddingValues(),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.spacing_14x))
                    .padding(horizontal = horizontalPadding),
                verticalArrangement = Arrangement.Center,
            ) {
                UiShimmerBox(
                    modifier = Modifier
                        .width(180.dp)
                        .height(20.dp)
                )
                UiShimmerBox(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .width(100.dp)
                        .height(14.dp)
                )
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(Background)
                .padding(padding),
            verticalArrangement = Arrangement
                .spacedBy(dimensionResource(R.dimen.spacing_2x)),
            userScrollEnabled = false
        ) {
            item {
                UiShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    UiTextSkeleton(
                        modifier = Modifier.width(160.dp)
                    )
                    UiWatchedChipSkeleton()
                }
            }

            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_1x)),
                    modifier = Modifier.padding(horizontal = horizontalPadding)
                ) {
                    UiTextSkeleton(
                        modifier = Modifier
                            .width(100.dp)
                            .padding(bottom = dimensionResource(R.dimen.spacing_2x))
                    )
                    UiTextSkeleton(modifier = Modifier.fillMaxWidth(0.9f))
                    UiTextSkeleton(modifier = Modifier.fillMaxWidth(0.85f))
                    UiTextSkeleton(modifier = Modifier.fillMaxWidth(0.7f))
                }
            }

            item {
                UiPersonListSkeleton(
                    contentPadding = PaddingValues(
                        start = horizontalPadding
                    )
                )
            }

            item {
                UiPersonListSkeleton(
                    contentPadding = PaddingValues(
                        start = horizontalPadding
                    )
                )
            }
        }
    }
}

@UiScreenPreview
@Composable
internal fun EpisodeDetailsSkeletonScreenPreview() {
    UiShimmerProvider {
        EpisodeDetailsSkeletonScreen()
    }
}
