package com.digbasi9.mezloz.presentation.collection

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.digbasi9.mezloz.R
import com.digbasi9.mezloz.core.di.ServiceLocator
import com.digbasi9.mezloz.core.theme.TextMuted
import com.digbasi9.mezloz.core.theme.TextPrimary
import com.digbasi9.mezloz.core.ui.EmptyState
import com.digbasi9.mezloz.core.ui.GlassCard
import com.digbasi9.mezloz.core.ui.ScreenScaffold
import com.digbasi9.mezloz.core.ui.SecondaryButton
import com.digbasi9.mezloz.core.ui.SectionTitle
import com.digbasi9.mezloz.data.sample.SampleData
import com.digbasi9.mezloz.domain.model.RouteBookEntry
import com.digbasi9.mezloz.domain.model.StampType

private val collectionOverlay = Brush.verticalGradient(
    listOf(Color(0xE6E8DDC4), Color(0xF0F2EAD8), Color(0xFAD8C9A8))
)

@Composable
fun CollectionPanel(onMenu: () -> Unit) {
    val collectionViewModel: CollectionViewModel = viewModel(factory = ServiceLocator.factory)
    val state by collectionViewModel.state.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        collectionViewModel.refresh()
        onDispose { }
    }

    ScreenScaffold(overlay = collectionOverlay) {
        SectionTitle(
            text = stringResource(R.string.collection_title),
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 22.dp, bottom = 14.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            if (state.total == 0) {
                EmptyState(message = stringResource(R.string.collection_empty))
            } else {
                state.entries.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { entry ->
                            StampTile(
                                entry = entry,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (row.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        SecondaryButton(
            text = stringResource(R.string.menu),
            onClick = onMenu,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        )
    }
}

@Composable
private fun StampTile(
    entry: RouteBookEntry,
    modifier: Modifier = Modifier
) {
    val profile = SampleData.routeBook.firstOrNull { item -> item.type == entry.type }
    val tint = Color(profile?.tint ?: 0xFFD97B4D)
    val collected = entry.count > 0

    GlassCard(
        shape = RoundedCornerShape(16.dp),
        borderColor = tint.copy(alpha = 0.45f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(R.drawable.sprite_3),
                    contentDescription = stringResource(R.string.cd_stamp),
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(tint, BlendMode.Modulate),
                    modifier = Modifier
                        .size(40.dp)
                        .graphicsLayer { alpha = if (collected) 1f else 0.18f }
                )
            }
            Text(
                text = stampLabel(entry.type),
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 10.dp)
            )
            if (collected) {
                Text(
                    text = stringResource(R.string.collection_count, entry.count),
                    style = MaterialTheme.typography.displaySmall,
                    color = tint,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            } else {
                Text(
                    text = stringResource(R.string.collection_not_stamped),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun stampLabel(type: StampType): String = when (type) {
    StampType.RED_BARN -> stringResource(R.string.stamp_red_barn)
    StampType.MILL_CREEK -> stringResource(R.string.stamp_mill_creek)
    StampType.HAY_ROW -> stringResource(R.string.stamp_hay_row)
    StampType.DUSK_FENCE -> stringResource(R.string.stamp_dusk_fence)
    StampType.LANE_END -> stringResource(R.string.stamp_lane_end)
}
