@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.projekt.makyboo.ui.home

import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.projekt.makyboo.R
import com.projekt.makyboo.network.model.books.BookResult

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(),
    onSearchClick: (String) -> Unit,
    onItemClick: (Int) -> Unit,
) {
    val uiState by viewModel.books.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        HomeBackground(modifier = Modifier.matchParentSize())

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            topBar = {
                HomeHeader(
                    query = query,
                    onQueryChange = viewModel::onQueryChange,
                    onSearch = {
                        if (query.isNotBlank()) {
                            onSearchClick(query)
                        } else {
                            Toast.makeText(context, "Musisz coś wpisać", Toast.LENGTH_SHORT).show()
                        }
                    },
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                when {
                    uiState.isLoading && uiState.books.isEmpty() -> LoadingState()

                    uiState.error != null -> ErrorState(
                        message = uiState.error.orEmpty(),
                    )

                    else -> BookList(
                        books = uiState.books,
                        isLoading = uiState.isLoading,
                        onItemClick = onItemClick,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.onboarding_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Szukaj książek lub autorów") },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
                unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch() }),
            leadingIcon = {
                Icon(
                    contentDescription = null,
                    painter = painterResource(R.drawable.ic_search),
                    modifier = Modifier.size(22.dp),
                )
            },
        )
    }
}

@Composable
private fun BookList(
    books: List<BookResult>,
    isLoading: Boolean,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        state = rememberLazyListState(),
        contentPadding = PaddingValues(
            start = 20.dp,
            top = 4.dp,
            end = 20.dp,
            bottom = 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (isLoading) {
            item(key = "refresh_indicator") {
                LinearWavyProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        items(
            items = books,
            key = { item -> item.id ?: 0 },
            contentType = { "books_list" },
        ) { book ->
            BookItem(
                item = book,
                onItemClick = onItemClick,
            )
        }
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        LoadingIndicator(modifier = Modifier.size(48.dp))
    }
}

@Composable
private fun ErrorState(
    message: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = message,
                modifier = Modifier.padding(20.dp),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
fun BookItem(
    modifier: Modifier = Modifier,
    item: BookResult,
    onItemClick: (Int) -> Unit,
) {
    val unknownArtist = stringResource(R.string.unknown_artist)
    val authors = formatAuthors(item, unknownArtist)

    Card(
        onClick = { onItemClick(item.id ?: 0) },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BookCover(
                coverUrl = item.formats?.imageJpeg,
                modifier = Modifier.size(width = 64.dp, height = 96.dp),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = item.title.orEmpty().ifBlank { "—" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = authors,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                val downloads = item.downloadCount ?: 0
                if (downloads > 0) {
                    DownloadCount(
                        modifier = Modifier.padding(top = 2.dp),
                        downloadCount = formatCount(downloads),
                    )
                }
            }
        }
    }
}

@Composable
private fun BookCover(
    coverUrl: String?,
    modifier: Modifier = Modifier,
) {
    val shape = MaterialShapes.Cookie4Sided.toShape()
    val placeholderColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val errorColor = MaterialTheme.colorScheme.primaryContainer

    AsyncImage(
        model = coverUrl,
        contentDescription = null,
        modifier = modifier
            .clip(shape)
            .background(placeholderColor),
        contentScale = ContentScale.Crop,
        placeholder = ColorPainter(placeholderColor),
        error = ColorPainter(errorColor),
    )
}

@Composable
fun DownloadCount(
    modifier: Modifier = Modifier,
    downloadCount: String,
) {
    val color = MaterialTheme.colorScheme.primary

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            contentDescription = null,
            painter = painterResource(R.drawable.ic_download),
            modifier = Modifier.size(16.dp),
            colorFilter = ColorFilter.tint(color),
        )
        Text(
            text = downloadCount,
            style = MaterialTheme.typography.labelMedium,
            color = color,
        )
    }
}

fun formatCount(count: Int): String = when {
    count >= 1_000_000 -> "%.1f mln".format(count / 1_000_000.0)
    count >= 1_000 -> "%.1f tys".format(count / 1_000.0)
    else -> count.toString()
}

private fun formatAuthors(item: BookResult, unknownArtist: String): String =
    item.authors.joinToString(", ") { author ->
        val rawName = author.name ?: unknownArtist
        val name = rawName.split(", ").reversed().joinToString(" ")

        when {
            author.birthYear != null && author.deathYear != null ->
                "$name (${author.birthYear}–${author.deathYear})"

            author.birthYear != null -> "$name (${author.birthYear}–)"
            author.deathYear != null -> "$name (–${author.deathYear})"
            else -> name
        }
    }.ifBlank { unknownArtist }

@Composable
private fun HomeBackground(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme

    Box(modifier = modifier) {
        FloatingShape(
            polygon = MaterialShapes.Flower,
            color = colors.primaryContainer,
            alpha = 0.40f,
            size = 190.dp,
            rotationMillis = 58_000,
            breathMillis = 10_000,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 64.dp, y = (-48).dp),
        )

        FloatingShape(
            polygon = MaterialShapes.Clover4Leaf,
            color = colors.tertiaryContainer,
            alpha = 0.34f,
            size = 210.dp,
            rotationMillis = 70_000,
            breathMillis = 12_000,
            clockwise = false,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-80).dp, y = 56.dp),
        )

        FloatingShape(
            polygon = MaterialShapes.Sunny,
            color = colors.secondary,
            alpha = 0.14f,
            size = 68.dp,
            rotationMillis = 40_000,
            breathMillis = 8_000,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 28.dp, y = (-120).dp),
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
    val transition = rememberInfiniteTransition(label = "homeBackgroundShape")

    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (clockwise) 360f else -360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = rotationMillis, easing = LinearEasing),
        ),
        label = "homeShapeRotation",
    )

    val scale by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = breathMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "homeShapeBreath",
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