package com.example.ui.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.auth.AuthManager

// Specific Colors from Image
val BgDark = Color(0xFF0D0A14)
val CardDark = Color(0xFF13101C)
val InputBg = Color(0xFF181524)
val InputBorder = Color(0xFF2E2A44)
val GradientStart = Color(0xFF6B42FF)
val GradientEnd = Color(0xFFED3BFF)
val TextGray = Color(0xFFA19DB0)

@Composable
fun LoginScreen(
    authManager: AuthManager,
    onLoginSuccess: () -> Unit
) {
    var isLoginMode by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(CardDark)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Logo Placeholder (Approximation of the image)
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF8A2BE2), Color(0xFF4B0082))))
                    .border(2.dp, Brush.linearGradient(listOf(Color(0xFF33D0FF), Color(0xFFE433FF))), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "AI",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 40.sp,
                    style = TextStyle(letterSpacing = (-1).sp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (isLoginMode) "Login" else "Create Account",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))
            
            // Decorative dividers with star
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(modifier = Modifier.width(32.dp).height(1.dp).background(TextGray.copy(alpha = 0.5f)))
                Text(" ✨ ", color = Color(0xFFE433FF), fontSize = 16.sp)
                Spacer(modifier = Modifier.width(32.dp).height(1.dp).background(TextGray.copy(alpha = 0.5f)))
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isLoginMode) "Welcome back to AI Poster Maker" else "Sign up to start creating amazing posters",
                color = TextGray,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedInputField(
                value = username,
                onValueChange = { username = it; error = null },
                hint = "Username",
                leadingIcon = {
                    Icon(Icons.Outlined.Person, contentDescription = null, tint = TextGray)
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedInputField(
                value = password,
                onValueChange = { password = it; error = null },
                hint = "Password",
                isPassword = true,
                passwordVisible = passwordVisible,
                onVisibilityChange = { passwordVisible = it },
                leadingIcon = {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = TextGray)
                }
            )

            AnimatedVisibility(visible = !isLoginMode) {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedInputField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; error = null },
                        hint = "Confirm Password",
                        isPassword = true,
                        passwordVisible = confirmPasswordVisible,
                        onVisibilityChange = { confirmPasswordVisible = it },
                        leadingIcon = {
                            Icon(Icons.Outlined.Lock, contentDescription = null, tint = TextGray)
                        }
                    )
                }
            }

            if (error != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Gradient Action Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.horizontalGradient(listOf(GradientStart, GradientEnd)))
                    .clickable {
                        if (username.isBlank() || password.isBlank()) {
                            error = "Please fill all fields"
                            return@clickable
                        }
                        if (!isLoginMode && password != confirmPassword) {
                            error = "Passwords do not match"
                            return@clickable
                        }
                        authManager.login(username)
                        onLoginSuccess()
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isLoginMode) "Login" else "Create Account",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "→", color = Color.White, fontSize = 20.sp)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // OR Divider
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.weight(1f).height(1.dp).background(InputBorder))
                Text(
                    text = "OR",
                    color = TextGray,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.weight(1f).height(1.dp).background(InputBorder))
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Bottom text
            Text(
                text = buildAnnotatedString {
                    if (isLoginMode) {
                        append("Don't have an account? ")
                        withStyle(SpanStyle(color = GradientEnd)) {
                            append("Sign Up")
                        }
                    } else {
                        append("Already have an account? ")
                        withStyle(SpanStyle(color = GradientEnd)) {
                            append("Login")
                        }
                    }
                },
                color = TextGray,
                fontSize = 14.sp,
                modifier = Modifier.clickable {
                    isLoginMode = !isLoginMode
                    error = null
                }
            )

            Spacer(modifier = Modifier.height(32.dp))
            HorizontalDivider(color = InputBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(24.dp))

            // Footer
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .border(1.dp, GradientEnd, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Code,
                        contentDescription = "Code",
                        tint = GradientEnd,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = buildAnnotatedString {
                        append("Developed By ")
                        withStyle(SpanStyle(color = GradientEnd)) {
                            append("आर्यन तिवारी")
                        }
                    },
                    color = TextGray,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun OutlinedInputField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onVisibilityChange: (Boolean) -> Unit = {},
    leadingIcon: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(InputBg)
            .border(1.dp, InputBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            leadingIcon()
            Spacer(modifier = Modifier.width(16.dp))
            
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(text = hint, color = TextGray, fontSize = 16.sp)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                    singleLine = true,
                    cursorBrush = SolidColor(GradientEnd),
                    visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
                    keyboardOptions = KeyboardOptions(keyboardType = if (isPassword) KeyboardType.Password else KeyboardType.Text)
                )
            }

            if (isPassword) {
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = { onVisibilityChange(!passwordVisible) }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = "Toggle Visibility",
                        tint = TextGray
                    )
                }
            }
        }
    }
}
