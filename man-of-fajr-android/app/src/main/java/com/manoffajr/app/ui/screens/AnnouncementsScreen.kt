package com.manoffajr.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manoffajr.app.data.model.AppLanguage
import com.manoffajr.app.ui.components.LuxuryIslamicCard
import com.manoffajr.app.ui.theme.EmeraldLight
import com.manoffajr.app.ui.theme.GoldAccent
import com.manoffajr.app.ui.theme.MutedSlate
import com.manoffajr.app.ui.theme.PureWhite
import com.manoffajr.app.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AnnouncementsScreen(viewModel: MainViewModel) {
    val announcements by viewModel.announcements.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val isBn = settings.language == AppLanguage.BENGALI
    val dateFmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (isBn) "ইসলামিক ঘোষণা ও রিমাইন্ডার" else "Islamic Announcements",
                color = GoldAccent,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (announcements.isEmpty()) {
            item {
                LuxuryIslamicCard {
                    Text(
                        text = if (isBn) "এখনো কোনো ঘোষণা নেই। অ্যাডমিন ঘোষণা পাঠালে এখানে দেখা যাবে।" else "No announcements yet. Admin broadcasts will appear here.",
                        color = MutedSlate,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            items(announcements) { item ->
                LuxuryIslamicCard {
                    Text(
                        text = item.category.uppercase(),
                        color = EmeraldLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.title,
                        color = PureWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.body,
                        color = PureWhite.copy(alpha = 0.9f),
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = dateFmt.format(Date(item.createdAt)),
                        color = MutedSlate,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
