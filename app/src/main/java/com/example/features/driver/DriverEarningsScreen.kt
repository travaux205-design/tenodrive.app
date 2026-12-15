package com.example.features.driver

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.data.Za2zo2aRepository
import com.example.core.l10n.strings
import com.example.core.model.DailyEarning
import com.example.core.model.DriverEarnings
import com.example.features.history.TripHistoryListContent
import com.example.ui.components.Za2zo2aTopBar
import com.example.ui.theme.Za2zo2aColors
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverEarningsScreen(
    repo: Za2zo2aRepository,
    onNavigateTab: (Int) -> Unit,
    onOpenWithdraw: () -> Unit
) {
    val s = strings
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    var weekOffset by remember { mutableIntStateOf(0) }
    var earnings by remember { mutableStateOf<DriverEarnings?>(null) }
    var selectedDay by remember { mutableStateOf<DailyEarning?>(null) }
    val driverBalance by repo.driverBalanceFlow.collectAsStateWithLifecycle()

    LaunchedEffect(weekOffset) {
        earnings = repo.getDriverEarnings(weekOffset)
        repo.getDriverBalance()
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { Za2zo2aTopBar(title = s.driverEarningsTitle) },
        bottomBar = { DriverBottomNav(selectedTab = 1, onSelectTab = onNavigateTab) }
    ) { padding ->
        val data = earnings
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (data != null) {
                item {
                    // Driver Account Credit & Cash Collected Hero Card
                    Surface(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(listOf(Za2zo2aColors.Primary, Za2zo2aColors.PrimaryDark))
                                )
                                .padding(22.dp)
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = s.driverAccountCredit,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White.copy(alpha = 0.85f),
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "${String.format(Locale.US, "%.2f", driverBalance.platformBalance)} ${driverBalance.currency}",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Button(
                                        onClick = onOpenWithdraw,
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White,
                                            contentColor = Za2zo2aColors.Primary
                                        ),
                                        modifier = Modifier.testTag("driver_withdraw_button")
                                    ) {
                                        Text(s.driverRechargeAccount, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "${s.driverCashCollectedToday}: ${String.format(Locale.US, "%.2f", driverBalance.pendingBalance)} ${driverBalance.currency} · ${s.driverCommissionRateBadge}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }

                item {
                    // Weekly Pulse Interactive Bar Chart
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Text(s.driverWeeklyPulse, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${data.weekStart} → ${data.weekEnd}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row {
                                    IconButton(onClick = { weekOffset++ }) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous week")
                                    }
                                    IconButton(onClick = { if (weekOffset > 0) weekOffset-- }, enabled = weekOffset > 0) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next week")
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            val maxAmt = (data.weeklyBreakdown.maxOfOrNull { it.amount } ?: 1.0).coerceAtLeast(1.0)
                            Row(
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom,
                                modifier = Modifier.fillMaxWidth().height(150.dp)
                            ) {
                                data.weeklyBreakdown.forEach { day ->
                                    val barFraction = (day.amount / maxAmt).toFloat().coerceIn(0.08f, 1f)
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { selectedDay = day }
                                            .padding(horizontal = 4.dp)
                                    ) {
                                        Text(
                                            text = "${day.amount.toInt()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(22.dp)
                                                .height((104f * barFraction).dp)
                                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = day.day,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        EarningMetricCard(if (isRtl) "إجمالي الأسبوع" else "Week Total", "${data.totalEarnings.toInt()} MAD", Modifier.weight(1f))
                        EarningMetricCard(if (isRtl) "الرحلات" else "Trips", "${data.totalTrips}", Modifier.weight(1f))
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        EarningMetricCard(if (isRtl) "متوسط الأجرة" else "Avg Fare", "${String.format(Locale.US, "%.1f", data.avgFare)} MAD", Modifier.weight(1f))
                        EarningMetricCard(if (isRtl) "الإجمالي الكلي" else "Lifetime", "${data.totalLifetime.toInt()} MAD", Modifier.weight(1f))
                    }
                }
            }
        }
    }

    selectedDay?.let { day ->
        ModalBottomSheet(onDismissRequest = { selectedDay = null }) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                Text("${day.day} (${day.date})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${String.format(Locale.US, "%.2f", day.amount)} MAD",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(if (isRtl) "${day.trips} رحلات مكتملة" else "${day.trips} completed trips", style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun EarningMetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun DriverTripsScreen(
    repo: Za2zo2aRepository,
    onNavigateTab: (Int) -> Unit,
    onTripClick: (String) -> Unit
) {
    val s = strings
    val trips by androidx.compose.runtime.produceState(initialValue = repo.historyFlow.value) {
        value = repo.getTripHistory()
    }
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { Za2zo2aTopBar(title = s.driverNavTrips) },
        bottomBar = { DriverBottomNav(selectedTab = 2, onSelectTab = onNavigateTab) }
    ) { padding ->
        TripHistoryListContent(
            trips = trips,
            onTripClick = onTripClick,
            modifier = Modifier.padding(padding)
        )
    }
}
