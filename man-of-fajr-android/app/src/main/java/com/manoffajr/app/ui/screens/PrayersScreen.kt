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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manoffajr.app.data.model.AppLanguage
import com.manoffajr.app.data.model.CalculationMethodOption
import com.manoffajr.app.data.model.MadhabOption
import com.manoffajr.app.data.model.PrayerName
import com.manoffajr.app.data.model.SoundOption
import com.manoffajr.app.ui.components.LuxuryIslamicCard
import com.manoffajr.app.ui.theme.DarkNavy
import com.manoffajr.app.ui.theme.EmeraldGreen
import com.manoffajr.app.ui.theme.GoldAccent
import com.manoffajr.app.ui.theme.PureWhite
import com.manoffajr.app.ui.viewmodel.MainViewModel

@Composable
fun PrayersScreen(
    viewModel: MainViewModel,
    onRequestLocationPermission: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val isBn = settings.language == AppLanguage.BENGALI

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = if (isBn) "নামাজ ও রিমাইন্ডার সেটিংস" else "Prayer & Reminder Settings",
                color = GoldAccent,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            LuxuryIslamicCard {
                Text(
                    text = if (isBn) "বর্তমান লোকেশন: ${settings.locationName}" else "Location: ${settings.locationName}",
                    color = PureWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onRequestLocationPermission,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                ) {
                    Text(
                        text = if (isBn) "GPS থেকে লোকেশন আপডেট করুন" else "Update Location via GPS",
                        color = PureWhite
                    )
                }
            }
        }

        item {
            LuxuryIslamicCard {
                Text(
                    text = if (isBn) "পাঁচ ওয়াক্ত নোটিফিকেশন" else "Five Prayer Notifications",
                    color = GoldAccent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                PrayerName.entries.forEach { prayer ->
                    val enabled = settings.enabledPrayers[prayer] ?: true
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isBn) prayer.bnName else prayer.enName,
                            color = PureWhite,
                            fontSize = 15.sp
                        )
                        Switch(
                            checked = enabled,
                            onCheckedChange = { viewModel.togglePrayerReminder(prayer, it) }
                        )
                    }
                }
            }
        }

        item {
            LuxuryIslamicCard {
                Text(
                    text = if (isBn) "নোটিফিকেশন সাউন্ড" else "Notification Sound",
                    color = GoldAccent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                SoundOption.entries.forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = settings.soundOption == option,
                            onClick = { viewModel.setSoundOption(option) },
                            colors = RadioButtonDefaults.colors(selectedColor = GoldAccent)
                        )
                        Text(
                            text = if (isBn) option.bnName else option.enName,
                            color = PureWhite,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        item {
            LuxuryIslamicCard {
                Text(
                    text = if (isBn) "সময় গণনার পদ্ধতি" else "Calculation Method",
                    color = GoldAccent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                CalculationMethodOption.entries.forEach { method ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = settings.calculationMethod == method,
                            onClick = { viewModel.setCalculationMethod(method) },
                            colors = RadioButtonDefaults.colors(selectedColor = GoldAccent)
                        )
                        Text(
                            text = if (isBn) method.bnName else method.enName,
                            color = PureWhite,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        item {
            LuxuryIslamicCard {
                Text(
                    text = if (isBn) "আসর মাজহাব" else "Asr Juristic Method",
                    color = GoldAccent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                MadhabOption.entries.forEach { madhab ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = settings.madhab == madhab,
                            onClick = { viewModel.setMadhab(madhab) },
                            colors = RadioButtonDefaults.colors(selectedColor = GoldAccent)
                        )
                        Text(
                            text = if (isBn) madhab.bnName else madhab.enName,
                            color = PureWhite,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        item {
            Button(
                onClick = { viewModel.rescheduleAlarmsNow() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
            ) {
                Text(
                    text = if (isBn) "সব নামাজের অ্যালার্ম রিশিডিউল করুন" else "Reschedule All Prayer Alarms",
                    color = DarkNavy,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
