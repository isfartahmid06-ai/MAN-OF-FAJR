package com.manoffajr.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manoffajr.app.data.model.AppLanguage
import com.manoffajr.app.notifications.NotificationHelper
import com.manoffajr.app.ui.components.LuxuryIslamicCard
import com.manoffajr.app.ui.theme.DarkNavy
import com.manoffajr.app.ui.theme.EmeraldGreen
import com.manoffajr.app.ui.theme.EmeraldLight
import com.manoffajr.app.ui.theme.GoldAccent
import com.manoffajr.app.ui.theme.MutedSlate
import com.manoffajr.app.ui.theme.PureWhite
import com.manoffajr.app.ui.viewmodel.MainViewModel

@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    onRequestNotificationPermission: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onOpenAdminPanel: () -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val profile by viewModel.userProfile.collectAsState()
    val authMessage by viewModel.authMessage.collectAsState()
    val isBn = settings.language == AppLanguage.BENGALI

    var isRegisterMode by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("Chapai Nawabganj") }

    val hasNotifPerm = NotificationHelper.hasNotificationPermission(context)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = if (isBn) "মেম্বার প্রোফাইল ও সেটিংস" else "Member Profile & Settings",
                color = GoldAccent,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            LuxuryIslamicCard {
                Text(
                    text = if (isBn) "ভাষা (Language)" else "Language",
                    color = GoldAccent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { viewModel.setLanguage(AppLanguage.BENGALI) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isBn) GoldAccent else EmeraldGreen
                        )
                    ) {
                        Text("বাংলা", color = if (isBn) DarkNavy else PureWhite)
                    }
                    Button(
                        onClick = { viewModel.setLanguage(AppLanguage.ENGLISH) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isBn) GoldAccent else EmeraldGreen
                        )
                    ) {
                        Text("English", color = if (!isBn) DarkNavy else PureWhite)
                    }
                }
            }
        }

        item {
            LuxuryIslamicCard {
                Text(
                    text = if (isBn) "নোটিফিকেশন পারমিশন ও সাবস্ক্রিপশন" else "Notification Permission & Subscription",
                    color = GoldAccent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (hasNotifPerm) {
                        if (isBn) "নোটিফিকেশন পারমিশন চালু আছে ✓" else "Notification permission granted ✓"
                    } else {
                        if (isBn) "নোটিফিকেশন পারমিশন বন্ধ আছে ✕" else "Notification permission missing ✕"
                    },
                    color = if (hasNotifPerm) EmeraldLight else GoldAccent,
                    fontSize = 13.sp
                )
                if (!hasNotifPerm) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onRequestNotificationPermission,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                    ) {
                        Text(if (isBn) "পারমিশন দিন" else "Grant Notification Permission")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = onOpenExactAlarmSettings) {
                    Text(
                        text = if (isBn) "Exact Alarm সেটিংস খুলুন" else "Manage Exact Alarm Permission",
                        color = GoldAccent
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isBn) "অ্যাডমিন ঘোষণা নোটিফিকেশন" else "Subscribe to Admin Announcements",
                        color = PureWhite,
                        fontSize = 14.sp
                    )
                    Switch(
                        checked = settings.subscribedToAnnouncements,
                        onCheckedChange = { viewModel.toggleAnnouncementSubscription(it) }
                    )
                }
            }
        }

        item {
            LuxuryIslamicCard {
                if (profile != null) {
                    Text(
                        text = if (isBn) "স্বাগতম, ${profile?.name}" else "Welcome, ${profile?.name}",
                        color = PureWhite,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = profile?.email ?: "", color = MutedSlate, fontSize = 13.sp)
                    Text(text = profile?.city ?: "", color = EmeraldLight, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(onClick = { viewModel.logout() }) {
                        Text(if (isBn) "লগআউট করুন" else "Logout", color = GoldAccent)
                    }
                } else {
                    Text(
                        text = if (isRegisterMode) {
                            if (isBn) "নতুন মেম্বার রেজিস্ট্রেশন" else "Member Registration"
                        } else {
                            if (isBn) "মেম্বার লগইন" else "Member Login"
                        },
                        color = GoldAccent,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (isRegisterMode) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(if (isBn) "নাম" else "Full Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text(if (isBn) "শহর" else "City") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(if (isBn) "ইমেইল" else "Email") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(if (isBn) "পাসওয়ার্ড" else "Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (isRegisterMode) {
                                viewModel.register(name, email, password, city)
                            } else {
                                viewModel.login(email, password)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                    ) {
                        Text(
                            text = if (isRegisterMode) {
                                if (isBn) "রেজিস্টার করুন" else "Register"
                            } else {
                                if (isBn) "লগইন করুন" else "Login"
                            },
                            color = PureWhite
                        )
                    }
                    OutlinedButton(
                        onClick = { isRegisterMode = !isRegisterMode },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isRegisterMode) {
                                if (isBn) "আগে থেকেই অ্যাকাউন্ট আছে? লগইন" else "Already have an account? Login"
                            } else {
                                if (isBn) "নতুন মেম্বার? রেজিস্ট্রেশন করুন" else "New member? Create Account"
                            },
                            color = GoldAccent
                        )
                    }
                    authMessage?.let { msg ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = msg, color = GoldAccent, fontSize = 12.sp)
                    }
                }
            }
        }

        item {
            Button(
                onClick = onOpenAdminPanel,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
            ) {
                Text(
                    text = if (isBn) "অ্যাডমিন প্যানেল খুলুন" else "Open Admin Panel",
                    color = DarkNavy,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
