package com.manoffajr.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.manoffajr.app.data.model.PrayerMessages
import com.manoffajr.app.ui.components.LuxuryIslamicCard
import com.manoffajr.app.ui.theme.DarkNavy
import com.manoffajr.app.ui.theme.EmeraldGreen
import com.manoffajr.app.ui.theme.EmeraldLight
import com.manoffajr.app.ui.theme.GoldAccent
import com.manoffajr.app.ui.theme.MutedSlate
import com.manoffajr.app.ui.theme.PureWhite
import com.manoffajr.app.ui.viewmodel.AdminViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminScreen(
    onBack: () -> Unit,
    adminViewModel: AdminViewModel = viewModel()
) {
    val state by adminViewModel.uiState.collectAsState()
    var adminPassInput by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ADMIN PANEL",
                color = GoldAccent,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(onClick = {
                if (state.isAuthenticated) adminViewModel.logoutAdmin()
                onBack()
            }) {
                Text("Back", color = GoldAccent)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!state.isAuthenticated) {
            LuxuryIslamicCard(highlightGold = true) {
                Text(
                    text = "Secure Admin Login",
                    color = PureWhite,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Password is verified securely on Firebase Cloud Functions.",
                    color = MutedSlate,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = adminPassInput,
                    onValueChange = { adminPassInput = it },
                    label = { Text("Admin Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { adminViewModel.loginWithPassword(adminPassInput) },
                    enabled = !state.isLoading && adminPassInput.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                ) {
                    Text("Verify & Enter", color = DarkNavy, fontWeight = FontWeight.Bold)
                }
                if (state.isLoading) {
                    Spacer(modifier = Modifier.height(8.dp))
                    CircularProgressIndicator(color = GoldAccent)
                }
                state.statusMessage?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = GoldAccent, fontSize = 13.sp)
                }
            }
            return
        }

        val tabs = listOf("Broadcast", "Prayer Msgs", "Members", "Settings", "Logs", "Password")
        ScrollableTabRow(selectedTabIndex = selectedTab, containerColor = DarkNavy) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            title,
                            color = if (selectedTab == index) GoldAccent else MutedSlate
                        )
                    }
                )
            }
        }

        state.statusMessage?.let {
            Text(it, color = EmeraldLight, fontSize = 13.sp, modifier = Modifier.padding(vertical = 8.dp))
        }

        when (selectedTab) {
            0 -> BroadcastTab(state.isLoading) { title, body, category ->
                adminViewModel.sendAnnouncement(title, body, category)
            }
            1 -> PrayerMessagesTab(state.prayerMessages) { updated ->
                adminViewModel.savePrayerMessages(updated)
            }
            2 -> MembersTab(state.members)
            3 -> GlobalSettingsTab { enabled, prefix ->
                adminViewModel.saveGlobalSettings(enabled, prefix)
            }
            4 -> LogsTab(state.logs)
            5 -> ChangePasswordTab { currentP, newP ->
                adminViewModel.changePassword(currentP, newP)
            }
        }
    }
}

@Composable
private fun BroadcastTab(
    isLoading: Boolean,
    onSend: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Islamic Announcement") }

    LazyColumn(contentPadding = PaddingValues(vertical = 12.dp)) {
        item {
            LuxuryIslamicCard {
                Text("Send Push Notification to All Members", color = GoldAccent, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Notification Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Message / Islamic Reminder") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onSend(title, body, category) },
                    enabled = !isLoading && title.isNotBlank() && body.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                ) {
                    Text("Send Push Notification Now", color = PureWhite)
                }
            }
        }
    }
}

@Composable
private fun PrayerMessagesTab(
    current: PrayerMessages,
    onSave: (PrayerMessages) -> Unit
) {
    var fajr by remember(current) { mutableStateOf(current.fajr) }
    var dhuhr by remember(current) { mutableStateOf(current.dhuhr) }
    var asr by remember(current) { mutableStateOf(current.asr) }
    var maghrib by remember(current) { mutableStateOf(current.maghrib) }
    var isha by remember(current) { mutableStateOf(current.isha) }

    LazyColumn(contentPadding = PaddingValues(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            LuxuryIslamicCard {
                OutlinedTextField(value = fajr, onValueChange = { fajr = it }, label = { Text("Fajr Message") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = dhuhr, onValueChange = { dhuhr = it }, label = { Text("Dhuhr Message") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = asr, onValueChange = { asr = it }, label = { Text("Asr Message") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = maghrib, onValueChange = { maghrib = it }, label = { Text("Maghrib Message") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = isha, onValueChange = { isha = it }, label = { Text("Isha Message") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onSave(PrayerMessages(fajr, dhuhr, asr, maghrib, isha)) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                ) {
                    Text("Save Prayer Messages", color = DarkNavy, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MembersTab(members: List<com.manoffajr.app.data.model.UserProfile>) {
    LazyColumn(contentPadding = PaddingValues(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Text("Total Registered Members: ${members.size}", color = GoldAccent, fontWeight = FontWeight.Bold)
        }
        items(members) { m ->
            LuxuryIslamicCard {
                Text(m.name.ifBlank { "Member" }, color = PureWhite, fontWeight = FontWeight.Bold)
                Text(m.email, color = MutedSlate, fontSize = 12.sp)
                Text(
                    text = "City: ${m.city} • Subscribed: ${if (m.notificationsSubscribed) "Yes" else "No"}",
                    color = EmeraldLight,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun GlobalSettingsTab(onSave: (Boolean, String) -> Unit) {
    var announcementsEnabled by remember { mutableStateOf(true) }
    var prefix by remember { mutableStateOf("MAN OF FAJR") }

    LazyColumn(contentPadding = PaddingValues(vertical = 12.dp)) {
        item {
            LuxuryIslamicCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable Global Announcements", color = PureWhite)
                    Switch(checked = announcementsEnabled, onCheckedChange = { announcementsEnabled = it })
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = prefix,
                    onValueChange = { prefix = it },
                    label = { Text("Notification Title Prefix") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onSave(announcementsEnabled, prefix) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                ) {
                    Text("Save Settings", color = PureWhite)
                }
            }
        }
    }
}

@Composable
private fun LogsTab(logs: List<com.manoffajr.app.data.model.NotificationLog>) {
    val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH)
    LazyColumn(contentPadding = PaddingValues(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(logs) { log ->
            LuxuryIslamicCard {
                Text(log.title, color = PureWhite, fontWeight = FontWeight.Bold)
                Text(log.body, color = PureWhite.copy(alpha = 0.85f), fontSize = 13.sp)
                Text(
                    text = "${log.type} • ${log.status} • ${fmt.format(Date(log.sentAt))}",
                    color = MutedSlate,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun ChangePasswordTab(onChange: (String, String) -> Unit) {
    var currentP by remember { mutableStateOf("") }
    var newP by remember { mutableStateOf("") }

    LazyColumn(contentPadding = PaddingValues(vertical = 12.dp)) {
        item {
            LuxuryIslamicCard {
                OutlinedTextField(
                    value = currentP,
                    onValueChange = { currentP = it },
                    label = { Text("Current Admin Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = newP,
                    onValueChange = { newP = it },
                    label = { Text("New Admin Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onChange(currentP, newP) },
                    enabled = currentP.isNotBlank() && newP.length >= 4,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                ) {
                    Text("Update Admin Password", color = DarkNavy, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
