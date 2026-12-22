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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.data.BlazeUser
import com.example.data.GameItem
import com.example.data.ModerationReport
import com.example.data.PlatformNotification
import com.example.data.PlayerGameProfile
import com.example.data.PublicPlayer
import com.example.data.UserRole
import com.example.ui.components.BlazeCard
import com.example.ui.components.BlazeEmptyState
import com.example.ui.components.BlazeGradientButton
import com.example.ui.components.BlazePillBadge
import com.example.ui.components.BlazeSectionHeader
import com.example.ui.components.CompareBarsChart
import com.example.ui.components.PlayerAvatarOrb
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
fun ProfileAndStatsScreen(
    user: BlazeUser?,
    userRole: UserRole,
    games: List<GameItem>,
    myGameProfiles: List<PlayerGameProfile>,
    publicProfiles: List<PlayerGameProfile>,
    publicPlayers: List<PublicPlayer>,
    notifications: List<PlatformNotification>,
    myReports: List<ModerationReport>,
    initialTab: Int = 0,
    onUpdateProfile: (String, String, List<String>, Boolean) -> Unit,
    onSubmitReport: (String, String, String, String) -> Unit,
    onSignOut: () -> Unit,
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val tabs = listOf("Profile", "Stats", "Compare", "Alerts", "Support")
    var showEditDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Player Hub", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                Text("Profile, stats, privacy & support", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
            IconButton(onClick = onSignOut, modifier = Modifier.testTag("sign_out_button")) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", tint = CrimsonPulse)
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab.coerceIn(0, tabs.lastIndex),
            containerColor = ObsidianCard,
            contentColor = ElectricBlue,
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
            0 -> ProfileOverviewTab(
                user = user,
                userRole = userRole,
                games = games,
                myGameProfiles = myGameProfiles,
                onEditClick = { showEditDialog = true },
                onToggleActivitySharing = { enabled ->
                    if (user != null) {
                        onUpdateProfile(user.username, user.bio, user.favoriteGames, enabled)
                    }
                },
                onSignOut = onSignOut,
            )
            1 -> StatsAndSearchTab(
                myGameProfiles = myGameProfiles,
                publicProfiles = publicProfiles,
                publicPlayers = publicPlayers,
            )
            2 -> PlayerCompareTab(publicProfiles = publicProfiles)
            3 -> NotificationsTab(notifications = notifications)
            else -> ReportsAndSupportTab(
                myReports = myReports,
                onSubmitReport = onSubmitReport,
            )
        }
    }

    if (showEditDialog && user != null) {
        var name by remember { mutableStateOf(user.username) }
        var bio by remember { mutableStateOf(user.bio) }
        var favs by remember { mutableStateOf(user.favoriteGames) }
        var sharing by remember { mutableStateOf(user.activitySharingEnabled) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = ObsidianCardElevated,
            title = { Text("Edit Player Profile", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Username") }, singleLine = true)
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, maxLines = 3)
                    Text("Favorite Games", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        games.forEach { g ->
                            val selected = favs.contains(g.id)
                            FilterChip(
                                selected = selected,
                                onClick = { favs = if (selected) favs - g.id else (favs + g.id).take(15) },
                                label = { Text(g.title.take(12)) },
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Share in-app activity analytics", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Switch(checked = sharing, onCheckedChange = { sharing = it })
                    }
                }
            },
            dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text("Cancel") } },
            confirmButton = {
                BlazeGradientButton(
                    text = "Save",
                    enabled = name.trim().length >= 2,
                    onClick = {
                        onUpdateProfile(name, bio, favs, sharing)
                        showEditDialog = false
                    },
                )
            },
        )
    }
}

@Composable
private fun ProfileOverviewTab(
    user: BlazeUser?,
    userRole: UserRole,
    games: List<GameItem>,
    myGameProfiles: List<PlayerGameProfile>,
    onEditClick: () -> Unit,
    onToggleActivitySharing: (Boolean) -> Unit,
    onSignOut: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            BlazeCard(modifier = Modifier.fillMaxWidth(), accentBorder = true, elevated = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PlayerAvatarOrb(user?.username ?: "Blaze", online = true, size = 64.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(user?.username ?: "Loading...", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Text(user?.blazeId ?: "BLZ-00000", style = MaterialTheme.typography.labelMedium, color = ElectricBlue)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            BlazePillBadge(user?.status ?: "ACTIVE", if (user?.status == "ACTIVE") CyberEmerald else CrimsonPulse)
                            if (userRole == UserRole.OWNER_ADMIN) {
                                BlazePillBadge("OWNER ADMIN", NeonPurple)
                            }
                        }
                    }
                    IconButton(onClick = onEditClick, modifier = Modifier.testTag("edit_profile_button")) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit profile", tint = ElectricBlue)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(user?.bio ?: "", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                if (!user?.email.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text("Private account: ${user?.email}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            }
        }

        item {
            BlazeSectionHeader("Favorite Games", "${user?.favoriteGames?.size ?: 0} selected")
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val favGames = games.filter { user?.favoriteGames?.contains(it.id) == true }
                if (favGames.isEmpty()) {
                    Text("Tap Edit or visit the Games tab to add favorites.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                } else {
                    favGames.forEach { g -> BlazePillBadge(g.title, NeonPurple) }
                }
            }
        }

        item {
            BlazeSectionHeader("My Linked Game Profiles", "${myGameProfiles.size} profile(s)")
        }
        if (myGameProfiles.isEmpty()) {
            item {
                BlazeEmptyState(
                    icon = Icons.Default.QueryStats,
                    title = "No game UIDs linked yet",
                    message = "Open any game in the Games tab to link your UID, rank, and profile card.",
                )
            }
        } else {
            items(myGameProfiles, key = { it.id }) { prof ->
                BlazeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("${prof.gameTitle} • ${prof.nickname}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("UID: ${prof.gameUid} • ${prof.rank} (Lv.${prof.level})", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                        }
                        BlazePillBadge(prof.dataSource.replace("_", " "), SolarAmber)
                    }
                }
            }
        }

        item {
            BlazeCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.PrivacyTip, contentDescription = null, tint = ElectricBlue)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Privacy & Activity Controls", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            "BLAZE GAMING records only opt-in in-app activity (pages, channels, searches). We never inspect external apps, screen, mic, or private DMs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                        )
                    }
                    Switch(
                        checked = user?.activitySharingEnabled ?: true,
                        onCheckedChange = onToggleActivitySharing,
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CrimsonPulse.copy(alpha = 0.6f)),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CrimsonPulse, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text("Sign Out Securely", color = CrimsonPulse, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun StatsAndSearchTab(
    myGameProfiles: List<PlayerGameProfile>,
    publicProfiles: List<PlayerGameProfile>,
    publicPlayers: List<PublicPlayer>,
) {
    var query by remember { mutableStateOf("") }
    val filteredProfiles = remember(publicProfiles, query) {
        publicProfiles.filter {
            query.isBlank() ||
                it.nickname.contains(query, true) ||
                it.gameUid.contains(query, true) ||
                it.gameTitle.contains(query, true) ||
                it.ownerName.contains(query, true)
        }
    }
    val highlighted = filteredProfiles.firstOrNull() ?: myGameProfiles.firstOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SolarAmber.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    "Transparency notice: Live publisher stats APIs are not connected in this build. " +
                        "Stats displayed below are clearly labeled Self-Reported or Demo Preview — never fabricated live data.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search player nickname, game, or UID...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ElectricBlue) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (highlighted != null) {
            item {
                BlazeCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("${highlighted.nickname} (${highlighted.gameTitle})", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text("UID: ${highlighted.gameUid} • ${highlighted.rank}", style = MaterialTheme.typography.labelMedium, color = ElectricBlue)
                        }
                        BlazePillBadge(highlighted.dataSource.replace("_", " "), SolarAmber)
                    }
                    Spacer(Modifier.height(14.dp))
                    StatBarChart(
                        bars = listOf(
                            "K/D" to highlighted.kdRatio.toFloat(),
                            "Win %" to highlighted.winRate.toFloat(),
                            "HS %" to highlighted.headshotRate.toFloat(),
                            "Level" to highlighted.level.toFloat().coerceAtMost(100f),
                        )
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Matches: ${highlighted.matches} • Kills: ${highlighted.kills} • Owner: ${highlighted.ownerName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                    )
                }
            }
        }

        if (filteredProfiles.isEmpty()) {
            item {
                BlazeEmptyState(
                    icon = Icons.Default.QueryStats,
                    title = "No player stats saved yet",
                    message = "Visit the Games tab and save your first game UID profile to unlock charts and comparisons.",
                )
            }
        } else {
            items(filteredProfiles, key = { it.id }) { prof ->
                BlazeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(prof.nickname, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("${prof.gameTitle} • UID ${prof.gameUid}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "K/D ${String.format(Locale.US, "%.2f", prof.kdRatio)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = ElectricBlue,
                            )
                            Text("Win ${String.format(Locale.US, "%.1f", prof.winRate)}%", style = MaterialTheme.typography.labelSmall, color = CyberEmerald)
                        }
                    }
                }
            }
        }
        item {
            Text("Directory: ${publicPlayers.size} public player(s)", style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
    }
}

@Composable
private fun PlayerCompareTab(publicProfiles: List<PlayerGameProfile>) {
    var leftId by remember(publicProfiles) { mutableStateOf(publicProfiles.getOrNull(0)?.id) }
    var rightId by remember(publicProfiles) { mutableStateOf(publicProfiles.getOrNull(1)?.id ?: publicProfiles.getOrNull(0)?.id) }

    val left = publicProfiles.firstOrNull { it.id == leftId }
    val right = publicProfiles.firstOrNull { it.id == rightId }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (publicProfiles.isEmpty()) {
            item {
                BlazeEmptyState(
                    icon = Icons.Default.CompareArrows,
                    title = "Need player profiles to compare",
                    message = "Save two game profiles from the Games tab (or compare with teammates) to view head-to-head charts.",
                )
            }
        } else {
            item {
                Text("Select Player A", style = MaterialTheme.typography.titleSmall, color = NeonPurple)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    publicProfiles.forEach { p ->
                        FilterChip(selected = leftId == p.id, onClick = { leftId = p.id }, label = { Text("${p.nickname} (${p.gameTitle.take(6)})") })
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("Select Player B", style = MaterialTheme.typography.titleSmall, color = ElectricBlue)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    publicProfiles.forEach { p ->
                        FilterChip(selected = rightId == p.id, onClick = { rightId = p.id }, label = { Text("${p.nickname} (${p.gameTitle.take(6)})") })
                    }
                }
            }
            if (left != null && right != null) {
                item {
                    BlazeCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                        Text("Head-to-Head Comparison", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Spacer(Modifier.height(4.dp))
                        Text("Based on self-reported / demo preview profiles", style = MaterialTheme.typography.labelSmall, color = SolarAmber)
                        Spacer(Modifier.height(14.dp))
                        CompareBarsChart(
                            leftName = left.nickname,
                            rightName = right.nickname,
                            metrics = listOf(
                                Triple("K/D Ratio", left.kdRatio.toFloat(), right.kdRatio.toFloat()),
                                Triple("Win Rate %", left.winRate.toFloat(), right.winRate.toFloat()),
                                Triple("Headshot %", left.headshotRate.toFloat(), right.headshotRate.toFloat()),
                                Triple("Level", left.level.toFloat(), right.level.toFloat()),
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationsTab(notifications: List<PlatformNotification>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (notifications.isEmpty()) {
            item {
                BlazeEmptyState(
                    icon = Icons.Default.Notifications,
                    title = "All caught up",
                    message = "Official announcements, game updates, and maintenance alerts appear here.",
                )
            }
        } else {
            items(notifications, key = { it.id }) { n ->
                val color = when (n.kind) {
                    "MAINTENANCE" -> SolarAmber
                    "GAME_UPDATE" -> ElectricBlue
                    "COMMUNITY" -> CyberEmerald
                    else -> NeonPurple
                }
                BlazeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        BlazePillBadge(n.kind.replace("_", " "), color)
                        Text(formatShortTime(n.createdAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(n.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text(n.body, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun ReportsAndSupportTab(
    myReports: List<ModerationReport>,
    onSubmitReport: (String, String, String, String) -> Unit,
) {
    var targetType by remember { mutableStateOf("SUPPORT") }
    var targetId by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            BlazeCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                Text("Submit Report or Support Request", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("SUPPORT", "USER", "MESSAGE", "COMMUNITY", "TOPUP_ORDER").forEach { t ->
                        FilterChip(selected = targetType == t, onClick = { targetType = t }, label = { Text(t.replace("_", " ")) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = targetId, onValueChange = { targetId = it }, label = { Text("Reference ID (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Reason / Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("Details") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                BlazeGradientButton(
                    text = "Send Ticket",
                    enabled = reason.trim().length >= 3 && details.trim().length >= 4,
                    onClick = {
                        onSubmitReport(targetType, targetId.ifBlank { "general" }, reason, details)
                        targetId = ""; reason = ""; details = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        item { BlazeSectionHeader("My Tickets", "${myReports.size} submitted") }
        if (myReports.isEmpty()) {
            item {
                BlazeEmptyState(
                    icon = Icons.Default.ReportProblem,
                    title = "No open reports",
                    message = "Submitted safety reports and top-up inquiries are tracked here.",
                )
            }
        } else {
            items(myReports, key = { it.id }) { rep ->
                BlazeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(rep.reason, style = MaterialTheme.typography.titleMedium, color = TextPrimary, modifier = Modifier.weight(1f))
                        BlazePillBadge(rep.status, if (rep.status == "RESOLVED") CyberEmerald else SolarAmber)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(rep.details, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    if (rep.adminNote.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text("Admin reply: ${rep.adminNote}", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                    }
                }
            }
        }
    }
}
