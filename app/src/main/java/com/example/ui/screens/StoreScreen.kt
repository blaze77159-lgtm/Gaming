package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BlazeCatalog
import com.example.data.GameItem
import com.example.data.TopUpOrder
import com.example.data.TopUpPackage
import com.example.ui.components.BlazeCard
import com.example.ui.components.BlazeEmptyState
import com.example.ui.components.BlazeGradientButton
import com.example.ui.components.BlazePillBadge
import com.example.ui.components.BlazeSectionHeader
import com.example.ui.components.formatShortTime
import com.example.ui.theme.CrimsonPulse
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun TopUpStoreScreen(
    games: List<GameItem>,
    topUpEnabled: Boolean,
    orders: List<TopUpOrder>,
    preselectedGameId: String?,
    onPlaceOrder: (GameItem, String, TopUpPackage, String) -> Unit,
    onCancelOrder: (String) -> Unit,
    onSupportOrder: (TopUpOrder) -> Unit,
) {
    var selectedGameId by remember(preselectedGameId, games) {
        mutableStateOf(preselectedGameId ?: games.firstOrNull()?.id ?: "free_fire")
    }
    val selectedGame = remember(games, selectedGameId) {
        games.firstOrNull { it.id == selectedGameId } ?: games.firstOrNull()
    }
    var playerGameUid by remember { mutableStateOf("") }
    var checkoutPackage by remember { mutableStateOf<TopUpPackage?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text("Top-Up Store", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                Text("UID-only authorized top-up architecture.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
        }

        // Security warning
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CyberEmerald.copy(alpha = 0.13f),
                border = BorderStroke(1.dp, CyberEmerald.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(22.dp))
                    Text(
                        "Safety rule: NEVER enter your game password or OTP. Orders stay in PENDING_PAYMENT until verified by an authorized payment gateway & publisher provider.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        }

        if (!topUpEnabled) {
            item {
                BlazeEmptyState(
                    icon = Icons.Default.AddShoppingCart,
                    title = "Top-Up Store Paused",
                    message = "The platform administrator temporarily paused new orders.",
                )
            }
        } else if (selectedGame != null) {
            item {
                Text("1. Select Game", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    games.forEach { game ->
                        FilterChip(
                            selected = selectedGame.id == game.id,
                            onClick = { selectedGameId = game.id },
                            label = { Text(game.title) },
                        )
                    }
                }
            }

            item {
                Text("2. Enter Public Player UID", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = playerGameUid,
                    onValueChange = { playerGameUid = it },
                    placeholder = { Text("e.g. 1849203812") },
                    supportingText = {
                        Text(
                            if (playerGameUid.length >= 3) "UID format looks valid (live provider check pending)"
                            else "Minimum 3 characters — never enter passwords.",
                            color = if (playerGameUid.length >= 3) CyberEmerald else TextMuted,
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("topup_uid_input"),
                )
            }

            item {
                Text("3. Choose ${selectedGame.currencyName} Package", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }

            val packages = BlazeCatalog.packagesForGame(selectedGame)
            items(packages.chunked(2)) { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { pkg ->
                        BlazeCard(
                            modifier = Modifier.weight(1f),
                            accentBorder = pkg.bonusLabel == "Popular" || pkg.bonusLabel == "Best Value",
                            onClick = { checkoutPackage = pkg },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Default.Diamond, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(20.dp))
                                if (pkg.bonusLabel.isNotBlank()) {
                                    BlazePillBadge(pkg.bonusLabel, NeonPurple)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(pkg.label, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "₹${String.format(Locale.US, "%.0f", pkg.priceInr)}",
                                style = MaterialTheme.typography.titleLarge,
                                color = CyberEmerald,
                            )
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        item {
            Spacer(Modifier.height(8.dp))
            BlazeSectionHeader("Order History & Receipts", "${orders.size} order(s)")
        }

        if (orders.isEmpty()) {
            item {
                BlazeEmptyState(
                    icon = Icons.Default.ReceiptLong,
                    title = "No orders placed yet",
                    message = "Your top-up receipts and payment tracking will appear here.",
                )
            }
        } else {
            items(orders, key = { it.id }) { order ->
                val statusColor = when (order.status) {
                    "FULFILLED", "VERIFIED" -> CyberEmerald
                    "FAILED", "CANCELLED" -> CrimsonPulse
                    else -> SolarAmber
                }
                BlazeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${order.gameTitle} • ${order.packageLabel}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("UID: ${order.playerGameUid}", style = MaterialTheme.typography.labelMedium, color = ElectricBlue)
                            Text(
                                "₹${String.format(Locale.US, "%.0f", order.priceInr)} • ${formatShortTime(order.createdAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                            )
                        }
                        BlazePillBadge(order.status.replace("_", " "), statusColor)
                    }
                    if (order.providerTxId.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text("Tx ID: ${order.providerTxId}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 6.dp)) {
                        if (order.status == "PENDING_PAYMENT") {
                            TextButton(onClick = { onCancelOrder(order.id) }) {
                                Text("Cancel", color = CrimsonPulse)
                            }
                        }
                        TextButton(onClick = { onSupportOrder(order) }) {
                            Text("Need Help?", color = ElectricBlue)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }

    val pkg = checkoutPackage
    if (pkg != null && selectedGame != null) {
        var method by remember { mutableStateOf("PROVIDER_PENDING") }
        AlertDialog(
            onDismissRequest = { checkoutPackage = null },
            containerColor = ObsidianCardElevated,
            title = { Text("Checkout Summary", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${selectedGame.title} — ${pkg.label}", style = MaterialTheme.typography.titleMedium, color = ElectricBlue)
                    Text("Target UID: ${playerGameUid.ifBlank { "(Enter UID first)" }}", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Text("Amount: ₹${String.format(Locale.US, "%.0f", pkg.priceInr)}", style = MaterialTheme.typography.titleLarge, color = CyberEmerald)
                    Text(
                        "Payment gateway integration is configured server-side. Submitting creates a tracked PENDING_PAYMENT order without charging you here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                    )
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("PROVIDER_PENDING", "UPI", "CARD", "WALLET").forEach { m ->
                            FilterChip(selected = method == m, onClick = { method = m }, label = { Text(m.replace("_", " ")) })
                        }
                    }
                }
            },
            dismissButton = { TextButton(onClick = { checkoutPackage = null }) { Text("Cancel") } },
            confirmButton = {
                BlazeGradientButton(
                    text = "Create Order",
                    enabled = playerGameUid.trim().length >= 3,
                    onClick = {
                        onPlaceOrder(selectedGame, playerGameUid, pkg, method)
                        checkoutPackage = null
                    },
                )
            },
        )
    }
}
