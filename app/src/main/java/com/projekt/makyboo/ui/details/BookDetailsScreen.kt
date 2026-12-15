package com.projekt.makyboo.ui.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.SubcomposeAsyncImage
import com.projekt.makyboo.R
import com.projekt.makyboo.database.MakybooDatabase
import com.projekt.makyboo.database.SavedBookEntity
import com.projekt.makyboo.tracker.ReadingTrackerStorage
import com.projekt.makyboo.ui.home.DownloadCount
import com.projekt.makyboo.ui.home.formatCount
import java.time.LocalDate
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BookDetailsScreen(
    bookId: Int,
    onBack: () -> Unit,
    onOpenTracker: (Int, String) -> Unit,
    onOpenSavedBooks: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BookDetailsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    //baza danych
    val dao = remember { MakybooDatabase.getInstance(context).savedBookDao() }
    val isBookSaved by dao.isBookSaved(bookId).collectAsStateWithLifecycle(initialValue = false)

    //tracker czytania
    val storage = remember { ReadingTrackerStorage(context) }
    var readDays by remember(bookId) { mutableStateOf(storage.getReadDays(bookId)) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, bookId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                readDays = storage.getReadDays(bookId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(bookId) {
        viewModel.loadBook(bookId)
        readDays = storage.getReadDays(bookId)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Szczegóły książki") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text(
                            text = "←",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    TextButton(onClick = onOpenSavedBooks) {
                        Text("Zapisane", fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = uiState.error ?: "Wystąpił błąd")
                }
            }

            uiState.book != null -> {
                val book = uiState.book!!
                val unknownArtist = stringResource(R.string.unknown_artist)
                val today = LocalDate.now()
                val isTodayChecked = readDays.contains(today)

                val authors = if (book.authors.isEmpty()) {
                    unknownArtist
                } else {
                    book.authors.joinToString("\n") {
                        val name = (it.name ?: unknownArtist).split(", ").reversed().joinToString(" ")
                        val years = if (it.birthYear != null || it.deathYear != null) {
                            " (${it.birthYear ?: "?"}-${it.deathYear ?: "?"})"
                        } else ""
                        "$name$years"
                    }
                }

                val summary = book.summaries.firstOrNull()
                    ?: stringResource(R.string.no_description_available)
                val cover = book.formats?.imageJpeg ?: ""

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    //gora      okadka tytul autor pobrania
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(2.dp),
                            modifier = Modifier.size(width = 120.dp, height = 180.dp)
                        ) {
                            SubcomposeAsyncImage(
                                model = cover,
                                contentDescription = book.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = book.title ?: "Brak tytułu",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = authors,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (book.languages.isNotEmpty()) {
                                Text(
                                    text = "Język: ${book.languages.joinToString(", ") { it.uppercase() }}",
                                    fontSize = 13.sp
                                )
                            }

                            book.downloadCount?.let { count ->
                                DownloadCount(downloadCount = formatCount(count))
                            }
                        }
                    }

                    //zapisywanie do bazy
                    if (isBookSaved) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    dao.deleteBookById(bookId)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("★ Zapisano w bazie (kliknij, aby usunąć)")
                        }
                    } else {
                        Button(
                            onClick = {
                                scope.launch {
                                    dao.insertBook(
                                        SavedBookEntity(
                                            id = bookId,
                                            title = book.title ?: "Brak tytułu",
                                            authors = authors.replace("\n", ", "),
                                            coverUrl = cover,
                                            summary = summary,
                                            languages = book.languages.joinToString(", "),
                                            downloadCount = book.downloadCount ?: 0
                                        )
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Zapisz książkę w bazie")
                        }
                    }

                    //tracker czytania
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Tracker czytania",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Dni z książką: ${readDays.size}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            if (isTodayChecked) {
                                OutlinedButton(
                                    onClick = { readDays = storage.toggleDay(bookId, today) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("✓ Przeczytane dzisiaj")
                                }
                            } else {
                                Button(
                                    onClick = { readDays = storage.toggleDay(bookId, today) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Zaznacz dzisiejsze czytanie")
                                }
                            }

                            OutlinedButton(
                                onClick = { onOpenTracker(bookId, book.title ?: "Książka") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Otwórz kalendarz dni")
                            }
                        }
                    }

                    HorizontalDivider()

                    //opis
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Opis",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = summary,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    }

                    //kategorie
                    if (book.subjects.isNotEmpty()) {
                        HorizontalDivider()
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Tematyka",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                book.subjects.forEach { subject ->
                                    AssistChip(
                                        onClick = { },
                                        label = { Text(text = subject, fontSize = 12.sp) }
                                    )
                                }
                            }
                        }
                    }

                    //bookshelvy
                    if (book.bookshelves.isNotEmpty()) {
                        HorizontalDivider()
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Kategorie",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            book.bookshelves.forEach { shelf ->
                                Text(
                                    text = "• $shelf",
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}