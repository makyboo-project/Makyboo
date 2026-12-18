package com.projekt.makyboo.ui.tracker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projekt.makyboo.R
import com.projekt.makyboo.tracker.ReadingTrackerStorage
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ReadingTrackerScreen(
    bookId: Int,
    bookTitle: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val storage = remember { ReadingTrackerStorage(context) }
    var readDays by remember(bookId) { mutableStateOf(storage.getReadDays(bookId)) }
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }

    val today = LocalDate.now()
    val isTodayChecked = readDays.contains(today)
    val streak = remember(readDays) { calculateStreak(readDays) }

    val polishLocale = Locale.forLanguageTag("pl-PL")
    val monthFormatter = remember { DateTimeFormatter.ofPattern("LLLL yyyy", polishLocale) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy") }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text =  stringResource(R.string.reading_tracker), fontSize = 18.sp)
                        Text(
                            text = bookTitle,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            contentDescription = null,
                            painter = painterResource(R.drawable.ic_arrow_left),
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            //statystyki
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = stringResource(R.string.days_total),
                    value = "${readDays.size}",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = stringResource(R.string.current_streak),
                    value = "$streak ${stringResource(R.string.days)}",
                    modifier = Modifier.weight(1f)
                )
            }

            //szybki przycisk na dzisiaj
            if (isTodayChecked) {
                OutlinedButton(
                    onClick = { readDays = storage.toggleDay(bookId, today) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.daily_reading_marked))
                }
            } else {
                Button(
                    onClick = { readDays = storage.toggleDay(bookId, today) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.daily_reading_mark))
                }
            }

            //kalendarz miesieczny
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) {
                            Icon(
                                contentDescription = null,
                                painter = painterResource(R.drawable.ic_arrow_tracker_left),
                            )
                        }
                        Text(
                            text = currentMonth.format(monthFormatter)
                                .replaceFirstChar { it.titlecase(polishLocale) },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) {
                            Icon(
                                contentDescription = null,
                                painter = painterResource(R.drawable.ic_arrow_right_tracker),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    //dni tygodnia
                    val weekDays = listOf("Pn", "Wt", "Śr", "Cz", "Pt", "Sb", "Nd")
                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekDays.forEach { dayName ->
                            Text(
                                text = dayName,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    //siatka dni miesiaca
                    val firstDayOfMonth = currentMonth.atDay(1)
                    val offset = firstDayOfMonth.dayOfWeek.value - 1 // Poniedziałek = 0
                    val daysInMonth = currentMonth.lengthOfMonth()
                    val totalCells = offset + daysInMonth
                    val rows = (totalCells + 6) / 7

                    for (row in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (col in 0 until 7) {
                                val cellIndex = row * 7 + col
                                val dayNumber = cellIndex - offset + 1

                                if (dayNumber in 1..daysInMonth) {
                                    val date = currentMonth.atDay(dayNumber)
                                    val isRead = readDays.contains(date)
                                    val isToday = date == today

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .padding(2.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isRead) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.surface
                                            )
                                            .then(
                                                if (isToday && !isRead) {
                                                    Modifier.border(
                                                        1.5.dp,
                                                        MaterialTheme.colorScheme.primary,
                                                        CircleShape
                                                    )
                                                } else Modifier
                                            )
                                            .clickable {
                                                readDays = storage.toggleDay(bookId, date)
                                            }
                                    ) {
                                        Text(
                                            text = dayNumber.toString(),
                                            fontSize = 13.sp,
                                            fontWeight = if (isRead || isToday) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isRead) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.calendar_mark),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            //lista ostatnich zaznaczonych dat
            if (readDays.isNotEmpty()) {
                val sortedDates = readDays.sortedDescending()
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.last_session),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    sortedDates.take(7).forEach { date ->
                        Text(
                            text = "• ${date.format(dateFormatter)}",
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = title,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

private fun calculateStreak(days: Set<LocalDate>): Int {
    if (days.isEmpty()) return 0
    val today = LocalDate.now()
    var checkDate = if (days.contains(today)) today else today.minusDays(1)
    if (!days.contains(checkDate)) return 0

    var streak = 0
    while (days.contains(checkDate)) {
        streak++
        checkDate = checkDate.minusDays(1)
    }
    return streak
}