@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.projekt.makyboo.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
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

    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }

    LaunchedEffect(status) {
        if (status is ImportStatus.Completed) onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        OnboardingBackground(modifier = Modifier.matchParentSize())

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AnimatedVisibility(
                    visible = appeared,
                    enter = fadeIn(tween(450)) + slideInVertically(tween(450)) { -it / 3 },
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.onboarding_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                Spacer(Modifier.height(32.dp))

                AnimatedContent(
                    targetState = status.toKind(),
                    transitionSpec = {
                        (fadeIn(tween(320)) + slideInVertically(tween(320)) { it / 10 }) togetherWith
                                (fadeOut(tween(180)) + slideOutVertically(tween(180)) { -it / 10 })
                    },
                    label = "onboardingContent",
                ) { kind ->
                    when (kind) {
                        ContentKind.Selection -> TierSelection(
                            selected = selected,
                            failed = status is ImportStatus.Failed,
                            visible = appeared,
                            onSelect = viewModel::select,
                            onStart = viewModel::start,
                        )

                        ContentKind.Running -> {
                            val running = status as? ImportStatus.Running
                            if (running != null) RunningStatus(running)
                        }

                        ContentKind.Done -> {
                            val completed = status as? ImportStatus.Completed
                            if (completed != null) DoneStatus(completed)
                        }
                    }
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
}

@Composable
private fun OnboardingBackground(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme

    Box(modifier = modifier) {
        FloatingShape(
            polygon = MaterialShapes.Flower,
            color = colors.primaryContainer,
            alpha = 0.55f,
            size = 220.dp,
            rotationMillis = 52_000,
            breathMillis = 9_000,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 76.dp, y = (-58).dp),
        )

        FloatingShape(
            polygon = MaterialShapes.Clover4Leaf,
            color = colors.tertiaryContainer,
            alpha = 0.50f,
            size = 210.dp,
            rotationMillis = 64_000,
            breathMillis = 11_000,
            clockwise = false,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-72).dp, y = 60.dp),
        )

        FloatingShape(
            polygon = MaterialShapes.Clover8Leaf,
            color = colors.secondaryContainer,
            alpha = 0.42f,
            size = 128.dp,
            rotationMillis = 46_000,
            breathMillis = 8_000,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 46.dp, y = (-196).dp),
        )

        FloatingShape(
            polygon = MaterialShapes.Sunny,
            color = colors.secondary,
            alpha = 0.16f,
            size = 64.dp,
            rotationMillis = 38_000,
            breathMillis = 7_000,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 12.dp, y = 88.dp),
        )

        FloatingShape(
            polygon = MaterialShapes.Flower,
            color = colors.primary,
            alpha = 0.14f,
            size = 92.dp,
            rotationMillis = 40_000,
            breathMillis = 8_500,
            clockwise = false,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 24.dp, y = (-36).dp),
        )
    }
}

@Composable
private fun FloatingShape(
    polygon: RoundedPolygon,
    color: Color,
    alpha: Float,
    size: Dp,
    rotationMillis: Int,
    breathMillis: Int,
    modifier: Modifier = Modifier,
    clockwise: Boolean = true,
) {
    val shape = polygon.toShape()
    val transition = rememberInfiniteTransition(label = "backgroundShape")

    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (clockwise) 360f else -360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = rotationMillis, easing = LinearEasing),
        ),
        label = "shapeRotation",
    )

    val scale by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = breathMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "shapeBreath",
    )

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                rotationZ = rotation
                scaleX = scale
                scaleY = scale
            }
            .background(color = color.copy(alpha = alpha), shape = shape),
    )
}

private enum class ContentKind { Selection, Running, Done }

private fun ImportStatus.toKind(): ContentKind = when (this) {
    is ImportStatus.Running -> ContentKind.Running
    is ImportStatus.Completed -> ContentKind.Done
    else -> ContentKind.Selection
}

@Composable
private fun RunningStatus(status: ImportStatus.Running) {
    val motion = MotionScheme.expressive()

    val animatedProgress by animateFloatAsState(
        targetValue = status.fraction,
        animationSpec = motion.defaultSpatialSpec<Float>(),
        label = "importProgress",
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        if (status.total > 0) {
            LinearWavyProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LoadingIndicator(modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(12.dp))
            Text(
                text = if (status.total > 0) {
                    stringResource(R.string.onboarding_working, status.done, status.total)
                } else {
                    stringResource(R.string.onboarding_preparing)
                },
            )
        }
    }
}

@Composable
private fun DoneStatus(status: ImportStatus.Completed) {
    Text(
        text = stringResource(R.string.onboarding_done, status.count),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun TierSelection(
    selected: ImportTier,
    failed: Boolean,
    visible: Boolean,
    onSelect: (ImportTier) -> Unit,
    onStart: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        ImportTier.entries.forEachIndexed { index, tier ->
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(350, delayMillis = 60 + index * 80)) +
                        slideInVertically(tween(350, delayMillis = 60 + index * 80)) { it / 4 },
            ) {
                Column {
                    TierCard(
                        tier = tier,
                        selected = tier == selected,
                        onClick = { onSelect(tier) },
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        AnimatedVisibility(
            visible = failed,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Text(
                text = stringResource(R.string.onboarding_failed),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }

        Button(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth(),
        ) {
            AnimatedContent(targetState = failed, label = "startButtonLabel") { isFailed ->
                Text(
                    text = stringResource(
                        if (isFailed) R.string.onboarding_retry else R.string.onboarding_start
                    )
                )
            }
        }
    }
}

@Composable
private fun TierCard(
    tier: ImportTier,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val motion = MotionScheme.expressive()

    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = tween(300),
        label = "tierContainerColor",
    )

    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(300),
        label = "tierContentColor",
    )

    val elevation by animateDpAsState(
        targetValue = if (selected) 6.dp else 0.dp,
        animationSpec = motion.defaultSpatialSpec<Dp>(),
        label = "tierElevation",
    )

    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.96f,
        animationSpec = motion.defaultSpatialSpec<Float>(),
        label = "tierScale",
    )

    val dotScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = motion.defaultSpatialSpec<Float>(),
        label = "tierDot",
    )

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .border(width = 2.dp, color = contentColor, shape = CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .graphicsLayer {
                            scaleX = dotScale
                            scaleY = dotScale
                        }
                        .background(contentColor, CircleShape),
                )
            }

            Spacer(Modifier.width(12.dp))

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
                    color = contentColor.copy(alpha = 0.75f),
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