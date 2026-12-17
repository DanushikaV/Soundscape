package com.example.soundscape.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soundscape.ui.components.*
import com.example.soundscape.ui.theme.*

@Composable
fun LoginScreen(
    onAuthenticate: (String, String, String?, String?, (Boolean, String?) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var isSignUpMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    ScreenFrame(modifier.padding(top = 28.dp)) {
        OrnateHeader(
            "Welcome to Soundscape",
            if (isSignUpMode) "Create Account" else "Sign In",
            "Your personal sanctuary for music and memories."
        )

        Spacer(Modifier.height(14.dp))

        if (!errorMessage.isNullOrBlank()) {
            Text(
                errorMessage!!,
                color = Rose,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )
        }

        if (isSignUpMode) {
            FormField("FULL NAME", name, {
                name = it
                errorMessage = null
            }, "Enter your full name")

            Spacer(Modifier.height(13.dp))

            FormField("USERNAME", username, {
                username = it
                errorMessage = null
            }, "Choose a username (e.g., @melody)")

            Spacer(Modifier.height(13.dp))
        }

        FormField("EMAIL ADDRESS", email, {
            email = it
            errorMessage = null
        }, "Enter your email (e.g., user@domain.com)")

        Spacer(Modifier.height(13.dp))

        FormField("PASSWORD", password, {
            password = it
            errorMessage = null
        }, "Enter your password")

        Spacer(Modifier.height(21.dp))

        ActionButton(
            if (isSignUpMode) "✦   CREATE ACCOUNT   ✦" else "✦   SIGN IN   ✦",
            enabled = email.isNotBlank() && password.isNotBlank() && (!isSignUpMode || (name.isNotBlank() && username.isNotBlank()))
        ) {
            onAuthenticate(
                email,
                password,
                if (isSignUpMode) name else null,
                if (isSignUpMode) username else null
            ) { success, error ->
                if (!success) {
                    errorMessage = error ?: "Authentication failed. Please check your details."
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                if (isSignUpMode) "Already have an account? " else "Don't have an account? ",
                color = Muted,
                fontSize = 12.sp
            )
            Text(
                if (isSignUpMode) "Sign In" else "Sign Up",
                color = Wine,
                fontSize = 12.sp,
                fontFamily = FontFamily.Serif,
                modifier = Modifier.clickable {
                    isSignUpMode = !isSignUpMode
                    errorMessage = null
                }
            )
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "“Where every melody becomes a chapter of your story.”",
            color = Muted,
            fontSize = 12.sp,
            fontFamily = FontFamily.Serif,
            fontStyle = FontStyle.Italic,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
