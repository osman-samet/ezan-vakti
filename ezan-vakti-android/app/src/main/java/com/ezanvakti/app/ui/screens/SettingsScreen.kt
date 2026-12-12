package com.ezanvakti.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ezanvakti.app.data.model.BUILTIN_ADHAN_SOUNDS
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
import com.ezanvakti.app.ui.theme.SuccessGreen
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: MainUiState,
    onSelectSound: (String, String?) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleTestPlay: () -> Unit,
    onTogglePrayerAlarm: (PrayerType, Boolean) -> Unit,
    onRefreshSystemStatus: () -> Unit
) {
    val context = LocalContext.current

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            onSelectSound("custom", uri.toString())
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(EmeraldDeep),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Ezan ve Alarm Ayarları",
                style = MaterialTheme.typography.headlineLarge,
                color = GoldSoft
            )
            Text(
                text = "Otomatik ezan sesini, ses düzeyini ve sistem izinlerini yönetin.",
                style = MaterialTheme.typography.bodyLarge,
                color = MutedSage
            )
        }

        // Adhan Sound Selection & Volume & Test
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldSurface),
                border = BorderStroke(1.dp, EmeraldBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Ezan Sesi Seçimi (İnternetsiz)",
                        style = MaterialTheme.typography.titleLarge,
                        color = GoldSoft,
                        fontWeight = FontWeight.Bold
                    )

                    BUILTIN_ADHAN_SOUNDS.forEach { option ->
                        val isSelected = state.preferences.selectedSoundId == option.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (option.id == "custom") {
                                        audioPicker.launch(arrayOf("audio/*"))
                                    } else {
                                        onSelectSound(option.id, null)
                                    }
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    if (option.id == "custom") {
                                        audioPicker.launch(arrayOf("audio/*"))
                                    } else {
                                        onSelectSound(option.id, null)
                                    }
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = GoldRich,
                                    unselectedColor = MutedSage
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IvoryWhite
                                )
                                Text(
                                    text = if (option.id == "custom" && state.preferences.customSoundUri.isNotBlank())
                                        "Özel ses dosyası seçildi"
                                    else option.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSage
                                )
                            }
                            if (option.id == "custom") {
                                Icon(
                                    imageVector = Icons.Default.UploadFile,
                                    contentDescription = "Ses seç",
                                    tint = GoldRich
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = null,
                            tint = GoldRich
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Ses Seviyesi: ${(state.preferences.volume * 100).roundToInt()}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryWhite
                        )
                    }

                    Slider(
                        value = state.preferences.volume,
                        onValueChange = onVolumeChange,
                        valueRange = 0.1f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = GoldRich,
                            activeTrackColor = GoldRich,
                            inactiveTrackColor = EmeraldBorder
                        )
                    )

                    Button(
                        onClick = onToggleTestPlay,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.isPreviewPlaying) AlertRed else GoldRich,
                            contentColor = if (state.isPreviewPlaying) IvoryWhite else EmeraldDeep
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Icon(
                            imageVector = if (state.isPreviewPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (state.isPreviewPlaying) "Test Sesini Durdur" else "Ezan Sesini Test Et",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Per-Prayer Alarm Toggles
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldSurface),
                border = BorderStroke(1.dp, EmeraldBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Hangi Vakitlerde Ezan Çalsın?",
                        style = MaterialTheme.typography.titleLarge,
                        color = GoldSoft,
                        fontWeight = FontWeight.Bold
                    )

                    PrayerType.alarmPrayers().forEach { prayer ->
                        val checked = state.preferences.isPrayerEnabled(prayer)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${prayer.titleTr} Ezanı",
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryWhite
                            )
                            Switch(
                                checked = checked,
                                onCheckedChange = { onTogglePrayerAlarm(prayer, it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = EmeraldDeep,
                                    checkedTrackColor = GoldRich,
                                    uncheckedThumbColor = MutedSage,
                                    uncheckedTrackColor = EmeraldCard
                                )
                            )
                        }
                    }
                }
            }
        }

        // Exact Alarm & Battery Optimization Guidance
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldCard),
                border = BorderStroke(1.dp, GoldRich.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Arka Plan ve Pil Güvenilirliği",
                        style = MaterialTheme.typography.titleLarge,
                        color = GoldSoft,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Uygulama tamamen kapalıyken ve telefon ekranı kilitliyken ezanın tam vaktinde çalması için aşağıdaki iki ayarın açık olması önerilir:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryWhite
                    )

                    // Exact Alarm status row
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (state.canScheduleExactAlarms) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (state.canScheduleExactAlarms) SuccessGreen else GoldRich
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (state.canScheduleExactAlarms)
                                "Kesin Alarm İzni: Açık"
                            else
                                "Kesin Alarm İzni: Kapalı (Aşağıdan açın)",
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryWhite
                        )
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !state.canScheduleExactAlarms) {
                        Button(
                            onClick = {
                                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                }
                                context.startActivity(intent)
                                onRefreshSystemStatus()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldRich,
                                contentColor = EmeraldDeep
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Alarm, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Kesin Alarm İznini Aç", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Battery Optimization status row
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (!state.isBatteryOptimized) Icons.Default.CheckCircle else Icons.Default.BatteryChargingFull,
                            contentDescription = null,
                            tint = if (!state.isBatteryOptimized) SuccessGreen else GoldRich
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (!state.isBatteryOptimized)
                                "Pil Optimizasyonu: Kısıtlama Yok"
                            else
                                "Pil Kısıtlaması Var (Kısıtlamasız yapın)",
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryWhite
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                }
                                try {
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                    context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                                }
                            }
                            onRefreshSystemStatus()
                        },
                        border = BorderStroke(1.dp, GoldRich),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Pil Ayarlarını Kısıtlamasız Yap",
                            color = GoldSoft,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
