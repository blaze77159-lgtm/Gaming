package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.CallRoom
import com.example.data.ChannelMessage
import com.example.data.Community
import com.example.data.DmMessage
import com.example.data.DmThread
import com.example.data.Friendship
import com.example.data.GameItem
import com.example.data.PublicPlayer
import com.example.ui.components.BlazeCard
import com.example.ui.components.BlazeEmptyState
import com.example.ui.components.BlazeGradientButton
import com.example.ui.components.BlazePillBadge
import com.example.ui.components.PlayerAvatarOrb
import com.example.ui.components.formatShortTime
import com.example.ui.theme.CrimsonPulse
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SocialHubScreen(
    currentUserId: String,
    initialTab: Int,
    onTabChange: (Int) -> Unit,
    activeChannelId: String,
    games: List<GameItem>,
    channelMessages: List<ChannelMessage>,
    communities: List<Community>,
    publicPlayers: List<PublicPlayer>,
    friendships: List<Friendship>,
    dmThreads: List<DmThread>,
    activeDmThread: DmThread?,
    dmMessages: List<DmMessage>,
    callRooms: List<CallRoom>,
    activeCallRoomId: String?,
    onSelectChannel: (String, String, String) -> Unit,
    onSendChannelMessage: (String) -> Unit,
    onToggleReaction: (ChannelMessage, String) -> Unit,
    onReportTarget: (String, String, String) -> Unit,
    onCreateCommunity: (String, GameItem, String) -> Unit,
    onToggleJoinCommunity: (Community) -> Unit,
    onSendFriendRequest: (PublicPlayer) -> Unit,
    onRespondFriendship: (String, String) -> Unit,
    onStartDm: (PublicPlayer) -> Unit,
    onSelectDmThread: (DmThread?) -> Unit,
    onSendDm: (String) -> Unit,
    onCreateCallRoom: (String, String, String) -> Unit,
    onJoinCallRoom: (CallRoom) -> Unit,
    onToggleMute: (CallRoom) -> Unit,
    onToggleCamera: (CallRoom) -> Unit,
    onLeaveCall: (CallRoom, Boolean) -> Unit,
) {
    val tabs = listOf("Chat", "Communities", "Friends", "Messages", "Calls")

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("Social Hub", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
            Text("Play Together. Connect Everywhere.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }

        ScrollableTabRow(
            selectedTabIndex = initialTab.coerceIn(0, tabs.lastIndex),
            containerColor = ObsidianCard,
            contentColor = ElectricBlue,
            edgePadding = 12.dp,
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = initialTab == idx,
                    onClick = { onTabChange(idx) },
                    text = { Text(label, style = MaterialTheme.typography.labelLarge) },
                )
            }
        }

        when (initialTab) {
            0 -> ChatChannelTab(
                currentUserId = currentUserId,
                activeChannelId = activeChannelId,
                games = games,
                messages = channelMessages,
                onSelectChannel = onSelectChannel,
                onSend = onSendChannelMessage,
                onReaction = onToggleReaction,
                onReport = { msg -> onReportTarget("MESSAGE", msg.id, "Reported message from ${msg.senderName}") },
            )
            1 -> CommunitiesTab(
                currentUserId = currentUserId,
                games = games,
                communities = communities,
                onCreate = onCreateCommunity,
                onToggleJoin = onToggleJoinCommunity,
                onOpenCommunityChat = { comm ->
                    onSelectChannel("comm_${comm.id}", "COMMUNITY", comm.name)
                    onTabChange(0)
                },
            )
            2 -> FriendsTab(
                currentUserId = currentUserId,
                friendships = friendships,
                players = publicPlayers,
                onSendRequest = onSendFriendRequest,
                onRespond = onRespondFriendship,
                onMessage = { player ->
                    onStartDm(player)
                    onTabChange(3)
                },
            )
            3 -> DirectMessagesTab(
                currentUserId = currentUserId,
                threads = dmThreads,
                activeThread = activeDmThread,
                messages = dmMessages,
                onSelectThread = onSelectDmThread,
                onSend = onSendDm,
            )
            else -> VoiceAndVideoCallsTab(
                currentUserId = currentUserId,
                games = games,
                rooms = callRooms,
                activeCallId = activeCallRoomId,
                onCreate = onCreateCallRoom,
                onJoin = onJoinCallRoom,
                onToggleMute = onToggleMute,
                onToggleCamera = onToggleCamera,
                onLeave = onLeaveCall,
            )
        }
    }
}

@Composable
private fun ChatChannelTab(
    currentUserId: String,
    activeChannelId: String,
    games: List<GameItem>,
    messages: List<ChannelMessage>,
    onSelectChannel: (String, String, String) -> Unit,
    onSend: (String) -> Unit,
    onReaction: (ChannelMessage, String) -> Unit,
    onReport: (ChannelMessage) -> Unit,
) {
    var draft by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = activeChannelId == "global",
                onClick = { onSelectChannel("global", "GLOBAL", "Global Chat") },
                label = { Text("# global") },
            )
            FilterChip(
                selected = activeChannelId == "squad_recruit",
                onClick = { onSelectChannel("squad_recruit", "RECRUIT", "Squad Finder") },
                label = { Text("# lfg-squads") },
            )
            games.take(6).forEach { game ->
                val chId = "game_${game.id}"
                FilterChip(
                    selected = activeChannelId == chId,
                    onClick = { onSelectChannel(chId, "GAME", game.title) },
                    label = { Text("# ${game.title.take(12)}") },
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (messages.isEmpty()) {
                item {
                    BlazeEmptyState(
                        icon = Icons.Default.Forum,
                        title = "Quiet channel",
                        message = "Send the first message or drop your squad UID to team up.",
                    )
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    val isMine = msg.senderId == currentUserId
                    BlazeCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentBorder = isMine,
                        contentPadding = 12.dp,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PlayerAvatarOrb(msg.senderName, online = true, size = 30.dp)
                                Column {
                                    Text(msg.senderName, style = MaterialTheme.typography.titleSmall, color = if (isMine) ElectricBlue else TextPrimary)
                                    Text(msg.senderBlazeId, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                            }
                            Text(formatShortTime(msg.createdAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(msg.body, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            ReactionChip(
                                icon = Icons.Default.LocalFireDepartment,
                                count = msg.fireUids.size,
                                active = msg.fireUids.contains(currentUserId),
                                onClick = { onReaction(msg, "FIRE") },
                            )
                            ReactionChip(
                                icon = Icons.Default.ThumbUp,
                                count = msg.ggUids.size,
                                active = msg.ggUids.contains(currentUserId),
                                onClick = { onReaction(msg, "GG") },
                            )
                            Spacer(Modifier.weight(1f))
                            if (!isMine) {
                                IconButton(onClick = { onReport(msg) }) {
                                    Icon(Icons.Default.Flag, contentDescription = "Report message", tint = TextMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianCard)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Message #$activeChannelId") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).testTag("chat_message_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricBlue,
                    unfocusedBorderColor = ObsidianOutline,
                ),
            )
            IconButton(
                onClick = {
                    if (draft.isNotBlank()) {
                        onSend(draft)
                        draft = ""
                    }
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(NeonPurple)
                    .testTag("chat_send_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message", tint = PureWhite)
            }
        }
    }
}

@Composable
private fun ReactionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Int,
    active: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(99.dp),
        color = if (active) NeonPurple.copy(alpha = 0.22f) else ObsidianCardElevated,
        border = BorderStroke(1.dp, if (active) NeonPurple else ObsidianOutline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = null, tint = if (active) NeonPurple else TextMuted, modifier = Modifier.size(14.dp))
            Text(count.toString(), style = MaterialTheme.typography.labelSmall, color = if (active) PureWhite else TextSecondary)
        }
    }
}

@Composable
private fun CommunitiesTab(
    currentUserId: String,
    games: List<GameItem>,
    communities: List<Community>,
    onCreate: (String, GameItem, String) -> Unit,
    onToggleJoin: (Community) -> Unit,
    onOpenCommunityChat: (Community) -> Unit,
) {
    var showCreate by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            BlazeGradientButton(
                text = "Create Gaming Community",
                icon = Icons.Default.Add,
                onClick = { showCreate = true },
                modifier = Modifier.fillMaxWidth().testTag("create_community_button"),
            )
        }
        if (communities.isEmpty()) {
            item {
                BlazeEmptyState(
                    icon = Icons.Default.Groups,
                    title = "No communities yet",
                    message = "Start a squad server for your favorite game.",
                )
            }
        } else {
            items(communities, key = { it.id }) { comm ->
                val joined = comm.memberUids.contains(currentUserId)
                BlazeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(comm.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text("${comm.gameTitle} • by ${comm.creatorName}", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                        }
                        BlazePillBadge("${comm.memberCount} members", CyberEmerald)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(comm.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TextButton(onClick = { onToggleJoin(comm) }) {
                            Text(if (joined) "Leave" else "Join Squad", color = if (joined) CrimsonPulse else CyberEmerald)
                        }
                        TextButton(onClick = { onOpenCommunityChat(comm) }) {
                            Text("Open Channel", color = ElectricBlue)
                        }
                    }
                }
            }
        }
    }

    if (showCreate && games.isNotEmpty()) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var pickedGame by remember { mutableStateOf(games.first()) }
        AlertDialog(
            onDismissRequest = { showCreate = false },
            containerColor = ObsidianCardElevated,
            title = { Text("Create Community", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Community Name") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, maxLines = 3)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        games.take(6).forEach { g ->
                            FilterChip(selected = pickedGame.id == g.id, onClick = { pickedGame = g }, label = { Text(g.title.take(10)) })
                        }
                    }
                }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } },
            confirmButton = {
                BlazeGradientButton(
                    text = "Create",
                    enabled = name.trim().length >= 3 && desc.trim().length >= 4,
                    onClick = {
                        onCreate(name, pickedGame, desc)
                        showCreate = false
                    },
                )
            },
        )
    }
}

@Composable
private fun FriendsTab(
    currentUserId: String,
    friendships: List<Friendship>,
    players: List<PublicPlayer>,
    onSendRequest: (PublicPlayer) -> Unit,
    onRespond: (String, String) -> Unit,
    onMessage: (PublicPlayer) -> Unit,
) {
    val otherPlayers = remember(players, currentUserId) { players.filter { it.userId != currentUserId } }
    val pendingIncoming = friendships.filter { it.status == "PENDING" && it.recipientId == currentUserId }
    val accepted = friendships.filter { it.status == "ACCEPTED" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (pendingIncoming.isNotEmpty()) {
            item { Text("Incoming Requests", style = MaterialTheme.typography.titleLarge, color = NeonPurple) }
            items(pendingIncoming, key = { it.id }) { req ->
                BlazeCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(req.requesterName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Wants to be friends", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        Row {
                            IconButton(onClick = { onRespond(req.id, "ACCEPTED") }) {
                                Icon(Icons.Default.Check, contentDescription = "Accept", tint = CyberEmerald)
                            }
                            TextButton(onClick = { onRespond(req.id, "BLOCKED") }) {
                                Text("Block", color = CrimsonPulse)
                            }
                        }
                    }
                }
            }
        }

        item { Text("Friends (${accepted.size})", style = MaterialTheme.typography.titleLarge, color = TextPrimary) }
        if (accepted.isEmpty()) {
            item {
                Text("Add players below to build your squad list.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
        } else {
            items(accepted, key = { it.id }) { fr ->
                val otherName = if (fr.requesterId == currentUserId) fr.recipientName else fr.requesterName
                val otherId = if (fr.requesterId == currentUserId) fr.recipientId else fr.requesterId
                BlazeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PlayerAvatarOrb(otherName, online = true, size = 38.dp)
                            Text(otherName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        TextButton(onClick = {
                            onMessage(PublicPlayer(userId = otherId, username = otherName))
                        }) {
                            Text("Message", color = ElectricBlue)
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("Discover Players", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        }
        if (otherPlayers.isEmpty()) {
            item {
                BlazeEmptyState(
                    icon = Icons.Default.PersonAdd,
                    title = "No other players online yet",
                    message = "When friends sign into BLAZE GAMING, they will appear here automatically.",
                )
            }
        } else {
            items(otherPlayers, key = { it.userId }) { player ->
                val alreadyLinked = friendships.any { it.memberUids.contains(player.userId) }
                BlazeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                            PlayerAvatarOrb(player.username, online = player.presence == "ONLINE", size = 40.dp)
                            Column {
                                Text(player.username, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(player.blazeId, style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                            }
                        }
                        Row {
                            if (!alreadyLinked) {
                                IconButton(onClick = { onSendRequest(player) }) {
                                    Icon(Icons.Default.PersonAdd, contentDescription = "Add friend", tint = CyberEmerald)
                                }
                            }
                            TextButton(onClick = { onMessage(player) }) {
                                Text("DM", color = NeonPurple)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DirectMessagesTab(
    currentUserId: String,
    threads: List<DmThread>,
    activeThread: DmThread?,
    messages: List<DmMessage>,
    onSelectThread: (DmThread?) -> Unit,
    onSend: (String) -> Unit,
) {
    if (activeThread == null) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (threads.isEmpty()) {
                item {
                    BlazeEmptyState(
                        icon = Icons.Default.Forum,
                        title = "No direct messages yet",
                        message = "Open the Friends tab and tap DM on any player to start a private thread.",
                    )
                }
            } else {
                items(threads, key = { it.id }) { thread ->
                    BlazeCard(modifier = Modifier.fillMaxWidth(), onClick = { onSelectThread(thread) }) {
                        Text(thread.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Spacer(Modifier.height(4.dp))
                        Text(thread.lastMessage, style = MaterialTheme.typography.bodySmall, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    } else {
        var draft by remember { mutableStateOf("") }
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().background(ObsidianCard).padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { onSelectThread(null) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to threads", tint = TextPrimary)
                }
                Text(activeThread.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(messages, key = { it.id }) { msg ->
                    val mine = msg.senderId == currentUserId
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (mine) Alignment.End else Alignment.Start,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (mine) NeonPurple.copy(alpha = 0.28f) else ObsidianCardElevated,
                            border = BorderStroke(1.dp, if (mine) NeonPurple else ObsidianOutline),
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(msg.senderName, style = MaterialTheme.typography.labelSmall, color = if (mine) ElectricBlue else TextMuted)
                                Text(msg.body, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            }
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().background(ObsidianCard).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Private message...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSend(draft)
                            draft = ""
                        }
                    },
                    modifier = Modifier.clip(CircleShape).background(ElectricBlue),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send DM", tint = ObsidianCard)
                }
            }
        }
    }
}

@Composable
private fun VoiceAndVideoCallsTab(
    currentUserId: String,
    games: List<GameItem>,
    rooms: List<CallRoom>,
    activeCallId: String?,
    onCreate: (String, String, String) -> Unit,
    onJoin: (CallRoom) -> Unit,
    onToggleMute: (CallRoom) -> Unit,
    onToggleCamera: (CallRoom) -> Unit,
    onLeave: (CallRoom, Boolean) -> Unit,
) {
    val context = LocalContext.current
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasCamPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasMicPermission = result[Manifest.permission.RECORD_AUDIO] == true || hasMicPermission
        hasCamPermission = result[Manifest.permission.CAMERA] == true || hasCamPermission
    }

    var showCreate by remember { mutableStateOf(false) }
    val activeRoom = rooms.firstOrNull { it.id == activeCallId }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SolarAmber.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    "Real-time Firestore signaling is active (room state, participants, mute & camera sync). " +
                        "Live audio/video media streaming requires wiring a WebRTC STUN/TURN or managed RTC token server.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        if (!hasMicPermission || !hasCamPermission) {
            item {
                BlazeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Grant Mic & Camera permissions", style = MaterialTheme.typography.titleSmall, color = TextPrimary, modifier = Modifier.weight(1f))
                        TextButton(onClick = {
                            permissionLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA))
                        }) {
                            Text("Allow", color = ElectricBlue)
                        }
                    }
                }
            }
        }

        if (activeRoom != null) {
            item {
                val muted = activeRoom.mutedUids.contains(currentUserId)
                val camOff = activeRoom.cameraOffUids.contains(currentUserId)
                val isHost = activeRoom.hostUserId == currentUserId
                BlazeCard(modifier = Modifier.fillMaxWidth(), accentBorder = true, elevated = true) {
                    BlazePillBadge("ACTIVE SIGNALING ROOM", CyberEmerald)
                    Spacer(Modifier.height(8.dp))
                    Text(activeRoom.roomTitle, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text(
                        "${activeRoom.callType.replace("_", " ")} • ${activeRoom.participantUids.size} connected",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        IconButton(
                            onClick = { onToggleMute(activeRoom) },
                            modifier = Modifier.clip(CircleShape).background(if (muted) CrimsonPulse else ObsidianCard),
                        ) {
                            Icon(if (muted) Icons.Default.MicOff else Icons.Default.Mic, contentDescription = "Toggle Mic", tint = PureWhite)
                        }
                        IconButton(
                            onClick = { onToggleCamera(activeRoom) },
                            modifier = Modifier.clip(CircleShape).background(if (camOff) CrimsonPulse else ObsidianCard),
                        ) {
                            Icon(if (camOff) Icons.Default.VideocamOff else Icons.Default.Videocam, contentDescription = "Toggle Camera", tint = PureWhite)
                        }
                        IconButton(
                            onClick = { onLeave(activeRoom, isHost) },
                            modifier = Modifier.clip(CircleShape).background(CrimsonPulse),
                        ) {
                            Icon(Icons.Default.CallEnd, contentDescription = if (isHost) "End room" else "Leave room", tint = PureWhite)
                        }
                    }
                }
            }
        }

        item {
            BlazeGradientButton(
                text = "Create Voice / Video Room",
                icon = Icons.Default.GraphicEq,
                onClick = { showCreate = true },
                modifier = Modifier.fillMaxWidth().testTag("create_call_room_button"),
            )
        }

        if (rooms.isEmpty()) {
            item {
                BlazeEmptyState(
                    icon = Icons.Default.GraphicEq,
                    title = "No open call rooms",
                    message = "Spin up a 1:1 or group voice/video room for your squad.",
                )
            }
        } else {
            items(rooms, key = { it.id }) { room ->
                BlazeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(room.roomTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Host: ${room.hostName} • ${room.participantUids.size} in room", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        TextButton(onClick = { onJoin(room) }) {
                            Text(if (room.id == activeCallId) "Joined" else "Join", color = ElectricBlue)
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        var title by remember { mutableStateOf("") }
        var callType by remember { mutableStateOf("VOICE_GROUP") }
        val gameId = games.firstOrNull()?.id ?: "general"
        AlertDialog(
            onDismissRequest = { showCreate = false },
            containerColor = ObsidianCardElevated,
            title = { Text("Launch Squad Room", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Room Title") }, singleLine = true)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("VOICE_1V1", "VOICE_GROUP", "VIDEO_1V1", "VIDEO_GROUP").forEach { type ->
                            FilterChip(selected = callType == type, onClick = { callType = type }, label = { Text(type.replace("_", " ")) })
                        }
                    }
                }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } },
            confirmButton = {
                BlazeGradientButton(
                    text = "Open Room",
                    enabled = title.trim().length >= 3,
                    onClick = {
                        onCreate(title, callType, gameId)
                        showCreate = false
                    },
                )
            },
        )
    }
}
