package com.ezanvakti.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ezanvakti.app.data.local.IslamicContent
import com.ezanvakti.app.ui.theme.EmeraldBorder
import com.ezanvakti.app.ui.theme.EmeraldCard
import com.ezanvakti.app.ui.theme.EmeraldDeep
import com.ezanvakti.app.ui.theme.EmeraldSurface
import com.ezanvakti.app.ui.theme.GoldRich
import com.ezanvakti.app.ui.theme.GoldSoft
import com.ezanvakti.app.ui.theme.IvoryWhite
import com.ezanvakti.app.ui.theme.MutedSage

@Composable
fun DuasScreen(hijriDateText: String) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EmeraldDeep)
            .padding(16.dp)
    ) {
        Text(
            text = if (selectedTab == 0) "Günlük Dualar" else "Hicri Takvim ve Dini Günler",
            style = MaterialTheme.typography.headlineLarge,
            color = GoldSoft
        )
        if (hijriDateText.isNotBlank()) {
            Text(
                text = "Bugün Hicri: $hijriDateText",
                style = MaterialTheme.typography.bodyLarge,
                color = MutedSage
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("Günlük Dualar", "Hicri Takvim").forEachIndexed { idx, title ->
                val active = selectedTab == idx
                Button(
                    onClick = { selectedTab = idx },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (active) GoldRich else EmeraldSurface,
                        contentColor = if (active) EmeraldDeep else IvoryWhite
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (selectedTab == 0) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(IslamicContent.dailyDuas) { dua ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = EmeraldSurface),
                        border = BorderStroke(1.dp, EmeraldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = dua.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = GoldSoft,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = dua.occasion,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSage
                            )
                            Text(
                                text = dua.arabic,
                                fontSize = 23.sp,
                                lineHeight = 36.sp,
                                color = IvoryWhite,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "Okunuşu: ${dua.pronunciation}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = GoldSoft.copy(alpha = 0.92f)
                            )
                            Text(
                                text = "Anlamı: ${dua.meaning}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = IvoryWhite
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(IslamicContent.hijriHolidays) { item ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = EmeraldCard),
                        border = BorderStroke(1.dp, EmeraldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = GoldSoft,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${item.gregorianDate} · ${item.hijriDate}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = IvoryWhite,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSage
                            )
                        }
                    }
                }
            }
        }
    }
}
