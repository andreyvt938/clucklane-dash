package com.digbasi9.mezloz.presentation.rules

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.digbasi9.mezloz.R
import com.digbasi9.mezloz.core.theme.AccentTerracotta
import com.digbasi9.mezloz.core.theme.BackgroundBase
import com.digbasi9.mezloz.core.theme.TextSecondary
import com.digbasi9.mezloz.core.ui.GlassCard
import com.digbasi9.mezloz.core.ui.ScreenScaffold
import com.digbasi9.mezloz.core.ui.SecondaryButton
import com.digbasi9.mezloz.core.ui.SectionTitle

private val rulesOverlay = Brush.verticalGradient(
    listOf(Color(0xE6F2EAD8), Color(0xF0E8DDC4), Color(0xFAFAF5EC))
)

@Composable
fun RulesPanel(onMenu: () -> Unit) {
    ScreenScaffold(overlay = rulesOverlay) {
        SectionTitle(
            text = stringResource(R.string.rules_title),
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 22.dp, bottom = 14.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            RuleCard(1, stringResource(R.string.rule_one))
            RuleCard(2, stringResource(R.string.rule_two))
            RuleCard(3, stringResource(R.string.rule_three))
            RuleCard(4, stringResource(R.string.rule_four))
            RuleCard(5, stringResource(R.string.rule_five))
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
private fun RuleCard(index: Int, body: String) {
    GlassCard(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(AccentTerracotta),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.rule_index, index),
                    style = MaterialTheme.typography.labelSmall,
                    color = BackgroundBase
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
    }
}
