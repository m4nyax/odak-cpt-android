package com.salyasumukogullari.odakcpt.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salyasumukogullari.odakcpt.ui.theme.*

// ==============================================================================
// NASIL OYNANIR? REHBER SAYFASI (Tüm oyunlar + görsel örnekler)
// ==============================================================================
@Composable
fun GameGuideScreen(
    initialGame: FocusGameType?,
    onPlayGame: (FocusGameType) -> Unit,
    onClose: () -> Unit,
    insideActiveGame: Boolean
) {
    var selectedFilter by remember(initialGame) { mutableStateOf(initialGame) }
    val shownGames = if (selectedFilter == null) FocusGameType.entries else listOf(selectedFilter!!)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "OYUN REHBERİ",
                    color = VoltLemon,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.6.sp
                )
                Text(
                    "NASIL OYNANIR?",
                    color = StudioWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
            }
            OutlinedButton(
                onClick = onClose,
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorderStrong),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    if (insideActiveGame) "Oyuna Dön" else "Geri",
                    color = StudioWhite,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Genel Bilgilendirme Kartı
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioObsidian, RoundedCornerShape(12.dp))
                .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("KISA ÖNERİ", color = StudioWhite, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            Text(
                "Bu oyunlar dikkat, dürtü kontrolü ve tepki hızını düzenli pratikle geliştirmek için tasarlanmıştır. Günde 1–2 kısa tur oynamak uzun süre oynamaktan daha etkilidir.",
                color = StudioSilver,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }

        // Yatay oyun filtre çipleri
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GuideChip("Tümü", selectedFilter == null) { selectedFilter = null }
            FocusGameType.entries.forEach { game ->
                GuideChip(game.shortTitle, selectedFilter == game) { selectedFilter = game }
            }
        }

        shownGames.forEach { game ->
            GuideGameCard(
                game = game,
                buttonLabel = if (insideActiveGame && selectedFilter == game) "Oyuna Dön" else "Bu Oyunu Oyna",
                onAction = {
                    if (insideActiveGame && selectedFilter == game) onClose() else onPlayGame(game)
                }
            )
        }

        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun GuideChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) VoltLemon else StudioSurface)
            .border(1.dp, if (selected) VoltLemon else StudioBorderStrong, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            label,
            color = if (selected) StudioBlack else StudioSilver,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold
        )
    }
}

@Composable
private fun GuideGameCard(
    game: FocusGameType,
    buttonLabel: String,
    onAction: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioSurface, RoundedCornerShape(16.dp))
            .border(1.dp, StudioBorderStrong, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(VoltLemonSurface, RoundedCornerShape(10.dp))
                    .border(1.dp, VoltLemonBorder, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(game.badge, color = VoltLemon, fontSize = 12.sp, fontWeight = FontWeight.Black)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(game.title, color = StudioWhite, fontSize = 16.sp, fontWeight = FontWeight.Black)
                Text("${game.skill} • ${game.durationLabel}", color = StudioMuted, fontSize = 11.sp)
            }
        }

        // Amaç
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("AMAÇ", color = StudioMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(game.goal, color = StudioWhite, fontSize = 13.sp, lineHeight = 18.sp)
        }

        // Mini görsel örnek
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioObsidian, RoundedCornerShape(12.dp))
                .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("ÖRNEK GÖRÜNÜM", color = StudioMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            GameMiniExample(game)
        }

        // Adım adım
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("ADIM ADIM", color = StudioMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            game.steps.forEachIndexed { idx, stepText ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .background(StudioSurfaceAlt, CircleShape)
                            .border(1.dp, StudioBorderStrong, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${idx + 1}", color = StudioWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        stepText,
                        color = StudioSilver,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Puanlama & İpucu
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSurfaceAlt, RoundedCornerShape(10.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("Puanlama: ${game.scoring}", color = StudioWhite, fontSize = 11.5.sp, lineHeight = 16.sp)
            Text("İpucu: ${game.tip}", color = StudioSilver, fontSize = 11.sp, lineHeight = 16.sp)
        }

        Button(
            onClick = onAction,
            modifier = Modifier.fillMaxWidth().height(44.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VoltLemon, contentColor = StudioBlack)
        ) {
            Text(buttonLabel, fontWeight = FontWeight.Black, fontSize = 13.sp)
        }
    }
}

@Composable
private fun GameMiniExample(game: FocusGameType) {
    when (game) {
        FocusGameType.SCHULTE -> {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("6 ✓", color = StudioMuted, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("→", color = StudioBorderStrong, fontSize = 14.sp)
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(StudioWhite, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("7", color = StudioBlack, fontSize = 22.sp, fontWeight = FontWeight.Black)
                }
                Text("→", color = StudioBorderStrong, fontSize = 14.sp)
                Text("8", color = StudioSilver, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Text("Büyük beyaz kutu sıradaki sayıyı gösterir.", color = StudioMuted, fontSize = 10.5.sp)
        }
        FocusGameType.FLANKER -> {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("←", color = StudioMuted, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("←", color = StudioMuted, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier
                        .background(StudioWhite, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("→", color = StudioBlack, fontSize = 22.sp, fontWeight = FontWeight.Black)
                }
                Text("←", color = StudioMuted, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("←", color = StudioMuted, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Text("Doğru cevap: SAĞ (yalnızca ortadaki ok)", color = StudioMuted, fontSize = 10.5.sp)
        }
        FocusGameType.STROOP -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioSurface, RoundedCornerShape(10.dp))
                    .border(1.dp, StudioBorderStrong, RoundedCornerShape(10.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text("SAĞ", color = StudioWhite, fontSize = 20.sp, fontWeight = FontWeight.Black)
            }
            Text("Sol tarafta dursa bile doğru cevap: SAĞ", color = StudioMuted, fontSize = 10.5.sp)
        }
        FocusGameType.TRAIL_MAKING -> {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniTokenBox("1", muted = true)
                Text("→", color = StudioBorderStrong, fontSize = 14.sp)
                MiniTokenBox("A", active = true)
                Text("→", color = StudioBorderStrong, fontSize = 14.sp)
                MiniTokenBox("2")
                Text("→", color = StudioBorderStrong, fontSize = 14.sp)
                MiniTokenBox("B")
            }
            Text("Bölüm B'de sayı ve harf sırayla dönüşür.", color = StudioMuted, fontSize = 10.5.sp)
        }
        FocusGameType.SEQUENCE_MEMORY -> {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("1", "2", "3").forEachIndexed { i, label ->
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(if (i == 1) StudioWhite else StudioSurface, RoundedCornerShape(8.dp))
                            .border(1.dp, if (i == 1) StudioWhite else StudioBorderStrong, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, color = if (i == 1) StudioBlack else StudioSilver, fontWeight = FontWeight.Black, fontSize = 14.sp)
                    }
                }
            }
            Text("Yanan sırayı aklında tut, aynı sırayla dokun.", color = StudioMuted, fontSize = 10.5.sp)
        }
        FocusGameType.PVT -> {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .background(StudioSurface, RoundedCornerShape(10.dp))
                        .border(1.dp, StudioBorderStrong, RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text("BEKLE...", color = StudioMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Text("→", color = StudioBorderStrong, fontSize = 14.sp)
                Box(
                    modifier = Modifier
                        .background(StudioWhite, RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text("248 ms", color = StudioBlack, fontSize = 12.sp, fontWeight = FontWeight.Black)
                }
            }
            Text("Ekran beyaza döndüğü an dokun.", color = StudioMuted, fontSize = 10.5.sp)
        }
    }
}

@Composable
private fun MiniTokenBox(label: String, active: Boolean = false, muted: Boolean = false) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .background(if (active) StudioWhite else StudioSurface, RoundedCornerShape(8.dp))
            .border(1.dp, if (active) StudioWhite else StudioBorder, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = when {
                active -> StudioBlack
                muted -> StudioBorderStrong
                else -> StudioSilver
            },
            fontSize = 15.sp,
            fontWeight = FontWeight.Black
        )
    }
}

