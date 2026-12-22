package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppSettings
import com.example.data.BlazeCatalog
import com.example.data.BlazeUser
import com.example.data.CallRoom
import com.example.data.Community
import com.example.data.GameItem
import com.example.ui.components.BlazeCard
import com.example.ui.components.BlazeEmptyState
import com.example.ui.components.BlazeGradientButton
import com.example.ui.components.BlazePillBadge
import com.example.ui.components.BlazeSectionHeader
import com.example.ui.components.GameCoverBanner
import com.example.ui.components.PlayerAvatarOrb
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun HomeDashboardScreen(
    user: BlazeUser?,
    settings: AppSettings,
    games: List<GameItem>,
    communities: List<Community>,
    callRooms: List<CallRoom>,
    notificationCount: Int,
    onNavigateGames: () -> Unit,
    onNavigateHub: (Int) -> Unit,
    onNavigateStore: () -> Unit,
    onNavigateProfileStats: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSelectGameChannel: (GameItem) -> Unit,
    onJoinCall: (CallRoom) -> Unit,
) {
    val featuredGames = remember(games, settings.featuredGameIds) {
        val bySetting = games.filter { settings.featuredGameIds.contains(it.id) }
        if (bySetting.isNotEmpty()) bySetting else games.filter { it.featured }.ifEmpty { games.take(4) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Top Brand Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PlayerAvatarOrb(name = user?.username ?: "Blaze", online = true, size = 44.dp)
                    Column {
                        Text(
                            text = user?.username ?: "BLAZE Player",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = user?.blazeId ?: "BLZ-00000",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricBlue,
                        )
                    }
                }
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.testTag("notifications_button"),
                ) {
                    Box {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = TextPrimary)
                        if (notificationCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .align(Alignment.TopEnd)
                                    .clip(CircleShape)
                                    .background(NeonPurple)
                            )
                        }
                    }
                }
            }
        }

        // Announcement Banner
        if (settings.announcement.isNotBlank() || settings.maintenanceMode) {
            item {
                val color = if (settings.maintenanceMode) SolarAmber else NeonPurple
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = color.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Default.Campaign, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                        Text(
                            text = if (settings.maintenanceMode) "Maintenance notice active: ${settings.announcement}" else settings.announcement,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onNavigateGames),
            ) {
                Image(
                    painter = painterResource(R.drawable.img_hero_arena),
                    contentDescription = "BLAZE GAMING arena banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(VoidBlack.copy(alpha = 0.92f), VoidBlack.copy(alpha = 0.35f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(20.dp)
                        .fillMaxWidth(0.86f),
                ) {
                    BlazePillBadge("MADE BY BLAZE", ElectricBlue)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = settings.heroTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = settings.heroSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Quick Actions Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BlazeSectionHeader("Quick Launch")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionTile("Global Chat", Icons.Default.Forum, NeonPurple, Modifier.weight(1f)) { onNavigateHub(0) }
                    QuickActionTile("Voice Rooms", Icons.Default.GraphicEq, ElectricBlue, Modifier.weight(1f)) { onNavigateHub(4) }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionTile("Stats & Compare", Icons.Default.QueryStats, CyberEmerald, Modifier.weight(1f), onNavigateProfileStats)
                    QuickActionTile("Top-Up Store", Icons.Default.AddShoppingCart, SolarAmber, Modifier.weight(1f), onNavigateStore)
                }
            }
        }

        // Featured Games Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BlazeSectionHeader(
                    title = "Featured Arenas",
                    subtitle = "${games.size} supported games",
                    actionText = "All Games",
                    onAction = onNavigateGames,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(featuredGames, key = { it.id }) { game ->
                        BlazeCard(
                            modifier = Modifier.width(196.dp),
                            contentPadding = 10.dp,
                            onClick = { onSelectGameChannel(game) },
                        ) {
                            GameCoverBanner(
                                coverKey = game.coverKey,
                                title = game.title,
                                badge = BlazeCatalog.providerStatusLabel(game.statsProviderStatus),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(104.dp),
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = game.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = BlazeCatalog.categoryLabel(game.category),
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricBlue,
                            )
                        }
                    }
                }
            }
        }

        // Active Voice / Video Rooms
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BlazeSectionHeader(
                    title = "Live Squad Rooms",
                    subtitle = "${callRooms.size} open signaling room(s)",
                    actionText = "Open",
                    onAction = { onNavigateHub(4) },
                )
                if (callRooms.isEmpty()) {
                    BlazeEmptyState(
                        icon = Icons.Default.GraphicEq,
                        title = "No live rooms right now",
                        message = "Create a squad voice or video room inside the Hub tab.",
                        actionText = "Start Room",
                        onAction = { onNavigateHub(4) },
                    )
                } else {
                    callRooms.take(3).forEach { room ->
                        BlazeCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentBorder = true,
                            onClick = { onJoinCall(room) },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(room.roomTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(
                                        "Host: ${room.hostName} • ${room.participantUids.size} active",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted,
                                    )
                                }
                                BlazePillBadge(
                                    text = if (room.callType.startsWith("VIDEO")) "VIDEO" else "VOICE",
                                    color = ElectricBlue,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Top Communities
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BlazeSectionHeader(
                    title = "Gaming Communities",
                    subtitle = "Squad up with players who share your main",
                    actionText = "Explore",
                    onAction = { onNavigateHub(1) },
                )
                if (communities.isEmpty()) {
                    BlazeEmptyState(
                        icon = Icons.Default.Groups,
                        title = "Launch the first community",
                        message = "Start a squad hub for Free Fire, BGMI, Valorant, or Minecraft.",
                        actionText = "Open Communities",
                        onAction = { onNavigateHub(1) },
                    )
                } else {
                    communities.take(3).forEach { comm ->
                        BlazeCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onNavigateHub(1) },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(comm.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(comm.gameTitle, style = MaterialTheme.typography.labelSmall, color = NeonPurple)
                                }
                                BlazePillBadge("${comm.memberCount} members", CyberEmerald)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    BlazeCard(
        modifier = modifier,
        contentPadding = 14.dp,
        onClick = onClick,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(22.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun GameLibraryScreen(
    games: List<GameItem>,
    favoriteGameIds: List<String>,
    onToggleFavorite: (String) -> Unit,
    onOpenGameChat: (GameItem) -> Unit,
    onOpenTopUp: (GameItem) -> Unit,
    onSaveGameProfile: (
        game: GameItem,
        gameUid: String,
        nickname: String,
        rank: String,
        level: Long,
        kdRatio: Double,
        winRate: Double,
        matches: Long,
        kills: Long,
        headshotRate: Double,
    ) -> Unit,
) {
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ALL") }
    var selectedGame by remember { mutableStateOf<GameItem?>(null) }

    val filteredGames = remember(games, search, selectedCategory) {
        games.filter { g ->
            val catOk = selectedCategory == "ALL" || g.category == selectedCategory
            val qOk = search.isBlank() || g.title.contains(search, true) || g.tagline.contains(search, true)
            catOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text("Game Library", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                Text(
                    "Pick favorites, create game-specific profiles, and join channels.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                )
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search games (Free Fire, BGMI, Valorant...)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ElectricBlue) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("game_search_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ObsidianCard,
                    unfocusedContainerColor = ObsidianCard,
                    focusedBorderColor = ElectricBlue,
                    unfocusedBorderColor = ObsidianOutline,
                ),
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BlazeCatalog.gameCategories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(BlazeCatalog.categoryLabel(cat)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                            selectedLabelColor = TextPrimary,
                        ),
                    )
                }
            }
        }

        if (filteredGames.isEmpty()) {
            item {
                BlazeEmptyState(
                    icon = Icons.Default.SportsEsports,
                    title = "No games match your search",
                    message = "Try another title or switch back to All categories.",
                )
            }
        } else {
            items(filteredGames, key = { it.id }) { game ->
                val isFav = favoriteGameIds.contains(game.id)
                BlazeCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = 12.dp,
                    onClick = { selectedGame = game },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        GameCoverBanner(
                            coverKey = game.coverKey,
                            title = game.title,
                            modifier = Modifier
                                .size(86.dp),
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = game.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = game.tagline,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                BlazePillBadge(BlazeCatalog.categoryLabel(game.category), ElectricBlue)
                                BlazePillBadge(
                                    BlazeCatalog.providerStatusLabel(game.statsProviderStatus),
                                    if (game.statsProviderStatus == "VERIFIED_API") CyberEmerald else SolarAmber,
                                )
                            }
                        }
                        IconButton(
                            onClick = { onToggleFavorite(game.id) },
                            modifier = Modifier.testTag("fav_${game.id}"),
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = if (isFav) "Remove favorite" else "Add favorite",
                                tint = if (isFav) NeonPurple else TextMuted,
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    val activeGame = selectedGame
    if (activeGame != null) {
        GameDetailsDialog(
            game = activeGame,
            isFavorite = favoriteGameIds.contains(activeGame.id),
            onDismiss = { selectedGame = null },
            onToggleFavorite = { onToggleFavorite(activeGame.id) },
            onOpenChat = {
                selectedGame = null
                onOpenGameChat(activeGame)
            },
            onOpenTopUp = {
                selectedGame = null
                onOpenTopUp(activeGame)
            },
            onSaveProfile = { uid, nick, rank, lvl, kd, win, matches, kills, hs ->
                onSaveGameProfile(activeGame, uid, nick, rank, lvl, kd, win, matches, kills, hs)
                selectedGame = null
            },
        )
    }
}

@Composable
private fun GameDetailsDialog(
    game: GameItem,
    isFavorite: Boolean,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenTopUp: () -> Unit,
    onSaveProfile: (String, String, String, Long, Double, Double, Long, Long, Double) -> Unit,
) {
    var uidInput by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    var rank by remember { mutableStateOf("Diamond") }
    var levelText by remember { mutableStateOf("40") }
    var kdText by remember { mutableStateOf("2.4") }
    var winRateText by remember { mutableStateOf("18.5") }
    var matchesText by remember { mutableStateOf("120") }
    var killsText by remember { mutableStateOf("288") }
    var hsText by remember { mutableStateOf("24.0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(game.title, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = NeonPurple,
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(game.tagline, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                BlazePillBadge(
                    text = if (game.statsProviderStatus == "DEMO_PREVIEW") "Demo Preview / Self-Reported" else "Live API Unavailable (Self-Reported)",
                    color = SolarAmber,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onOpenChat, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Forum, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Channel", color = ElectricBlue)
                    }
                    TextButton(onClick = onOpenTopUp, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Top-Up", color = SolarAmber)
                    }
                }
                Text("Link Game Profile", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                OutlinedTextField(
                    value = uidInput,
                    onValueChange = { uidInput = it },
                    label = { Text("Public Player UID (Never password)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    label = { Text("In-Game Nickname") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = rank,
                        onValueChange = { rank = it },
                        label = { Text("Rank") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = levelText,
                        onValueChange = { levelText = it },
                        label = { Text("Level") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = kdText,
                        onValueChange = { kdText = it },
                        label = { Text("K/D") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = winRateText,
                        onValueChange = { winRateText = it },
                        label = { Text("Win %") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = TextMuted) }
        },
        confirmButton = {
            BlazeGradientButton(
                text = "Save Profile",
                enabled = uidInput.trim().length >= 3 && nickname.trim().length >= 2,
                onClick = {
                    onSaveProfile(
                        uidInput,
                        nickname,
                        rank,
                        levelText.toLongOrNull() ?: 1L,
                        kdText.toDoubleOrNull() ?: 0.0,
                        winRateText.toDoubleOrNull() ?: 0.0,
                        matchesText.toLongOrNull() ?: 0L,
                        killsText.toLongOrNull() ?: 0L,
                        hsText.toDoubleOrNull() ?: 0.0,
                    )
                },
            )
        },
    )
}
