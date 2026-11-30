package com.example.myapplication.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.SportyHeaderIllustration
import com.example.myapplication.ui.components.SportPrimaryGreen
import com.example.myapplication.ui.components.SportDark
import com.example.myapplication.ui.components.SportMuted
import com.example.myapplication.ui.components.SportBorder
import com.example.myapplication.ui.components.SportCard
import com.example.myapplication.ui.components.SportBackground
import com.example.myapplication.ui.theme.ErrorRed

@Composable
fun LoginScreen(
    state: AuthUiState,
    onEmailOrPhoneChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onFullNameChanged: (String) -> Unit,
    onAuthModeChanged: (AuthMode) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSubmit: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onGuestMode: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    googleSignInConfigured: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SportBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Reference Image 1: Top sports court header graphic
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                SportyHeaderIllustration(modifier = Modifier.fillMaxSize())

                // Brand Pill in the top left/center
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 22.dp, top = 16.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SportPrimaryGreen,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("🎾", fontSize = 16.sp)
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "CourtFinder",
                        color = SportDark,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp
                    )
                }
            }

            // Main clean card (Reference Image 1: Sporty Login Card)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .padding(horizontal = 20.dp)
                    .animateContentSize(),
                shape = RoundedCornerShape(28.dp),
                color = SportCard,
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, SportBorder)
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 24.dp, vertical = 24.dp)
                ) {
                    Text(
                        text = if (state.authMode == AuthMode.Login) "Login" else "Sign up",
                        color = SportDark,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.4).sp
                    )
                    Text(
                        text = if (state.authMode == AuthMode.Login)
                            "Welcome! Login to your account"
                        else
                            "Hi! Create your account to start playing",
                        color = SportMuted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
                    )

                    // Error Banner
                    AnimatedVisibility(
                        visible = state.errorMessage != null,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        state.errorMessage?.let { error ->
                            Surface(
                                color = ErrorRed.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 14.dp)
                            ) {
                                Text(
                                    text = error,
                                    color = ErrorRed,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    // Full name (Sign Up mode)
                    AnimatedVisibility(visible = state.authMode == AuthMode.SignUp) {
                        Column {
                            CleanTextField(
                                value = state.fullNameInput,
                                onValueChange = onFullNameChanged,
                                label = "Full name",
                                placeholder = "Enter your full name",
                                icon = { Icon(Icons.Default.Person, contentDescription = null, tint = SportMuted) },
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next
                            )
                            Spacer(Modifier.height(14.dp))
                        }
                    }

                    // Email or Phone
                    CleanTextField(
                        value = state.emailOrPhoneInput,
                        onValueChange = onEmailOrPhoneChanged,
                        label = "Email",
                        placeholder = if (state.authMode == AuthMode.Login) "Enter your email or phone" else "Enter your email",
                        icon = { Icon(Icons.Default.Email, contentDescription = null, tint = SportMuted) },
                        keyboardType = if (state.authMode == AuthMode.Login) KeyboardType.Text else KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )

                    // Phone (Sign Up mode)
                    AnimatedVisibility(visible = state.authMode == AuthMode.SignUp) {
                        Column {
                            Spacer(Modifier.height(14.dp))
                            CleanTextField(
                                value = state.phoneInput,
                                onValueChange = onPhoneChanged,
                                label = "Phone number (optional)",
                                placeholder = "Enter your phone number",
                                icon = { Icon(Icons.Default.Phone, contentDescription = null, tint = SportMuted) },
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Password
                    CleanTextField(
                        value = state.passwordInput,
                        onValueChange = onPasswordChanged,
                        label = "Password",
                        placeholder = "Enter your password",
                        icon = { Icon(Icons.Default.Lock, contentDescription = null, tint = SportMuted) },
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                        visualTransformation = if (state.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        onDone = onSubmit,
                        trailingContent = {
                            IconButton(onClick = onTogglePasswordVisibility) {
                                Text(
                                    text = if (state.isPasswordVisible) "Hide" else "Show",
                                    color = SportPrimaryGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    )

                    if (state.authMode == AuthMode.SignUp) {
                        Text(
                            text = "Password must be at least 10 characters.",
                            color = SportMuted,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(start = 4.dp, top = 6.dp)
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    // Primary Action Button (Reference Image 1: Solid Green CTA)
                    Button(
                        onClick = onSubmit,
                        enabled = !state.isLoading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SportPrimaryGreen,
                            contentColor = Color.White,
                            disabledContainerColor = SportPrimaryGreen.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                text = if (state.authMode == AuthMode.Login) "Log In" else "Sign up",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // Divider: "Or"
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        HorizontalDivider(Modifier.weight(1f), color = SportBorder)
                        Text(
                            text = "  Or  ",
                            color = SportMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        HorizontalDivider(Modifier.weight(1f), color = SportBorder)
                    }

                    Spacer(Modifier.height(16.dp))

                    // Google Sign-In Button (Clean white button with official Google G)
                    OutlinedButton(
                        onClick = onGoogleSignIn,
                        enabled = googleSignInConfigured && !state.isLoading,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SportBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = SportDark
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                modifier = Modifier.size(22.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("G", color = Color(0xFF4285F4), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Continue with Google",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // Mode Toggle: "Don't have an account? Create an account" / "Already have an account? Login"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (state.authMode == AuthMode.Login) "Don't have an account? " else "Already have an account? ",
                            color = SportMuted,
                            fontSize = 13.sp
                        )
                        Text(
                            text = if (state.authMode == AuthMode.Login) "Create an account" else "Login",
                            color = SportPrimaryGreen,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    onAuthModeChanged(
                                        if (state.authMode == AuthMode.Login) AuthMode.SignUp else AuthMode.Login
                                    )
                                }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Guest Mode Pill
            TextButton(
                onClick = onGuestMode,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Explore as guest →",
                    color = SportPrimaryGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Privacy Policy link
            TextButton(
                onClick = onOpenPrivacyPolicy,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Text(
                    text = "Privacy Policy & Account Deletion",
                    color = SportMuted,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun CleanTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: @Composable () -> Unit,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    onDone: (() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = SportDark,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Color(0xFF94A3B8), fontSize = 13.sp) },
            leadingIcon = icon,
            trailingIcon = trailingContent,
            singleLine = true,
            visualTransformation = visualTransformation,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = KeyboardActions(
                onDone = { onDone?.invoke() }
            ),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF8FAFC),
                unfocusedContainerColor = Color(0xFFF8FAFC),
                focusedBorderColor = SportPrimaryGreen,
                unfocusedBorderColor = SportBorder,
                focusedTextColor = SportDark,
                unfocusedTextColor = SportDark,
                cursorColor = SportPrimaryGreen
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
