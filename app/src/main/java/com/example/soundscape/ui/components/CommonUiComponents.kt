package com.example.soundscape.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soundscape.ui.theme.*

@Composable
fun ScreenFrame(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Parchment)
            .padding(horizontal = 18.dp),
        content = content
    )
}

@Composable
fun OrnateHeader(kicker: String, title: String, subtitle: String? = null) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).height(1.dp).background(Gold))
            Text(" ✦ ", color = Gold, fontSize = 13.sp)
            Box(Modifier.weight(1f).height(1.dp).background(Gold))
        }

        Spacer(Modifier.height(10.dp))

        Text(
            kicker.uppercase(),
            color = Rose,
            fontSize = 10.sp,
            letterSpacing = 2.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(3.dp))

        Text(
            title,
            color = DeepWine,
            fontSize = 30.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Normal,
            fontFamily = FontFamily.Serif,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        if (subtitle != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                subtitle,
                color = Muted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).height(1.dp).background(Line))
            Text("  ◇  ", color = Gold, fontSize = 12.sp)
            Box(Modifier.weight(1f).height(1.dp).background(Line))
        }

        Spacer(Modifier.height(17.dp))
    }
}

@Composable
fun ChapterLabel(number: String, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(number, color = Rose, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.width(9.dp))
        Text(title.uppercase(), color = Wine, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
        Spacer(Modifier.width(9.dp))
        Box(Modifier.weight(1f).height(1.dp).background(Line))
    }
}

@Composable
fun EmptyState(title: String, subtitle: String) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 55.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("✧", color = Gold, fontSize = 34.sp)
        Spacer(Modifier.height(10.dp))
        Text(title, color = DeepWine, fontSize = 18.sp, fontFamily = FontFamily.Serif)
        Spacer(Modifier.height(5.dp))
        Text(subtitle, color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun FormField(label: String, value: String, onValueChange: (String) -> Unit, placeholder: String) {
    Column {
        Text(label, color = Wine, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(6.dp))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Muted) },
            singleLine = true,
            shape = RoundedCornerShape(9.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = otomeFieldColors()
        )
    }
}

@Composable
fun otomeFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Ink,
    unfocusedTextColor = Ink,
    focusedContainerColor = Paper,
    unfocusedContainerColor = Paper,
    focusedBorderColor = Rose,
    unfocusedBorderColor = Line,
    cursorColor = Wine,
    focusedLeadingIconColor = Rose,
    unfocusedLeadingIconColor = Rose
)

@Composable
fun BackHeader(eyebrow: String, title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Wine)
        }

        Column(Modifier.weight(1f)) {
            Text(eyebrow, color = Rose, fontSize = 9.sp, letterSpacing = 1.8.sp)
            Text(title, color = DeepWine, fontSize = 27.sp, fontFamily = FontFamily.Serif)
        }
    }

    Spacer(Modifier.height(9.dp))
    Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
    Spacer(Modifier.height(19.dp))
}

@Composable
fun SettingsSwitchItem(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(9.dp))
            .background(Paper).border(1.dp, Line, RoundedCornerShape(9.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = DeepWine, fontSize = 13.sp)

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = White,
                checkedTrackColor = Wine,
                uncheckedThumbColor = White,
                uncheckedTrackColor = Line,
                uncheckedBorderColor = Line
            )
        )
    }
}

@Composable
fun SettingsButtonItem(title: String, onClick: () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(9.dp))
            .background(Paper).border(1.dp, Line, RoundedCornerShape(9.dp))
            .clickable { onClick() }.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = DeepWine, fontSize = 13.sp)
        Spacer(Modifier.weight(1f))
        Text("›", color = Gold, fontSize = 22.sp)
    }
}

@Composable
fun ActionButton(
    text: String,
    container: Color = Wine,
    content: Color = White,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(49.dp),
        shape = RoundedCornerShape(topStart = 13.dp, bottomEnd = 13.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = Line,
            disabledContentColor = Muted
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
    }
}

@Composable
fun FeatureItem(feature: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("✧", color = Gold, fontSize = 17.sp)
        Spacer(Modifier.width(12.dp))
        Text(feature, color = DeepWine, fontSize = 13.sp)
    }
}

@Composable
fun ProfileListItem(icon: ImageVector, title: String, onClick: () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(9.dp))
            .background(Paper).border(1.dp, Line, RoundedCornerShape(9.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Rose, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(12.dp))
        Text(title, color = DeepWine, fontSize = 13.sp)
        Spacer(Modifier.weight(1f))
        Text("›", color = Gold, fontSize = 22.sp)
    }
}
