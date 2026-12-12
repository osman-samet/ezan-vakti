package com.ezanvakti.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.ezanvakti.app.ui.MainViewModel
import com.ezanvakti.app.ui.screens.CitySelectorDialog
import com.ezanvakti.app.ui.screens.DuasScreen
import com.ezanvakti.app.ui.screens.HomeScreen
import com.ezanvakti.app.ui.screens.QiblaScreen
import com.ezanvakti.app.ui.screens.SettingsScreen
import com.ezanvakti.app.ui.screens.TasbihScreen
import com.ezanvakti.app.ui.theme.EmeraldDeep
import com.ezanvakti.app.ui.theme.EmeraldSurface
import com.ezanvakti.app.ui.theme.EzanVaktiTheme
import com.ezanvakti.app.ui.theme.GoldRich
import com.ezanvakti.app.ui.theme.GoldSoft
import com.ezanvakti.app.ui.theme.MutedSage

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshSystemStatus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermissionIfNeeded()

        setContent {
            EzanVaktiTheme {
                EzanVaktiAppShell(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshSystemStatus()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

private data class NavTab(val label: String, val icon: ImageVector)

@Composable
private fun EzanVaktiAppShell(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsState()
    val isAdhanPlaying by viewModel.isServiceAdhanPlaying.collectAsState()
    val playingAdhanLabel by viewModel.playingAdhanLabel.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showCityPicker by remember { mutableStateOf(false) }

    val tabs = listOf(
        NavTab("Vakitler", Icons.Default.Home),
        NavTab("Kıble", Icons.Default.Explore),
        NavTab("Tespih", Icons.Default.TouchApp),
        NavTab("Dualar", Icons.Default.MenuBook),
        NavTab("Ayarlar", Icons.Default.Settings)
    )

    Scaffold(
        containerColor = EmeraldDeep,
        bottomBar = {
            NavigationBar(containerColor = EmeraldSurface) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(imageVector = tab.icon, contentDescription = tab.label)
                        },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EmeraldDeep,
                            selectedTextColor = GoldSoft,
                            indicatorColor = GoldRich,
                            unselectedIconColor = MutedSage,
                            unselectedTextColor = MutedSage
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> HomeScreen(
                    state = state,
                    isAdhanPlaying = isAdhanPlaying,
                    playingAdhanLabel = playingAdhanLabel,
                    onStopAdhan = { viewModel.stopActiveServiceAdhan() },
                    onOpenCityPicker = { showCityPicker = true },
                    onRefresh = {
                        viewModel.fetchTimesIfNeeded(
                            state.preferences.province,
                            state.preferences.district,
                            force = true
                        )
                    },
                    onTogglePrayerAlarm = { prayer, enabled ->
                        viewModel.togglePrayerAlarm(prayer, enabled)
                    },
                    onOpenSettingsForPermissions = { selectedTab = 4 }
                )

                1 -> QiblaScreen(
                    province = state.preferences.province,
                    district = state.preferences.district,
                    qiblaBearing = state.qiblaBearing
                )

                2 -> TasbihScreen(
                    count = state.preferences.tasbihCount,
                    target = state.preferences.tasbihTarget,
                    zikirIndex = state.preferences.tasbihZikirIndex,
                    onIncrement = { viewModel.incrementTasbih() },
                    onReset = { viewModel.resetTasbih() },
                    onSelectTarget = { viewModel.setTasbihTarget(it) },
                    onSelectZikir = { viewModel.setTasbihZikir(it) }
                )

                3 -> DuasScreen(hijriDateText = state.hijriDateText)

                4 -> SettingsScreen(
                    state = state,
                    onSelectSound = { id, uri -> viewModel.selectSound(id, uri) },
                    onVolumeChange = { viewModel.updateVolume(it) },
                    onToggleTestPlay = { viewModel.togglePreviewSound() },
                    onTogglePrayerAlarm = { prayer, enabled ->
                        viewModel.togglePrayerAlarm(prayer, enabled)
                    },
                    onRefreshSystemStatus = { viewModel.refreshSystemStatus() }
                )
            }
        }
    }

    if (showCityPicker) {
        CitySelectorDialog(
            provinces = state.provinces,
            currentProvince = state.preferences.province,
            currentDistrict = state.preferences.district,
            onDismiss = { showCityPicker = false },
            onSelect = { province, district ->
                viewModel.selectLocation(province, district)
            }
        )
    }
}
