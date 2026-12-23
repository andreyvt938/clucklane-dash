package com.digbasi9.mezloz.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.digbasi9.mezloz.R
import com.digbasi9.mezloz.core.di.ServiceLocator
import com.digbasi9.mezloz.core.theme.AccentSage
import com.digbasi9.mezloz.core.theme.AccentTerracotta
import com.digbasi9.mezloz.core.theme.BackgroundBase
import com.digbasi9.mezloz.core.theme.SurfaceOat
import com.digbasi9.mezloz.core.theme.SurfaceWheat
import com.digbasi9.mezloz.core.theme.TextMuted
import com.digbasi9.mezloz.core.theme.TextPrimary
import com.digbasi9.mezloz.core.theme.TextSecondary
import com.digbasi9.mezloz.core.ui.GlassCard
import com.digbasi9.mezloz.core.ui.ScreenScaffold
import com.digbasi9.mezloz.core.ui.SecondaryButton
import com.digbasi9.mezloz.core.ui.SectionTitle
import com.digbasi9.mezloz.domain.model.SweepSpeed
import com.digbasi9.mezloz.presentation.dialog.ResetRouteBookDialog

private val settingsOverlay = Brush.verticalGradient(
    listOf(Color(0xE6FAF5EC), Color(0xF0E8DDC4), Color(0xFAF2EAD8))
)

@Composable
fun SettingsPanel(onMenu: () -> Unit) {
    val settingsViewModel: SettingsViewModel = viewModel(factory = ServiceLocator.factory)
    val state by settingsViewModel.state.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        settingsViewModel.refresh()
        onDispose { }
    }

    ScreenScaffold(overlay = settingsOverlay) {
        SectionTitle(
            text = stringResource(R.string.settings_title),
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 22.dp, bottom = 14.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            GlassCard(
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.settings_sweep),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = stringResource(R.string.settings_sweep_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextMuted,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SpeedChoice(
                            label = stringResource(R.string.speed_slow),
                            selected = state.sweepSpeed == SweepSpeed.SLOW,
                            onSelect = { settingsViewModel.selectSpeed(SweepSpeed.SLOW) },
                            modifier = Modifier.weight(1f)
                        )
                        SpeedChoice(
                            label = stringResource(R.string.speed_normal),
                            selected = state.sweepSpeed == SweepSpeed.NORMAL,
                            onSelect = { settingsViewModel.selectSpeed(SweepSpeed.NORMAL) },
                            modifier = Modifier.weight(1f)
                        )
                        SpeedChoice(
                            label = stringResource(R.string.speed_fast),
                            selected = state.sweepSpeed == SweepSpeed.FAST,
                            onSelect = { settingsViewModel.selectSpeed(SweepSpeed.FAST) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            GlassCard(
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_aim),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(R.string.settings_aim_hint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextMuted,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    val switchState = if (state.aimGuide) {
                        stringResource(R.string.state_on)
                    } else {
                        stringResource(R.string.state_off)
                    }
                    Switch(
                        checked = state.aimGuide,
                        onCheckedChange = { enabled -> settingsViewModel.toggleAimGuide(enabled) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = BackgroundBase,
                            checkedTrackColor = AccentSage,
                            uncheckedThumbColor = TextMuted,
                            uncheckedTrackColor = SurfaceOat,
                            uncheckedBorderColor = SurfaceWheat
                        ),
                        modifier = Modifier.semantics { stateDescription = switchState }
                    )
                }
            }

            SecondaryButton(
                text = stringResource(R.string.settings_reset),
                onClick = { settingsViewModel.askReset() },
                modifier = Modifier.fillMaxWidth()
            )
        }

        SecondaryButton(
            text = stringResource(R.string.menu),
            onClick = onMenu,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        )
    }

    if (state.confirmReset) {
        ResetRouteBookDialog(
            onConfirm = { settingsViewModel.confirmReset() },
            onDismiss = { settingsViewModel.dismissReset() }
        )
    }
}

@Composable
private fun SpeedChoice(
    label: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    SecondaryButton(
        text = label,
        onClick = onSelect,
        selected = selected,
        modifier = modifier.semantics { stateDescription = label }
    )
}
