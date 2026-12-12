package com.ezanvakti.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ezanvakti.app.R
import com.ezanvakti.app.data.model.PrayerType
import com.ezanvakti.app.ui.MainUiState
import com.ezanvakti.app.ui.theme.AlertRed
import com.ezanvakti.app.ui.theme.EmeraldBorder
import com.ezanvakti.app.ui.theme.EmeraldCard
import com.ezanvakti.app.ui.theme.EmeraldDeep
import com.ezanvakti.app.ui.theme.EmeraldSurface
import com.ezanvakti.app.ui.theme.GoldRich
import com.ezanvakti.app.ui.theme.GoldSoft
import com.ezanvakti.app.ui.theme.IvoryWhite
import com.ezanvakti.app.ui.theme.MutedSage

@Composable
fun HomeScreen(
    state: MainUiState,
    isAdhanPlaying: Boolean,
    playingAdhanLabel: String,
    onStopAdhan: () -> Unit,
    onOpenCityPicker: () -> Unit,
    onRefresh: () -> Unit,
    onTogglePrayerAlarm: (PrayerType, Boolean) -> Unit,
    onOpenSettingsForPermissions: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(EmeraldDeep),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (isAdhanPlaying) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AlertRed),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ezan Okunuyor",
                                style = MaterialTheme.typography.titleLarge,
                                color = IvoryWhite
                            )
                            Text(
                                text = playingAdhanLabel.ifBlank { "Otomatik Ezan" },
                                style = MaterialTheme.typography.bodyLarge,
                                color = IvoryWhite.copy(alpha = 0.9f)
                            )
                        }
                        Button(
                            onClick = onStopAdhan,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = IvoryWhite,
                                contentColor = AlertRed
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Durdur",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Mosque Header Card with Digital Clock & Dates
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, EmeraldBorder),
                colors = CardDefaults.cardColors(containerColor = EmeraldSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.mosque_hero),
                        contentDescription = "Cami görseli",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        EmeraldDeep.copy(alpha = 0.55f),
                                        EmeraldDeep.copy(alpha = 0.72f),
                                        EmeraldDeep.copy(alpha = 0.94f)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "EZAN VAKTİ",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldSoft,
                                letterSpacing = 1.5.sp
                            )
                            IconButton(
                                onClick = onRefresh,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(EmeraldCard.copy(alpha = 0.8f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Vakitleri yenile",
                                    tint = GoldRich
                                )
                            }
                        }

                        // Large Digital Clock
                        Text(
                            text = state.clockText,
                            style = TextStyle(
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold,
                                color = IvoryWhite,
                                fontFeatureSettings = "tnum"
                            )
                        )

                        // Dates
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = state.gregorianDateText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = IvoryWhite,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (state.hijriDateText.isNotBlank()) {
                                Text(
                                    text = "Hicri: ${state.hijriDateText}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = GoldSoft
                                )
                            }
                        }

                        // Location Picker Bar
                        Surface(
                            onClick = onOpenCityPicker,
                            color = EmeraldCard.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, GoldRich.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = GoldRich,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${state.preferences.province} · ${state.preferences.district}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = IvoryWhite
                                    )
                                }
                                Text(
                                    text = "Değiştir",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GoldRich
                                )
                            }
                        }
                    }
                }
            }
        }

        // Exact Alarm / Battery warning for grandma's phone reliability
        if (!state.canScheduleExactAlarms || state.isBatteryOptimized) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF3E2B07)),
                    border = BorderStroke(1.dp, GoldRich),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenSettingsForPermissions() }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = GoldRich,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Otomatik Ezan İçin İzin Gerekli",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldSoft
                            )
                            Text(
                                text = "Ekran kapalıyken ezanın çalması için ayarlara dokunun.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryWhite
                            )
                        }
                    }
                }
            }
        }

        // Next Prayer Countdown Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldCard),
                border = BorderStroke(1.5.dp, GoldRich),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Sonraki Vakit",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSage
                        )
                        Text(
                            text = "${state.nextPrayer.titleTr} · ${state.nextPrayerTimeText}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = GoldSoft,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Kalan Süre",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSage
                        )
                        Text(
                            text = state.countdownText,
                            style = TextStyle(
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = IvoryWhite,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                }
            }
        }

        if (state.statusNotice != null) {
            item {
                Text(
                    text = state.statusNotice,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GoldSoft,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        if (state.isLoading && state.prayerTimes == null) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = GoldRich)
                }
            }
        } else {
            val times = state.prayerTimes
            items(PrayerType.entries) { prayer ->
                val isActive = state.activePrayer == prayer
                val isAlarmEnabled = state.preferences.isPrayerEnabled(prayer)
                val timeValue = times?.timeFor(prayer) ?: "--:--"

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isActive) Color(0xFF1A5D49) else EmeraldSurface
                    ),
                    border = BorderStroke(
                        width = if (isActive) 2.dp else 1.dp,
                        color = if (isActive) GoldRich else EmeraldBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = prayer.titleTr,
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (isActive) GoldSoft else IvoryWhite,
                                fontWeight = FontWeight.Bold
                            )
                            if (isActive) {
                                Text(
                                    text = "Şu anki vakit",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = GoldRich
                                )
                            } else if (!prayer.hasAdhanAlarm) {
                                Text(
                                    text = "Güneş doğuş vakti",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSage
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = timeValue,
                                style = TextStyle(
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) GoldSoft else IvoryWhite,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                            if (prayer.hasAdhanAlarm) {
                                Spacer(modifier = Modifier.width(12.dp))
                                IconButton(
                                    onClick = { onTogglePrayerAlarm(prayer, !isAlarmEnabled) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isAlarmEnabled) GoldRich.copy(alpha = 0.2f)
                                            else EmeraldDeep.copy(alpha = 0.6f)
                                        )
                                ) {
                                    Icon(
                                        imageVector = if (isAlarmEnabled)
                                            Icons.Default.NotificationsActive
                                        else
                                            Icons.Default.NotificationsOff,
                                        contentDescription = "${prayer.titleTr} ezan alarmı",
                                        tint = if (isAlarmEnabled) GoldRich else MutedSage
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.width(60.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
