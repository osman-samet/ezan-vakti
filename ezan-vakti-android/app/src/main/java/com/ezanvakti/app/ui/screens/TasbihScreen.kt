package com.ezanvakti.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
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
fun TasbihScreen(
    count: Int,
    target: Int,
    zikirIndex: Int,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onSelectTarget: (Int) -> Unit,
    onSelectZikir: (Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val currentZikir = IslamicContent.zikirList.getOrElse(zikirIndex) { IslamicContent.zikirList.first() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EmeraldDeep)
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Dijital Tespih",
                style = MaterialTheme.typography.headlineLarge,
                color = GoldSoft
            )
            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                itemsIndexed(IslamicContent.zikirList) { idx, item ->
                    val selected = idx == zikirIndex
                    Surface(
                        onClick = { onSelectZikir(idx) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) GoldRich else EmeraldSurface,
                        border = BorderStroke(1.dp, if (selected) GoldRich else EmeraldBorder)
                    ) {
                        Text(
                            text = item.first,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) EmeraldDeep else IvoryWhite,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldSurface),
                border = BorderStroke(1.dp, EmeraldBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = currentZikir.first,
                        style = MaterialTheme.typography.headlineMedium,
                        color = GoldSoft,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = currentZikir.second,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSage,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Giant senior-friendly tactile tap button
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(230.dp)
                .clip(CircleShape)
                .background(EmeraldCard)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onIncrement()
                }
        ) {
            Surface(
                shape = CircleShape,
                color = EmeraldCard,
                border = BorderStroke(4.dp, GoldRich),
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = count.toString(),
                        style = TextStyle(
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Bold,
                            color = IvoryWhite,
                            fontFeatureSettings = "tnum"
                        )
                    )
                    if (target > 0) {
                        Text(
                            text = "/ $target",
                            style = MaterialTheme.typography.titleLarge,
                            color = GoldSoft
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "ÇEKMEK İÇİN DOKUN",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldRich
                    )
                }
            }
        }

        // Target selector & Reset
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(33 to "33'lü", 99 to "99'lu", 0 to "Sınırsız").forEach { (valTarget, label) ->
                    val active = target == valTarget
                    Button(
                        onClick = { onSelectTarget(valTarget) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (active) GoldRich else EmeraldSurface,
                            contentColor = if (active) EmeraldDeep else IvoryWhite
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text(label, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            OutlinedButton(
                onClick = onReset,
                border = BorderStroke(1.dp, EmeraldBorder),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = "Sayacı Sıfırla",
                    color = GoldSoft,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
