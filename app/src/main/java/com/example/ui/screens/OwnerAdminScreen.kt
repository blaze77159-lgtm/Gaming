package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ActivityEvent
import com.example.data.AppSettings
import com.example.data.BlazeCatalog
import com.example.data.BlazeUser
import com.example.data.Community
import com.example.data.GameItem
import com.example.data.ModerationReport
import com.example.data.TopUpOrder
import com.example.ui.components.BlazeCard
import com.example.ui.components.BlazeEmptyState
import com.example.ui.components.BlazeGradientButton
import com.example.ui.components.BlazePillBadge
import com.example.ui.components.StatBarChart
import com.example.ui.components.formatShortTime
import com.example.ui.theme.CrimsonPulse
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun OwnerAdminDashboardScreen(
    users: List<BlazeUser>,
    games: List<GameItem>,
    communities: List<Community>,
    orders: List<TopUpOrder>,
    reports: List<ModerationReport>,
    events: List<ActivityEvent>,
    settings: AppSettings,
    onSeedGames: () -> Unit,
    onSaveGame: (String?, String, String, String, String, String, Boolean, Boolean, String) -> Unit,
    onSetUserStatus: (String, String) -> Unit,
    onResolveReport: (String, String, String) -> Unit,
    onReconcileOrder: (TopUpOrder, String, String) -> Unit,
    onSendAnnouncement: (String, String, String) -> Unit,
    onSaveSettings: (String, String, String, Boolean, Boolean, List<String>) -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Players", "Analytics", "Games", "Moderation", "Payments", "Alerts", "Config")

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = NeonPurple.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = NeonPurple)
                Column {
                    Text("OWNER ADMIN MODE", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("Server-verified access for blaze77159@gmail.com only", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                }
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = ObsidianCard,
            contentColor = NeonPurple,
            edgePadding = 12.dp,
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, style = MaterialTheme.typography.labelLarge) },
                )
            }
        }

        when (selectedTab) {
            0 -> AdminOverviewTab(users, games, communities, orders, reports, events)
            1 -> AdminPlayersTab(users, onSetUserStatus)
            2 -> AdminAnalyticsTab(events, users)
            3 -> AdminGamesTab(games, onSeedGames, onSaveGame)
            4 -> AdminModerationTab(reports, onResolveReport)
            5 -> AdminPaymentsTab(orders, onReconcileOrder)
            6 -> AdminAlertsTab(onSendAnnouncement)
            else -> AdminConfigTab(settings, games, onSaveSettings)
        }
    }
}

@Composable
private fun AdminOverviewTab(
    users: List<BlazeUser>,
    games: List<GameItem>,
    communities: List<Community>,
    orders: List<TopUpOrder>,
    reports: List<ModerationReport>,
    events: List<ActivityEvent>,
) {
    val activeCount = users.count { it.status == "ACTIVE" }
    val openReports = reports.count { it.status == "OPEN" }
    val fulfilledRevenue = orders.filter { it.status == "FULFILLED" || it.status == "VERIFIED" }.sumOf { it.priceInr }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Total Users", users.size.toString(), NeonPurple, Modifier.weight(1f))
                KpiCard("Active Users", activeCount.toString(), CyberEmerald, Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Communities", communities.size.toString(), ElectricBlue, Modifier.weight(1f))
                KpiCard("Open Reports", openReports.toString(), CrimsonPulse, Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Games", games.size.toString(), SolarAmber, Modifier.weight(1f))
                KpiCard("Revenue (INR)", String.format(Locale.US, "₹%.0f", fulfilledRevenue), CyberEmerald, Modifier.weight(1f))
            }
        }
        item {
            BlazeCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                Text("Platform Activity Pulse", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Spacer(Modifier.height(10.dp))
                StatBarChart(
                    bars = listOf(
                        "Users" to users.size.toFloat(),
                        "Games" to games.size.toFloat(),
                        "Orders" to orders.size.toFloat(),
                        "Events" to events.size.toFloat(),
                    )
                )
            }
        }
    }
}

@Composable
private fun KpiCard(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    BlazeCard(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Spacer(Modifier.height(6.dp))
        Text(value, style = MaterialTheme.typography.displayMedium, color = color)
    }
}

@Composable
private fun AdminPlayersTab(
    users: List<BlazeUser>,
    onSetUserStatus: (String, String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(users, query) {
        users.filter {
            query.isBlank() || it.username.contains(query, true) || it.blazeId.contains(query, true) || it.email.contains(query, true)
        }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search users by name, BLAZE ID, or email") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NeonPurple) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        items(filtered, key = { it.userId }) { u ->
            BlazeCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(u.username, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("${u.blazeId} • ${u.email}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text("Joined: ${formatShortTime(u.createdAt)}", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                    }
                    BlazePillBadge(u.status, if (u.status == "ACTIVE") CyberEmerald else CrimsonPulse)
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { onSetUserStatus(u.userId, "ACTIVE") }) { Text("Restore", color = CyberEmerald) }
                    TextButton(onClick = { onSetUserStatus(u.userId, "RESTRICTED") }) { Text("Restrict", color = SolarAmber) }
                    TextButton(onClick = { onSetUserStatus(u.userId, "SUSPENDED") }) { Text("Suspend", color = CrimsonPulse) }
                }
            }
        }
    }
}

@Composable
private fun AdminAnalyticsTab(
    events: List<ActivityEvent>,
    users: List<BlazeUser>,
) {
    val grouped = remember(events) {
        events.groupingBy { it.eventType }.eachCount()
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ElectricBlue.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    "Privacy-transparent analytics: Tracks only opt-in in-app BLAZE GAMING actions. Never tracks external device apps, private DMs, mic, or camera.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
        item {
            BlazeCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                Text("In-App Events Breakdown", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Spacer(Modifier.height(10.dp))
                StatBarChart(
                    bars = listOf(
                        "Opens" to (grouped["APP_OPEN"] ?: 0).toFloat(),
                        "Games" to (grouped["GAME_SELECTED"] ?: 0).toFloat(),
                        "Chats" to (grouped["CHAT_SENT"] ?: 0).toFloat(),
                        "Calls" to (grouped["CALL_JOINED"] ?: 0).toFloat(),
                    )
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Opted-in users: ${users.count { it.activitySharingEnabled }} / ${users.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberEmerald,
                )
            }
        }
        items(events.take(25), key = { it.id }) { ev ->
            BlazeCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${ev.eventType.replace("_", " ")} • ${ev.targetLabel}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    Text(formatShortTime(ev.createdAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            }
        }
    }
}

@Composable
private fun AdminGamesTab(
    games: List<GameItem>,
    onSeedGames: () -> Unit,
    onSaveGame: (String?, String, String, String, String, String, Boolean, Boolean, String) -> Unit,
) {
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                BlazeGradientButton(
                    text = "Add Game",
                    icon = Icons.Default.Games,
                    onClick = { showAdd = true },
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onSeedGames, modifier = Modifier.padding(top = 4.dp)) {
                    Text("Seed 12 Default Games", color = ElectricBlue)
                }
            }
        }
        if (games.isEmpty()) {
            item {
                BlazeEmptyState(
                    icon = Icons.Default.Games,
                    title = "No custom games in Firestore yet",
                    message = "Tap 'Seed 12 Default Games' to populate the live game catalog.",
                    actionText = "Seed Catalog",
                    onAction = onSeedGames,
                )
            }
        } else {
            items(games, key = { it.id }) { g ->
                BlazeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(g.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("${BlazeCatalog.categoryLabel(g.category)} • ${g.currencyName} • ${g.statsProviderStatus}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                        Switch(
                            checked = g.enabled,
                            onCheckedChange = { enabled ->
                                onSaveGame(g.id, g.title, g.category, g.tagline, g.coverKey, g.currencyName, enabled, g.featured, g.statsProviderStatus)
                            },
                        )
                    }
                }
            }
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var tagline by remember { mutableStateOf("") }
        var currency by remember { mutableStateOf("Credits") }
        var category by remember { mutableStateOf("ACTION") }
        var cover by remember { mutableStateOf("ARENA") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            containerColor = ObsidianCardElevated,
            title = { Text("Add Game", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Game Title") }, singleLine = true)
                    OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Tagline") }, singleLine = true)
                    OutlinedTextField(value = currency, onValueChange = { currency = it }, label = { Text("Currency Name") }, singleLine = true)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("BATTLE_ROYALE", "SHOOTER", "SANDBOX", "OPEN_WORLD", "MOBA").forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.take(8)) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("BR", "FPS", "SANDBOX", "ARENA").forEach { k ->
                            FilterChip(selected = cover == k, onClick = { cover = k }, label = { Text(k) })
                        }
                    }
                }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } },
            confirmButton = {
                BlazeGradientButton(
                    text = "Save",
                    enabled = title.trim().length >= 2,
                    onClick = {
                        onSaveGame(null, title, category, tagline.ifBlank { title }, cover, currency, true, false, "UNAVAILABLE")
                        showAdd = false
                    },
                )
            },
        )
    }
}

@Composable
private fun AdminModerationTab(
    reports: List<ModerationReport>,
    onResolveReport: (String, String, String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (reports.isEmpty()) {
            item {
                BlazeEmptyState(icon = Icons.Default.AdminPanelSettings, title = "Clean moderation queue", message = "No user or content reports submitted.")
            }
        } else {
            items(reports, key = { it.id }) { rep ->
                var note by remember { mutableStateOf(rep.adminNote) }
                BlazeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${rep.targetType} • ${rep.reason}", style = MaterialTheme.typography.titleMedium, color = TextPrimary, modifier = Modifier.weight(1f))
                        BlazePillBadge(rep.status, if (rep.status == "RESOLVED") CyberEmerald else SolarAmber)
                    }
                    Text("From: ${rep.reporterName} • Ref: ${rep.targetId}", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                    Text(rep.details, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Moderation note") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { onResolveReport(rep.id, "RESOLVED", note) }) { Text("Resolve", color = CyberEmerald) }
                        TextButton(onClick = { onResolveReport(rep.id, "DISMISSED", note) }) { Text("Dismiss", color = TextMuted) }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminPaymentsTab(
    orders: List<TopUpOrder>,
    onReconcileOrder: (TopUpOrder, String, String) -> Unit,
) {
    val totalGross = orders.filter { it.status == "FULFILLED" || it.status == "VERIFIED" }.sumOf { it.priceInr }
    val commission = totalGross * 0.05

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            BlazeCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                Text("Payment Reconciliation", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Text(
                    "Orders: ${orders.size} • Fulfilled: ${orders.count { it.status == "FULFILLED" }} • Pending: ${orders.count { it.status == "PENDING_PAYMENT" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
                Text(
                    "Est. 5% Commission: ₹${String.format(Locale.US, "%.2f", commission)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = CyberEmerald,
                )
            }
        }
        items(orders, key = { it.id }) { order ->
            var txInput by remember { mutableStateOf(order.providerTxId) }
            BlazeCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${order.gameTitle} • ${order.packageLabel}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    BlazePillBadge(order.status, if (order.status == "FULFILLED") CyberEmerald else SolarAmber)
                }
                Text("UID: ${order.playerGameUid} • ₹${String.format(Locale.US, "%.0f", order.priceInr)}", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                OutlinedTextField(value = txInput, onValueChange = { txInput = it }, label = { Text("Provider Tx ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { onReconcileOrder(order, "FULFILLED", txInput.ifBlank { "TXN_${order.id.take(6)}" }) }) {
                        Text("Mark Fulfilled", color = CyberEmerald)
                    }
                    TextButton(onClick = { onReconcileOrder(order, "FAILED", txInput) }) {
                        Text("Fail", color = CrimsonPulse)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminAlertsTab(onSendAnnouncement: (String, String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf("ANNOUNCEMENT") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            BlazeCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                Text("Broadcast Notification", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ANNOUNCEMENT", "MAINTENANCE", "GAME_UPDATE", "COMMUNITY").forEach { k ->
                        FilterChip(selected = kind == k, onClick = { kind = k }, label = { Text(k.replace("_", " ")) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Headline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Message body") }, maxLines = 4, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                BlazeGradientButton(
                    text = "Send to All Players",
                    icon = Icons.Default.Campaign,
                    enabled = title.trim().length >= 2 && body.trim().length >= 4,
                    onClick = {
                        onSendAnnouncement(title, body, kind)
                        title = ""; body = ""
                    },
                    modifier = Modifier.fillMaxWidth().testTag("send_broadcast_button"),
                )
            }
        }
    }
}

@Composable
private fun AdminConfigTab(
    settings: AppSettings,
    games: List<GameItem>,
    onSaveSettings: (String, String, String, Boolean, Boolean, List<String>) -> Unit,
) {
    var heroTitle by remember(settings) { mutableStateOf(settings.heroTitle) }
    var heroSubtitle by remember(settings) { mutableStateOf(settings.heroSubtitle) }
    var announcement by remember(settings) { mutableStateOf(settings.announcement) }
    var maintenance by remember(settings) { mutableStateOf(settings.maintenanceMode) }
    var topUpEnabled by remember(settings) { mutableStateOf(settings.topUpEnabled) }
    var featured by remember(settings) { mutableStateOf(settings.featuredGameIds) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            BlazeCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                Text("Platform Configuration", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = heroTitle, onValueChange = { heroTitle = it }, label = { Text("Hero Banner Title") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = heroSubtitle, onValueChange = { heroSubtitle = it }, label = { Text("Hero Subtitle") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = announcement, onValueChange = { announcement = it }, label = { Text("Top Announcement Bar") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Maintenance Mode Banner", color = TextSecondary)
                    Switch(checked = maintenance, onCheckedChange = { maintenance = it })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Enable Top-Up Store", color = TextSecondary)
                    Switch(checked = topUpEnabled, onCheckedChange = { topUpEnabled = it })
                }
                Spacer(Modifier.height(8.dp))
                Text("Featured Games", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    games.forEach { g ->
                        val sel = featured.contains(g.id)
                        FilterChip(
                            selected = sel,
                            onClick = { featured = if (sel) featured - g.id else (featured + g.id).take(12) },
                            label = { Text(g.title.take(10)) },
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                BlazeGradientButton(
                    text = "Publish Settings",
                    onClick = { onSaveSettings(heroTitle, heroSubtitle, announcement, maintenance, topUpEnabled, featured) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
