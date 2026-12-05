package com.projekt.makyboo.ui.home

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.SubcomposeAsyncImage
import com.projekt.makyboo.R
import com.projekt.makyboo.network.model.books.BookResult

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(),
    onSearchClick : (String) -> Unit,
    onItemClick : (Int) -> Unit
) {
    val uiState by viewModel.books.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()

    val state = rememberLazyListState()

    val context = LocalContext.current

    Scaffold(
        modifier = modifier,
        topBar = {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                label = { Text("Szukaj książek lub autorów") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        if (query.isNotBlank()) {
                            onSearchClick(query)
                        } else {
                            Toast.makeText(context, "Musisz coś wpisać", Toast.LENGTH_SHORT).show()
                        }
                    }),
                leadingIcon = {
                    Icon(
                        contentDescription = null,
                        painter = painterResource(R.drawable.ic_search),
                        modifier = Modifier.size(22.dp)
                    )
                }
            )
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            uiState.error != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = uiState.error ?: "")
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = innerPadding.calculateTopPadding(),
                            bottom = innerPadding.calculateBottomPadding()
                        ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    state = state
                ) {
                    items(
                        items = uiState.books,
                        key = { item -> item.id ?: 0 },
                        contentType = { "books_list" }
                    ) { book ->
                        BookItem(
                            item = book,
                            onItemClick = onItemClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookItem(
    modifier : Modifier = Modifier,
    item : BookResult,
    onItemClick : (Int) -> Unit
) {
    val unknownArtist = stringResource(R.string.unknown_artist)

    val authors = item.authors.joinToString(", ") {
        val name = (it.name ?: unknownArtist).split(", ").reversed().joinToString(" ")
        "$name (${it.birthYear}-${it.deathYear})"
    }

    val summaries = item.summaries.firstOrNull() ?: stringResource(R.string.no_description_available)
    val cover = item.formats?.imageJpeg ?: ""

    Card(
        elevation = CardDefaults.cardElevation(1.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onItemClick(item.id ?: 0) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(width = 80.dp, height = 120.dp)
            ) {
                SubcomposeAsyncImage(
                    contentDescription = null,
                    model = cover,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = authors,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = item.title ?: "",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = summaries,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun DownloadCount(
    modifier: Modifier = Modifier,
    downloadCount : String
) {
    val color = Color(0xFF72B9FF)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            contentDescription = null,
            painter = painterResource(R.drawable.ic_download),
            modifier = Modifier.size(18.dp),
            colorFilter = ColorFilter.tint(color)
        )
        Text(
            text = downloadCount,
            fontSize = 13.sp,
            color = color
        )
    }
}

fun formatCount(count : Int) : String = when {
    count >= 1_000_000 -> "%.1f mln".format(count / 1_000_000.0)
    count >= 1_000 -> "%.1f tys".format(count / 1_000.0)
    else -> count.toString()
}