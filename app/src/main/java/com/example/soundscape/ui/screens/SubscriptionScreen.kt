package com.example.soundscape.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soundscape.ui.components.*
import com.example.soundscape.ui.theme.*

@Composable
fun SubscriptionScreen(
    isPremium: Boolean,
    onUpdateSubscription: (Boolean) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Parchment),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp)
    ) {
        item {
            BackHeader("SPECIAL ACCESS", "Membership", onNavigateBack)

            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 24.dp, bottomEnd = 24.dp))
                    .background(Brush.verticalGradient(listOf(Wine, DeepWine)))
                    .border(1.dp, Gold, RoundedCornerShape(topStart = 24.dp, bottomEnd = 24.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("✦  SOUNDscape SELECT  ✦", color = Gold, fontSize = 9.sp, letterSpacing = 1.8.sp)
                    Spacer(Modifier.height(13.dp))

                    Text(
                        if (isPremium) "Premium Access" else "Your Current Plan",
                        color = White,
                        fontSize = 25.sp,
                        fontFamily = FontFamily.Serif
                    )

                    Spacer(Modifier.height(7.dp))

                    Text(
                        if (isPremium) "Your music room is fully unlocked." else "A little more room for your music.",
                        color = PaleRose,
                        fontSize = 12.sp
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        if (isPremium) "ACTIVE MEMBER" else "FREE MEMBER",
                        color = Gold,
                        fontSize = 9.sp,
                        letterSpacing = 2.sp
                    )
                }
            }

            Spacer(Modifier.height(23.dp))
            ChapterLabel("01", "Included features")
            Spacer(Modifier.height(12.dp))

            listOf("Ad-free listening", "High quality audio", "Offline downloads", "Unlimited skips").forEach {
                FeatureItem(it)
            }

            Spacer(Modifier.height(23.dp))

            if (!isPremium) {
                ActionButton("✦   UPGRADE TO PREMIUM   ✦") { onUpdateSubscription(true) }
            } else {
                ActionButton("CANCEL SUBSCRIPTION", container = Paper, content = Wine) {
                    onUpdateSubscription(false)
                }
            }
        }
    }
}
