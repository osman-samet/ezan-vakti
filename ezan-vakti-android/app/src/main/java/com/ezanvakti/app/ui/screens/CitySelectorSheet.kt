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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ezanvakti.app.data.model.Province
import com.ezanvakti.app.ui.theme.EmeraldBorder
import com.ezanvakti.app.ui.theme.EmeraldCard
import com.ezanvakti.app.ui.theme.EmeraldDeep
import com.ezanvakti.app.ui.theme.EmeraldSurface
import com.ezanvakti.app.ui.theme.GoldRich
import com.ezanvakti.app.ui.theme.GoldSoft
import com.ezanvakti.app.ui.theme.IvoryWhite
import com.ezanvakti.app.ui.theme.MutedSage
import java.util.Locale

@Composable
fun CitySelectorDialog(
    provinces: List<Province>,
    currentProvince: String,
    currentDistrict: String,
    onDismiss: () -> Unit,
    onSelect: (Province, String) -> Unit
) {
    var selectedProvince by remember {
        mutableStateOf<Province?>(null)
    }
    var searchQuery by remember { mutableStateOf("") }
    val trLocale = remember { Locale("tr", "TR") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(EmeraldDeep),
            color = EmeraldDeep
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (selectedProvince == null) "İl Seçiniz (81 İl)" else "${selectedProvince?.name} İlçeleri",
                            style = MaterialTheme.typography.headlineMedium,
                            color = GoldSoft
                        )
                        Text(
                            text = "Mevcut: $currentProvince · $currentDistrict",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSage
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Kapat",
                            tint = IvoryWhite
                        )
                    }
                }

                if (selectedProvince != null) {
                    TextButton(
                        onClick = {
                            selectedProvince = null
                            searchQuery = ""
                        }
                    ) {
                        Text(
                            text = "← Tüm İllere Geri Dön",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldRich
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (selectedProvince == null) "İl ara (ör: Ankara, İzmir)..." else "İlçe ara...",
                            color = MutedSage
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = GoldRich)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldRich,
                        unfocusedBorderColor = EmeraldBorder,
                        focusedTextColor = IvoryWhite,
                        unfocusedTextColor = IvoryWhite,
                        focusedContainerColor = EmeraldSurface,
                        unfocusedContainerColor = EmeraldSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                val query = searchQuery.trim().lowercase(trLocale)

                if (selectedProvince == null) {
                    val filtered = remember(provinces, query) {
                        if (query.isEmpty()) provinces
                        else provinces.filter { it.name.lowercase(trLocale).contains(query) }
                    }
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(filtered, key = { it.plate }) { province ->
                            val isCurrent = province.name == currentProvince
                            Surface(
                                onClick = {
                                    selectedProvince = province
                                    searchQuery = ""
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isCurrent) EmeraldCard else EmeraldSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isCurrent) GoldRich else EmeraldBorder
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${province.plate.toString().padStart(2, '0')} · ${province.name}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isCurrent) GoldSoft else IvoryWhite,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${province.districts.size} ilçe",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MutedSage
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = null,
                                            tint = GoldRich
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val prov = selectedProvince!!
                    val filteredDistricts = remember(prov, query) {
                        if (query.isEmpty()) prov.districts
                        else prov.districts.filter { it.lowercase(trLocale).contains(query) }
                    }
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(filteredDistricts) { district ->
                            val isCurrent = prov.name == currentProvince && district == currentDistrict
                            Surface(
                                onClick = {
                                    onSelect(prov, district)
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isCurrent) EmeraldCard else EmeraldSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isCurrent) GoldRich else EmeraldBorder
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = district,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isCurrent) GoldSoft else IvoryWhite
                                    )
                                    Text(
                                        text = if (isCurrent) "Seçili" else "Seç",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoldRich
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
