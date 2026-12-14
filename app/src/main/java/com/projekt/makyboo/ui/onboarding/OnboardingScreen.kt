package com.projekt.makyboo.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.projekt.makyboo.MakybooApp
import com.projekt.makyboo.R
import com.projekt.makyboo.data.import.ImportStatus
import com.projekt.makyboo.data.import.ImportTier
import java.text.NumberFormat

@Composable
fun OnboardingScreen(
    modifier: Modifier = Modifier,
    onFinished: () -> Unit,
) {
    val app = LocalContext.current.applicationContext as MakybooApp
    val viewModel: OnboardingViewModel = viewModel {
        OnboardingViewModel(app.container.importManager)
    }

    val status by viewModel.status.collectAsStateWithLifecycle()
    val selected by viewModel.selected.collectAsStateWithLifecycle()

    LaunchedEffect(status) {
        if (status is ImportStatus.Completed) onFinished()
    }

    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Makyboo",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.onboarding_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(32.dp))

            when (val current = status) {
                is ImportStatus.Running -> RunningStatus(current)
                is ImportStatus.Completed -> Text(
                    text = stringResource(R.string.onboarding_done, current.count)
                )
                else -> TierSelection(
                    selected = selected,
                    failed = status is ImportStatus.Failed,
                    onSelect = viewModel::select,
                    onStart = viewModel::start,
                )
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.onboarding_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun RunningStatus(status: ImportStatus.Running) {
    if (status.total > 0) {
        LinearProgressIndicator(
            progress = { status.fraction },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Text(text = stringResource(R.string.onboarding_working, status.done, status.total))
    } else {
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        Text(text = stringResource(R.string.onboarding_preparing))
    }
}

@Composable
private fun TierSelection(
    selected: ImportTier,
    failed: Boolean,
    onSelect: (ImportTier) -> Unit,
    onStart: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        ImportTier.entries.forEach { tier ->
            TierCard(
                tier = tier,
                selected = tier == selected,
                onClick = { onSelect(tier) },
            )
            Spacer(Modifier.height(10.dp))
        }

        if (failed) {
            Text(
                text = stringResource(R.string.onboarding_failed),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(12.dp))
        }

        Button(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(
                    if (failed) R.string.onboarding_retry else R.string.onboarding_start
                )
            )
        }
    }
}

@Composable
private fun TierCard(
    tier: ImportTier,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = stringResource(tier.titleRes()),
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = stringResource(
                        R.string.onboarding_tier_count,
                        NumberFormat.getIntegerInstance().format(tier.expected),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun ImportTier.titleRes(): Int = when (this) {
    ImportTier.SMALL -> R.string.onboarding_tier_small
    ImportTier.MEDIUM -> R.string.onboarding_tier_medium
    ImportTier.FULL -> R.string.onboarding_tier_full
}