package com.manoffajr.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.manoffajr.app.ui.components.LuxuryIslamicCard
import com.manoffajr.app.ui.components.MosqueBackgroundCanvas
import com.manoffajr.app.ui.theme.EmeraldLight
import com.manoffajr.app.ui.theme.GoldAccent
import com.manoffajr.app.ui.theme.MutedSlate
import com.manoffajr.app.ui.theme.PureWhite
import com.manoffajr.app.ui.theme.SoftWhite
import com.manoffajr.app.ui.viewmodel.MainViewModel

@Composable
fun HomeScreen(viewModel: MainViewModel) {
    val home by viewModel.homeState.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val isBn = settings.language == AppLanguage.BENGALI

    Box(modifier = Modifier.fillMaxSize()) {
        MosqueBackgroundCanvas(modifier = Modifier.fillMaxSize())

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "MAN OF FAJR",
                        color = GoldAccent,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = if (isBn) "সময়মতো নামাজ পড়ুন • আল্লাহকে স্মরণ করুন" else "Pray on Time • Remember Allah",
                        color = SoftWhite.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Location",
                            tint = EmeraldLight,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = settings.locationName,
                            color = PureWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = home.bengaliDate,
                        color = GoldAccent,
                        fontSize = 13.sp
                    )
                    Text(
                        text = home.englishDate,
                        color = MutedSlate,
                        fontSize = 12.sp
                    )
                }
            }

            item {
                LuxuryIslamicCard(highlightGold = true) {
                    Text(
                        text = if (isBn) "পরবর্তী নামাজ" else "NEXT PRAYER",
                        color = GoldAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isBn) home.nextPrayer.bnName else home.nextPrayer.enName,
                            color = PureWhite,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = home.countdownText,
                            color = EmeraldLight,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isBn) "বাকি সময়" else "Time remaining",
                        color = MutedSlate,
                        fontSize = 12.sp
                    )
                }
            }

            item {
                LuxuryIslamicCard {
                    Text(
                        text = if (isBn) "আজকের ইসলামিক রিমাইন্ডার" else "DAILY ISLAMIC REMINDER",
                        color = EmeraldLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isBn) home.dailyReminderBn else home.dailyReminderEn,
                        color = PureWhite,
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "— ${home.dailyReminderSource}",
                        color = GoldAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            item {
                Text(
                    text = if (isBn) "আজকের নামাজের সময়সূচি" else "TODAY'S PRAYER SCHEDULE",
                    color = GoldAccent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(home.prayers) { item ->
                LuxuryIslamicCard(highlightGold = item.isNext) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isBn) item.prayer.bnName else item.prayer.enName,
                                color = if (item.isNext) GoldAccent else PureWhite,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (item.isNext) {
                                Text(
                                    text = if (isBn) "পরবর্তী ওয়াক্ত" else "Upcoming",
                                    color = EmeraldLight,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = item.formattedTime,
                                color = PureWhite,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = {
                                    viewModel.togglePrayerReminder(item.prayer, !item.reminderEnabled)
                                }
                            ) {
                                Icon(
                                    imageVector = if (item.reminderEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                    contentDescription = "Toggle Reminder",
                                    tint = if (item.reminderEnabled) GoldAccent else MutedSlate
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
