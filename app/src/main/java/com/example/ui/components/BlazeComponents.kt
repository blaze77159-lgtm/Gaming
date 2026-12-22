package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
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
import com.example.ui.theme.VoidBlack
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

fun gameCoverRes(coverKey: String): Int = when (coverKey) {
    "BR" -> R.drawable.img_game_br
    "FPS" -> R.drawable.img_game_fps
    "SANDBOX" -> R.drawable.img_game_sandbox
    else -> R.drawable.img_hero_arena
}

fun formatShortTime(ts: Timestamp?): String {
    val date = ts?.toDate() ?: return "Just now"
    return SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(date)
}

fun blazeGradient(): Brush = Brush.linearGradient(
    colors = listOf(NeonPurple, ElectricBlue),
    start = Offset.Zero,
    end = Offset(600f, 300f),
)

@Composable
fun BlazeCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    accentBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val bgColor = if (elevated) ObsidianCardElevated else ObsidianCard
    val border = if (accentBorder) {
        BorderStroke(1.dp, Brush.linearGradient(listOf(NeonPurple.copy(alpha = 0.7f), ElectricBlue.copy(alpha = 0.7f))))
    } else {
        BorderStroke(1.dp, ObsidianOutline)
    }

    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Surface(
        modifier = modifier
            .clip(shape)
            .then(clickMod),
        shape = shape,
        color = bgColor,
        border = border,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun BlazeGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = ObsidianCardElevated,
            contentColor = PureWhite,
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (enabled) blazeGradient() else Brush.linearGradient(listOf(ObsidianOutline, ObsidianOutline))
                )
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = PureWhite,
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (enabled) PureWhite else TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun BlazePillBadge(
    text: String,
    color: Color = NeonPurple,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(99.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1,
        )
    }
}

@Composable
fun BlazeSectionHeader(
    title: String,
    subtitle: String? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (actionText != null && onAction != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.labelLarge,
                    color = ElectricBlue,
                )
            }
        }
    }
}

@Composable
fun PlayerAvatarOrb(
    name: String,
    online: Boolean = false,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "B"
    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(NeonPurple.copy(alpha = 0.85f), ElectricBlue.copy(alpha = 0.85f))))
                .border(1.5.dp, PureWhite.copy(alpha = 0.25f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initial,
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
                fontWeight = FontWeight.Bold,
            )
        }
        if (online) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(CyberEmerald)
                    .border(2.dp, VoidBlack, CircleShape),
            )
        }
    }
}

@Composable
fun GameCoverBanner(
    coverKey: String,
    title: String,
    modifier: Modifier = Modifier,
    badge: String? = null,
) {
    Box(modifier = modifier.clip(RoundedCornerShape(14.dp))) {
        Image(
            painter = painterResource(gameCoverRes(coverKey)),
            contentDescription = "$title cover artwork",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, VoidBlack.copy(alpha = 0.85f))
                    )
                )
        )
        if (!badge.isNullOrBlank()) {
            BlazePillBadge(
                text = badge,
                color = SolarAmber,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
            )
        }
    }
}

@Composable
fun BlazeEmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    BlazeCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(NeonPurple.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Spacer(Modifier.height(4.dp))
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
            )
            if (actionText != null && onAction != null) {
                Spacer(Modifier.height(14.dp))
                BlazeGradientButton(text = actionText, onClick = onAction)
            }
        }
    }
}

@Composable
fun StatBarChart(
    bars: List<Pair<String, Float>>,
    barColor: Color = ElectricBlue,
    modifier: Modifier = Modifier,
) {
    val maxVal = (bars.maxOfOrNull { it.second } ?: 1f).coerceAtLeast(1f)
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            val count = bars.size.coerceAtLeast(1)
            val gap = 16.dp.toPx()
            val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(10f)
            bars.forEachIndexed { idx, (_, value) ->
                val ratio = (value / maxVal).coerceIn(0.05f, 1f)
                val barHeight = size.height * ratio
                val x = idx * (barWidth + gap)
                // Background track
                drawRoundRect(
                    color = ObsidianOutline.copy(alpha = 0.55f),
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(10f, 10f),
                )
                // Foreground gradient bar
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(NeonPurple, barColor)),
                    topLeft = Offset(x, size.height - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(10f, 10f),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            bars.forEach { (label, value) ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = if (value % 1f == 0f) value.toInt().toString() else String.format(Locale.US, "%.1f", value),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        maxLines = 1,
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun CompareBarsChart(
    leftName: String,
    rightName: String,
    metrics: List<Triple<String, Float, Float>>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BlazePillBadge(leftName.take(16), NeonPurple)
            BlazePillBadge(rightName.take(16), ElectricBlue)
        }
        metrics.forEach { (label, leftVal, rightVal) ->
            val max = maxOf(leftVal, rightVal, 1f)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1f", leftVal),
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonPurple,
                    )
                    Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text(
                        text = String.format(Locale.US, "%.1f", rightVal),
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricBlue,
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                ) {
                    val half = (size.width - 8.dp.toPx()) / 2f
                    val lw = (leftVal / max).coerceIn(0f, 1f) * half
                    val rw = (rightVal / max).coerceIn(0f, 1f) * half
                    drawRoundRect(ObsidianOutline, Offset(0f, 0f), Size(half, size.height), CornerRadius(6f, 6f))
                    drawRoundRect(NeonPurple, Offset(half - lw, 0f), Size(lw, size.height), CornerRadius(6f, 6f))
                    drawRoundRect(ObsidianOutline, Offset(half + 8.dp.toPx(), 0f), Size(half, size.height), CornerRadius(6f, 6f))
                    drawRoundRect(ElectricBlue, Offset(half + 8.dp.toPx(), 0f), Size(rw, size.height), CornerRadius(6f, 6f))
                }
            }
        }
    }
}
