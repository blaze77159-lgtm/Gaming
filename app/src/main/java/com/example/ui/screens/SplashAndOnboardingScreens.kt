package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.ui.components.BlazeCard
import com.example.ui.components.BlazeGradientButton
import com.example.ui.components.BlazePillBadge
import com.example.ui.theme.CrimsonPulse
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BlazeSplashScreen(onFinished: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.78f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "logo_scale",
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(650),
        label = "logo_alpha",
    )

    LaunchedEffect(Unit) {
        visible = true
        delay(1450L)
        onFinished()
    }

    Box(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        Image(
            painter = painterResource(R.drawable.img_splash_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VoidBlack.copy(alpha = 0.35f)),
        )
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(alpha)
                .scale(scale)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_blaze_logo),
                contentDescription = "BLAZE GAMING Logo",
                modifier = Modifier
                    .size(116.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .border(
                        2.dp,
                        Brush.linearGradient(listOf(NeonPurple, ElectricBlue)),
                        RoundedCornerShape(28.dp),
                    ),
                contentScale = ContentScale.Crop,
            )
            Spacer(Modifier.height(22.dp))
            Text(
                text = "BLAZE GAMING",
                style = MaterialTheme.typography.displayLarge,
                color = TextPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Play Together. Connect Everywhere.",
                style = MaterialTheme.typography.titleMedium,
                color = ElectricBlue,
                textAlign = TextAlign.Center,
            )
        }
        Text(
            text = "MADE BY BLAZE",
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 28.dp),
        )
    }
}

private data class OnboardingPageData(
    val imageRes: Int,
    val badge: String,
    val title: String,
    val subtitle: String,
)

@Composable
fun BlazeOnboardingScreen(onComplete: () -> Unit) {
    val pages = remember {
        listOf(
            OnboardingPageData(
                R.drawable.img_hero_arena,
                "MULTI-GAME HUB",
                "Every Arena. One Squad.",
                "Connect across Free Fire, BGMI, Valorant, COD Mobile, Minecraft, Roblox, GTA V, and more.",
            ),
            OnboardingPageData(
                R.drawable.img_game_br,
                "COMMUNITY & CALLS",
                "Chat, Squad Up & Go Live.",
                "Discord-style channels, direct messages, friend requests, and real-time voice/video room signaling.",
            ),
            OnboardingPageData(
                R.drawable.img_game_fps,
                "SAFE & TRANSPARENT",
                "Verified Stats & Top-Ups.",
                "Track profiles, compare squads, and place authorized UID-only top-up orders without sharing passwords.",
            ),
        )
    }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { idx ->
            val page = pages[idx]
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(page.imageRes),
                    contentDescription = page.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    VoidBlack.copy(alpha = 0.25f),
                                    VoidBlack.copy(alpha = 0.65f),
                                    VoidBlack.copy(alpha = 0.96f),
                                )
                            )
                        )
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("BLAZE GAMING", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            TextButton(onClick = onComplete) {
                Text("Skip", color = ElectricBlue, style = MaterialTheme.typography.labelLarge)
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val active = pages[pagerState.currentPage]
            BlazePillBadge(active.badge, NeonPurple)
            Spacer(Modifier.height(14.dp))
            Text(
                text = active.title,
                style = MaterialTheme.typography.displayMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = active.subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(pages.size) { i ->
                    val selected = i == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(if (selected) 26.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (selected) ElectricBlue else ObsidianOutline)
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            BlazeGradientButton(
                text = if (pagerState.currentPage == pages.lastIndex) "Enter Arena" else "Next",
                onClick = {
                    if (pagerState.currentPage == pages.lastIndex) onComplete()
                    else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_next_button"),
            )
        }
    }
}

@Composable
fun BlazeAuthScreen(onAuthSuccess: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showProvidersDialog by remember { mutableStateOf(false) }

    // Silent auto sign-in check for returning users
    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope,
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        Image(
            painter = painterResource(R.drawable.img_splash_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(VoidBlack.copy(alpha = 0.4f), VoidBlack.copy(alpha = 0.9f))
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_blaze_logo),
                contentDescription = "BLAZE GAMING emblem",
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(2.dp, Brush.linearGradient(listOf(NeonPurple, ElectricBlue)), RoundedCornerShape(24.dp)),
                contentScale = ContentScale.Crop,
            )
            Spacer(Modifier.height(18.dp))
            Text("BLAZE GAMING", style = MaterialTheme.typography.displayMedium, color = TextPrimary)
            Spacer(Modifier.height(6.dp))
            Text(
                "Play Together. Connect Everywhere.",
                style = MaterialTheme.typography.bodyLarge,
                color = ElectricBlue,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(26.dp))

            BlazeCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.SportsEsports, contentDescription = null, tint = NeonPurple)
                    Text("Multi-game profiles, squads & store", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.Groups, contentDescription = null, tint = ElectricBlue)
                    Text("Global chat, DMs & voice/video rooms", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = CyberEmerald)
                    Text("Zero-trust verified account security", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                }
            }

            Spacer(Modifier.height(24.dp))

            if (errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CrimsonPulse.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, CrimsonPulse.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                ) {
                    Text(
                        text = errorMessage ?: "",
                        color = CrimsonPulse,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            Button(
                onClick = {
                    errorMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                        },
                    )
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_sign_in_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = VoidBlack),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = VoidBlack,
                        strokeWidth = 2.5.dp,
                    )
                } else {
                    Icon(Icons.Default.AccountCircle, contentDescription = null, tint = VoidBlack, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Continue with Google",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = VoidBlack,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = { showProvidersDialog = true },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ObsidianOutline),
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Other Sign-In Options", color = TextSecondary, style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.height(22.dp))
            Text(
                text = "Made by Blaze • Verified Google Auth required for secure access",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
            )
        }
    }

    if (showProvidersDialog) {
        AlertDialog(
            onDismissRequest = { showProvidersDialog = false },
            containerColor = ObsidianCard,
            title = { Text("Authentication Providers", color = TextPrimary, style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Google Sign-In is live and secured through Jetpack Credential Manager and Firebase Authentication.\n\n" +
                        "Optional providers (Email/Password, Mobile OTP, and Facebook OAuth) require enabling in the Firebase Console and registering OAuth credentials before activating them in production.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(onClick = { showProvidersDialog = false }) {
                    Text("Got it", color = ElectricBlue)
                }
            },
        )
    }
}
