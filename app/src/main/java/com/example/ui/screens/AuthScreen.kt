package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.NexusViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(viewModel: NexusViewModel) {
    var isSignUp by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    // 2FA Flow states
    var is2FAStage by remember { mutableStateOf(false) }
    var otpCode by remember { mutableStateOf("") }
    var selected2FAMethod by remember { mutableStateOf("SMS / Email OTP") }
    var simulatedOTP by remember { mutableStateOf("582490") }
    var showNotification by remember { mutableStateOf(false) }
    var notificationMessage by remember { mutableStateOf("") }
    var authProviderSelected by remember { mutableStateOf("Email") }

    // Dialog states
    var showGoogleDialog by remember { mutableStateOf(false) }
    var showAppleDialog by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Trigger simulated OTP notifications
    LaunchedEffect(is2FAStage, selected2FAMethod) {
        if (is2FAStage) {
            delay(1000)
            val randomOtp = (100000..999999).random().toString()
            simulatedOTP = randomOtp
            notificationMessage = if (selected2FAMethod == "SMS / Email OTP") {
                "🔑 Nexus OTP code: $randomOtp (Simulated SMS / Email)"
            } else {
                "🛡️ Google Authenticator: $randomOtp (Nexus TOTP Key)"
            }
            showNotification = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSlateBackground)
    ) {
        // Main Scrollable Area
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // --- App Logo & Heading Block ---
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(CardBackground)
                        .border(1.dp, BorderColor, RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_app_icon),
                        contentDescription = "Nexus Hub Logo",
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }

                Text(
                    text = "NEXUS HUB",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD0BCFF),
                    letterSpacing = 3.sp
                )

                Text(
                    text = if (is2FAStage) "Two-Factor Auth" else if (isSignUp) "Create Account" else "Welcome Back",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (is2FAStage) "Confirm your identity to enter your workspace" 
                           else "Synchronized and highly secure academic nexus",
                    fontSize = 12.sp,
                    color = Color(0xFF938F99),
                    textAlign = TextAlign.Center
                )
            }

            // --- 2-FACTOR AUTHENTICATION CONTAINER ---
            if (is2FAStage) {
                // Bento box layout for 2FA
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Method Selection Row (Bento Grid)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            modifier = Modifier
                                .weight(1.0f)
                                .height(80.dp)
                                .clickable { selected2FAMethod = "SMS / Email OTP" }
                                .border(
                                    1.dp,
                                    if (selected2FAMethod == "SMS / Email OTP") Color(0xFFD0BCFF) else BorderColor,
                                    RoundedCornerShape(16.dp)
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected2FAMethod == "SMS / Email OTP") Color(0xFF332D41) else CardBackground
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.Start
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Sms,
                                        contentDescription = "SMS",
                                        tint = if (selected2FAMethod == "SMS / Email OTP") Color(0xFFEFB8C8) else Color(0xFF938F99),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        "SMS / Email",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Text("Simulated delivery", fontSize = 9.sp, color = Color(0xFF938F99))
                            }
                        }

                        Card(
                            modifier = Modifier
                                .weight(1.0f)
                                .height(80.dp)
                                .clickable { selected2FAMethod = "Authenticator App" }
                                .border(
                                    1.dp,
                                    if (selected2FAMethod == "Authenticator App") Color(0xFFD0BCFF) else BorderColor,
                                    RoundedCornerShape(16.dp)
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected2FAMethod == "Authenticator App") Color(0xFF332D41) else CardBackground
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.Start
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Security,
                                        contentDescription = "TOTP",
                                        tint = if (selected2FAMethod == "Authenticator App") Color(0xFFEFB8C8) else Color(0xFF938F99),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        "Authenticator",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Text("TOTP secure key", fontSize = 9.sp, color = Color(0xFF938F99))
                            }
                        }
                    }

                    // Main 2FA OTP Entry (Bento Card)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderColor, RoundedCornerShape(24.dp)),
                        colors = CardDefaults.cardColors(containerColor = CardBackground),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "ENTER 6-DIGIT SECURITY CODE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF938F99),
                                letterSpacing = 1.sp
                            )

                            // Visual OTP Display Blocks
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (i in 0 until 6) {
                                    val digit = if (otpCode.length > i) otpCode[i].toString() else ""
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF141218))
                                            .border(
                                                width = 1.dp,
                                                color = if (otpCode.length == i) Color(0xFFD0BCFF) else BorderColor,
                                                shape = RoundedCornerShape(10.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = digit,
                                            color = Color.White,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // Info or feedback
                            Text(
                                text = if (otpCode.length < 6) "Tap the keypad below to verify" else "Ready to submit",
                                fontSize = 11.sp,
                                color = if (otpCode.length == 6) Color(0xFFEADDFF) else Color(0xFF938F99)
                            )
                        }
                    }

                    // Numeric Pad (Bento Grid Style)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderColor, RoundedCornerShape(24.dp)),
                        colors = CardDefaults.cardColors(containerColor = CardBackground),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val keys = listOf(
                                listOf("1", "2", "3"),
                                listOf("4", "5", "6"),
                                listOf("7", "8", "9"),
                                listOf("CLEAR", "0", "VERIFY")
                            )

                            keys.forEach { rowKeys ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    rowKeys.forEach { key ->
                                        val isActionKey = key == "CLEAR" || key == "VERIFY"
                                        Button(
                                            onClick = {
                                                when (key) {
                                                    "CLEAR" -> {
                                                        if (otpCode.isNotEmpty()) otpCode = otpCode.dropLast(1)
                                                    }
                                                    "VERIFY" -> {
                                                        if (otpCode == simulatedOTP || otpCode == "123456") {
                                                            val finalName = if (isSignUp) name else "Alex"
                                                            val finalEmail = if (email.isNotBlank()) email else "alex.doe@student.dev"
                                                            viewModel.login(finalEmail, finalName, authProviderSelected)
                                                        } else {
                                                            scope.launch {
                                                                notificationMessage = "❌ Invalid OTP Code. Try again!"
                                                                showNotification = true
                                                                delay(2000)
                                                                showNotification = false
                                                            }
                                                        }
                                                    }
                                                    else -> {
                                                        if (otpCode.length < 6) otpCode += key
                                                    }
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (key == "VERIFY") Color(0xFFEADDFF) 
                                                                 else if (key == "CLEAR") Color(0xFF332D41)
                                                                 else Color(0xFF1C1B1F)
                                            ),
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier
                                                .weight(1.0f)
                                                .height(52.dp),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text(
                                                text = key,
                                                fontSize = if (isActionKey) 11.sp else 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (key == "VERIFY") Color(0xFF21005D) else Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Back button to login
                    Button(
                        onClick = { is2FAStage = false; otpCode = "" },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("← Back to Credentials Entry", color = Color(0xFFD0BCFF), fontSize = 13.sp)
                    }
                }
            } else {
                // --- TRADITIONAL AUTHENTICATION AND FEDERATED BENTO ---

                // Tab Switcher Bento Box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(Color(0xFF2B2930))
                        .border(1.dp, BorderColor, RoundedCornerShape(26.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.0f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(22.dp))
                            .background(if (!isSignUp) Color(0xFF141218) else Color.Transparent)
                            .clickable { isSignUp = false }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Sign In",
                            color = if (!isSignUp) Color(0xFFD0BCFF) else Color(0xAAFFFFFF),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1.0f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(22.dp))
                            .background(if (isSignUp) Color(0xFF141218) else Color.Transparent)
                            .clickable { isSignUp = true }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Sign Up",
                            color = if (isSignUp) Color(0xFFD0BCFF) else Color(0xAAFFFFFF),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                // Main form (Bento Grid block)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderColor, RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = if (isSignUp) "ENTER DETAILS TO JOIN" else "SECURE CREDENTIAL LOGIN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF938F99),
                            letterSpacing = 1.sp
                        )

                        if (isSignUp) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Full Name", color = Color(0xFF938F99)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_name_field"),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFFD0BCFF),
                                    unfocusedBorderColor = BorderColor,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF938F99)) }
                            )
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address", color = Color(0xFF938F99)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_email_field"),
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFFD0BCFF),
                                    unfocusedBorderColor = BorderColor,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                            ),
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF938F99)) }
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password", color = Color(0xFF938F99)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_password_field"),
                            shape = RoundedCornerShape(12.dp),
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFFD0BCFF),
                                    unfocusedBorderColor = BorderColor,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                            ),
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF938F99)) },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Toggle password visibility",
                                        tint = Color(0xFF938F99)
                                    )
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Next/Submit Button
                        Button(
                            onClick = {
                                if (email.isNotBlank() && password.isNotBlank() && (!isSignUp || name.isNotBlank())) {
                                    authProviderSelected = "Email"
                                    is2FAStage = true
                                } else {
                                    scope.launch {
                                        notificationMessage = "⚠️ Please fill all details."
                                        showNotification = true
                                        delay(2500)
                                        showNotification = false
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEADDFF)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("auth_submit_btn")
                        ) {
                            Text(
                                text = if (isSignUp) "PROCEED TO TWO-FACTOR" else "PROCEED TO TWO-FACTOR",
                                color = Color(0xFF21005D),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                // Federated Single-Touch Options (Bento Side-By-Side Row)
                Text(
                    text = "OR DIRECT CONNECT IDENTITY",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF938F99),
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Google Sign-In Card
                    Card(
                        modifier = Modifier
                            .weight(1.0f)
                            .height(100.dp)
                            .clickable { showGoogleDialog = true }
                            .border(1.dp, BorderColor, RoundedCornerShape(20.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF211F26)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("G", fontWeight = FontWeight.Black, color = Color(0xFF4285F4), fontSize = 16.sp)
                            }
                            Column {
                                Text("Google", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                Text("jhaa46346@gmail.com", fontSize = 9.sp, color = Color(0xFF938F99), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }

                    // Apple ID Sign-In Card
                    Card(
                        modifier = Modifier
                            .weight(1.0f)
                            .height(100.dp)
                            .clickable { showAppleDialog = true }
                            .border(1.dp, BorderColor, RoundedCornerShape(20.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF211F26)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                            }
                            Column {
                                Text("Apple ID", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                Text("Enter secure keychain", fontSize = 9.sp, color = Color(0xFF938F99))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // --- SIMULATED INCOMING NOTIFICATION BANNER (Top-aligned absolute box) ---
        AnimatedVisibility(
            visible = showNotification,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 40.dp)
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1D192B)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFD0BCFF), RoundedCornerShape(16.dp))
                    .clickable {
                        // Automatically paste code if tapped
                        val match = "\\d{6}".toRegex().find(notificationMessage)
                        if (match != null) {
                            otpCode = match.value
                        }
                    }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4F378B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("💬", fontSize = 16.sp)
                    }
                    Column(modifier = Modifier.weight(1.0f)) {
                        Text(
                            "Secure Verification Protocol",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD0BCFF)
                        )
                        Text(
                            notificationMessage,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                    }
                    Text(
                        "TAP TO FILL",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFEFB8C8)
                    )
                }
            }
        }

        // --- GOOGLE SIGN-IN INTERACTIVE BOTTOM SHEET MOCKUP ---
        if (showGoogleDialog) {
            AlertDialog(
                onDismissRequest = { showGoogleDialog = false },
                containerColor = Color(0xFF1C1B1F),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("G", fontWeight = FontWeight.Black, color = Color(0xFF4285F4), fontSize = 12.sp)
                        }
                        Text("Sign in with Google", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Nexus Hub will receive your email address, profile photo, and security context.",
                            color = Color(0xFFCAC4D0),
                            fontSize = 13.sp
                        )

                        // Google Account Selectable Option
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF2B2930))
                                .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                                .clickable {
                                    showGoogleDialog = false
                                    name = "Alex"
                                    email = "jhaa46346@gmail.com"
                                    authProviderSelected = "Google"
                                    is2FAStage = true
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4F378B)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("A", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text("Alex", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("jhaa46346@gmail.com", color = Color(0xFF938F99), fontSize = 11.sp)
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showGoogleDialog = false }) {
                        Text("Cancel", color = Color(0xFFD0BCFF))
                    }
                }
            )
        }

        // --- APPLE ID SIGN-IN SYSTEM DIALOG MOCKUP ---
        if (showAppleDialog) {
            AlertDialog(
                onDismissRequest = { showAppleDialog = false },
                containerColor = Color(0xFF1C1B1F),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("", color = Color.White, fontSize = 24.sp)
                        Text("Apple ID Setup", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Do you want to sign up for Nexus Hub with your Apple ID?",
                            color = Color(0xFFCAC4D0),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF332D41)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Fingerprint, contentDescription = "Biometric Passcode", tint = Color(0xFFD0BCFF), modifier = Modifier.size(32.dp))
                        }

                        Text("Use Touch ID or Enter Secure Passcode", color = Color(0xFF938F99), fontSize = 11.sp)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showAppleDialog = false
                            name = "Alex J"
                            email = "alex.apple@icloud.com"
                            authProviderSelected = "Apple ID"
                            is2FAStage = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                    ) {
                        Text("Sign In with Passcode", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAppleDialog = false }) {
                        Text("Cancel", color = Color(0xFFD0BCFF))
                    }
                }
            )
        }
    }
}
