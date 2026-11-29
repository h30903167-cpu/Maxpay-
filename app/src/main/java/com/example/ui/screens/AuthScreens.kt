package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.MaxPayLogoCard
import com.example.ui.components.PuzzleSliderCaptcha
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MaxBgDark
import com.example.ui.theme.MaxBluePrimary
import com.example.ui.theme.MaxBorderDark
import com.example.ui.theme.MaxDividerDark
import com.example.ui.theme.MaxPriceRed
import com.example.ui.theme.MaxSurfaceDark
import com.example.ui.theme.MaxSurfaceElevated
import com.example.ui.theme.MaxTextMuted
import com.example.ui.theme.MaxTextPrimary
import com.example.ui.theme.MaxTextSecondary

@Composable
fun LoginScreen(
    prefilledPhone: String,
    prefilledPassword: String,
    onLogin: (phone: String, password: String, savePassword: Boolean) -> Unit,
    onForgotPassword: (phone: String, newPassword: String, onDone: () -> Unit) -> Unit,
    onGoRegister: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    var phone by remember { mutableStateOf(prefilledPhone) }
    var password by remember { mutableStateOf(prefilledPassword) }
    var passwordVisible by remember { mutableStateOf(false) }
    var savePassword by remember { mutableStateOf(prefilledPassword.isNotEmpty()) }
    var agreePrivacy by remember { mutableStateOf(true) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showForgotDialog by remember { mutableStateOf(false) }

    LaunchedEffect(prefilledPhone, prefilledPassword) {
        if (phone.isBlank() && prefilledPhone.isNotBlank()) phone = prefilledPhone
        if (password.isBlank() && prefilledPassword.isNotBlank()) password = prefilledPassword
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxBgDark)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MaxPayLogoCard()

            Spacer(modifier = Modifier.height(28.dp))

            // Phone input pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(27.dp))
                    .background(Color(0xFF14171E))
                    .border(1.dp, MaxBorderDark, RoundedCornerShape(27.dp))
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.PhoneAndroid,
                    contentDescription = "Phone number",
                    tint = MaxBluePrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                BasicTextField(
                    value = phone,
                    onValueChange = { if (it.length <= 12) phone = it.filter { ch -> ch.isDigit() } },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = MaxTextPrimary,
                        fontSize = 16.sp,
                        fontFamily = JetBrainsMonoFamily
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    cursorBrush = SolidColor(MaxBluePrimary),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("login_phone_input"),
                    decorationBox = { innerTextField ->
                        if (phone.isEmpty()) {
                            Text("Enter phone number", color = MaxTextMuted, fontSize = 15.sp)
                        }
                        innerTextField()
                    }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Password input pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(27.dp))
                    .background(Color(0xFF14171E))
                    .border(1.dp, MaxBorderDark, RoundedCornerShape(27.dp))
                    .padding(start = 18.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Password",
                    tint = MaxBluePrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                BasicTextField(
                    value = password,
                    onValueChange = { password = it },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    textStyle = TextStyle(
                        color = MaxTextPrimary,
                        fontSize = 16.sp
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    cursorBrush = SolidColor(MaxBluePrimary),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("login_password_input"),
                    decorationBox = { innerTextField ->
                        if (password.isEmpty()) {
                            Text("Enter password", color = MaxTextMuted, fontSize = 15.sp)
                        }
                        innerTextField()
                    }
                )
                IconButton(
                    onClick = { passwordVisible = !passwordVisible },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "Toggle password visibility",
                        tint = MaxTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Save Password & Forgot password row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { savePassword = !savePassword }
                        .testTag("save_password_toggle"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(if (savePassword) MaxBluePrimary else Color.Transparent)
                            .border(
                                1.5.dp,
                                if (savePassword) MaxBluePrimary else MaxTextSecondary,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (savePassword) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Save Password",
                        color = MaxBluePrimary,
                        fontSize = 14.sp
                    )
                }

                Text(
                    text = "Forgot password",
                    color = MaxBluePrimary,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { showForgotDialog = true }
                        .padding(vertical = 8.dp)
                        .testTag("forgot_password_button")
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = {
                    if (!agreePrivacy) {
                        onShowMessage("Please agree to the User Privacy Agreement first.")
                    } else if (phone.isBlank() || password.isBlank()) {
                        onShowMessage("Please enter both phone number and password.")
                    } else {
                        onLogin(phone, password, savePassword)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("login_button"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary)
            ) {
                Text(
                    text = "Login",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Agree User Privacy Agreement
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(if (agreePrivacy) MaxBluePrimary else Color.Transparent)
                        .border(
                            1.5.dp,
                            if (agreePrivacy) MaxBluePrimary else MaxTextSecondary,
                            CircleShape
                        )
                        .clickable { agreePrivacy = !agreePrivacy }
                        .testTag("privacy_checkbox"),
                    contentAlignment = Alignment.Center
                ) {
                    if (agreePrivacy) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Agree privacy",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = MaxTextSecondary)) {
                            append("Agree ")
                        }
                        withStyle(
                            SpanStyle(
                                color = MaxBluePrimary,
                                textDecoration = TextDecoration.Underline
                            )
                        ) {
                            append("\"User Privacy Agreement\"")
                        }
                    },
                    fontSize = 13.sp,
                    modifier = Modifier.clickable { showPrivacyDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            TextButton(
                onClick = onGoRegister,
                modifier = Modifier.testTag("go_register_button")
            ) {
                Text(
                    text = "Don't have an account? Register now",
                    color = MaxBluePrimary,
                    fontSize = 14.sp
                )
            }

            Surface(
                color = MaxSurfaceDark,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .border(1.dp, MaxDividerDark, RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Demo Agent Credentials",
                        color = MaxTextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Phone: 9031290589   Password: 123456",
                        color = MaxTextMuted,
                        fontSize = 12.sp,
                        fontFamily = JetBrainsMonoFamily
                    )
                }
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = MaxSurfaceElevated,
            title = { Text("MaxPay User Privacy Agreement", color = MaxTextPrimary) },
            text = {
                Text(
                    "MaxPay protects your mobile credentials, UPI handles, and transaction logs locally. " +
                        "Only link KYC-verified UPI handles belonging to your own account and never share OTPs or PINs.",
                    color = MaxTextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    agreePrivacy = true
                    showPrivacyDialog = false
                }) {
                    Text("Accept", color = MaxBluePrimary)
                }
            }
        )
    }

    if (showForgotDialog) {
        var resetPhone by remember { mutableStateOf(phone) }
        var newPass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            containerColor = MaxSurfaceElevated,
            title = { Text("Reset Password", color = MaxTextPrimary) },
            text = {
                Column {
                    OutlinedTextField(
                        value = resetPhone,
                        onValueChange = { resetPhone = it.filter { c -> c.isDigit() } },
                        label = { Text("Registered Phone") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it },
                        label = { Text("New Password (min 6 chars)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onForgotPassword(resetPhone, newPass) {
                        password = newPass
                        showForgotDialog = false
                    }
                }) {
                    Text("Update", color = MaxBluePrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotDialog = false }) {
                    Text("Cancel", color = MaxTextSecondary)
                }
            }
        )
    }
}

@Composable
fun RegisterScreen(
    onRegister: (
        phone: String,
        password: String,
        confirmPassword: String,
        inviterCode: String,
        captchaVerified: Boolean
    ) -> Unit,
    onGoLogin: () -> Unit
) {
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var inviterCode by remember { mutableStateOf("DzuSw3NMN2") }
    var captchaVerified by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A00E6), Color(0xFF1300B5))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Welcome hero image with crisp "welcome" text
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_welcome_banner),
                    contentDescription = "Welcome to MaxPay",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 26.dp)
                ) {
                    Text(
                        text = "welcome",
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "MaxPay Agent Portal",
                        color = Color(0xFFBAE6FD),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Dark form card matching Screenshot 8
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                color = MaxBgDark,
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    RegisterFormRow(
                        label = "Phone",
                        value = phone,
                        onValueChange = { if (it.length <= 12) phone = it.filter { c -> c.isDigit() } },
                        placeholder = "Enter phone number",
                        keyboardType = KeyboardType.Phone,
                        testTag = "register_phone_input"
                    )
                    HorizontalDivider(color = MaxDividerDark)

                    RegisterFormRow(
                        label = "Password",
                        value = password,
                        onValueChange = { password = it },
                        placeholder = "Enter password",
                        isPassword = true,
                        testTag = "register_password_input"
                    )
                    HorizontalDivider(color = MaxDividerDark)

                    RegisterFormRow(
                        label = "Confirm",
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        placeholder = "Password, Again",
                        isPassword = true,
                        testTag = "register_confirm_input"
                    )
                    HorizontalDivider(color = MaxDividerDark)

                    RegisterFormRow(
                        label = "Invitercode",
                        value = inviterCode,
                        onValueChange = { inviterCode = it },
                        placeholder = "Optional inviter code",
                        testTag = "register_inviter_input"
                    )
                    HorizontalDivider(color = MaxDividerDark)

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Slider verification",
                            color = MaxTextSecondary,
                            fontSize = 15.sp
                        )
                        Text(
                            text = " *",
                            color = MaxPriceRed,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    PuzzleSliderCaptcha(
                        isVerified = captchaVerified,
                        onVerifiedChange = { captchaVerified = it }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "Already have an account, Go login",
                            color = MaxBluePrimary,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .clickable { onGoLogin() }
                                .padding(vertical = 6.dp)
                                .testTag("go_login_button")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            onRegister(phone, password, confirmPassword, inviterCode, captchaVerified)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("register_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary)
                    ) {
                        Text(
                            text = "Register",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun RegisterFormRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = MaxTextPrimary,
            fontSize = 15.sp,
            modifier = Modifier.width(106.dp)
        )
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) KeyboardType.Password else keyboardType
            ),
            textStyle = TextStyle(
                color = MaxTextPrimary,
                fontSize = 15.sp
            ),
            cursorBrush = SolidColor(MaxBluePrimary),
            modifier = Modifier
                .weight(1f)
                .testTag(testTag),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(text = placeholder, color = MaxTextMuted, fontSize = 15.sp)
                }
                inner()
            }
        )
    }
}
