package com.example.features.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.data.Za2zo2aRepository
import com.example.core.l10n.strings
import com.example.core.model.TripHistoryItem
import com.example.features.home.RiderBottomBar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.Za2zo2aTopBar
import com.example.ui.theme.Za2zo2aColors
import java.util.Locale

@Composable
fun TripHistoryScreen(
    repo: Za2zo2aRepository,
    onNavigateTab: (Int) -> Unit,
    onTripClick: (String) -> Unit
) {
    val s = strings
    val trips by repo.historyFlow.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        repo.getTripHistory()
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { Za2zo2aTopBar(title = s.historyTitle) },
        bottomBar = { RiderBottomBar(selectedTab = 1, onSelectTab = onNavigateTab) }
    ) { padding ->
        TripHistoryListContent(
            trips = trips,
            onTripClick = onTripClick,
            modifier = Modifier.padding(padding)
        )
    }
}

@Composable
fun TripHistoryListContent(
    trips: List<TripHistoryItem>,
    onTripClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = strings
    if (trips.isEmpty()) {
        EmptyStateView(
            icon = Icons.Filled.History,
            title = s.historyEmptyTitle,
            subtitle = s.historyEmptyMessage,
            modifier = modifier.fillMaxSize()
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = modifier.fillMaxSize()
        ) {
            item {
                Text(
                    text = s.historyRecentTrips,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(trips, key = { it.id }) { trip ->
                TripHistoryCard(trip = trip, onClick = { onTripClick(trip.id) })
            }
        }
    }
}

@Composable
fun TripHistoryCard(
    trip: TripHistoryItem,
    onClick: () -> Unit
) {
    val s = strings
    val statusColor = if (trip.isCancelled) Za2zo2aColors.Error else Za2zo2aColors.Success
    val statusText = if (trip.isCancelled) s.tdCancelled else s.tdCompleted

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("trip_history_card_${trip.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${trip.date} · ${trip.time}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = statusColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = statusText,
                            color = statusColor,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${String.format(Locale.US, "%.2f", trip.price)} MAD",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Za2zo2aColors.Primary)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = trip.pickup,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Za2zo2aColors.DarkRed)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = trip.dropoff,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
