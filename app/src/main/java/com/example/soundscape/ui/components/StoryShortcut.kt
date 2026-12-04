package com.example.soundscape.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soundscape.ui.theme.*

@Composable
fun StoryShortcut(
    symbol: String,
    title: String,
    detail: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(topStart = 15.dp, bottomEnd = 15.dp))
            .background(Paper)
            .border(1.dp, Line, RoundedCornerShape(topStart = 15.dp, bottomEnd = 15.dp))
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Text(symbol, color = Rose, fontSize = 24.sp)
        Spacer(Modifier.height(8.dp))
        Text(title, color = DeepWine, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text(detail, color = Muted, fontSize = 10.sp)
    }
}
