package com.salyasumukogullari.odakcpt.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salyasumukogullari.odakcpt.BuildConfig
import com.salyasumukogullari.odakcpt.R
import com.salyasumukogullari.odakcpt.ui.components.OdakCard
import com.salyasumukogullari.odakcpt.ui.components.OdakPrimaryButton
import com.salyasumukogullari.odakcpt.ui.components.OdakSecondaryButton
import com.salyasumukogullari.odakcpt.ui.components.OdakSectionLabel
import com.salyasumukogullari.odakcpt.ui.components.OdakStatusBadge
import com.salyasumukogullari.odakcpt.ui.components.StudioAppBadgeIcon
import com.salyasumukogullari.odakcpt.ui.theme.*

private data class StudioProduct(
    val key: String,
    val name: String,
    val category: String,
    val summary: String,
    val status: String,
    val url: String
)

/**
 * SAYIN STUDIO — KYKTagram Ekosistemi Siyah • Beyaz • Elektrolit Volt Limon Ürün Vitrini.
 */
@Composable
fun OtherAppsScreen(
    onCheckUpdate: () -> Unit = {},
    onOpenPrivacy: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val contactEmail = "sayinenes66123@gmail.com"

    fun openUrl(url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "Bağlantı açılamadı.", Toast.LENGTH_SHORT).show()
        }
    }

    fun sendEmail() {
        runCatching {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$contactEmail")).apply {
                putExtra(Intent.EXTRA_SUBJECT, "SAYIN STUDIO — Odak v${BuildConfig.VERSION_NAME}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cb?.setPrimaryClip(ClipData.newPlainText("E-posta", contactEmail))
            Toast.makeText(context, "E-posta kopyalandı: $contactEmail", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyEmail() {
        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cb?.setPrimaryClip(ClipData.newPlainText("E-posta", contactEmail))
        Toast.makeText(context, "E-posta kopyalandı.", Toast.LENGTH_SHORT).show()
    }

    val apps = listOf(
        StudioProduct("odak_cpt", "Odak", "Bilişsel Performans", "Çeldiricili sürekli performans testi, 16 görsel + 20 ses motoru, odak oyunları ve çevrimdışı PDF/CSV karne.", "v${BuildConfig.VERSION_NAME} • Kurulu", "https://github.com/m4nyax/odak-cpt-android/releases/latest"),
        StudioProduct("kyktagram", "KYKTagram", "Öğrenci & Kampüs", "KYK ve kampüs yaşamını tek çatı altında toplayan sade, hızlı ve topluluk odaklı sosyal deneyim.", "GitHub Sürümü", "https://github.com/m4nyax/kyktagram/releases/latest"),
        StudioProduct("salyakasa", "SalyaKasa", "Kişisel Finans", "İnternetsiz çalışan, gizlilik odaklı bütçe, harcama ve birikim takip asistanı.", "Geliştirmede", "https://github.com/m4nyax"),
        StudioProduct("salyadpi", "SalyaDpi", "Ağ & Gizlilik", "Yerel DNS/DoH yönetimi, bağlantı profili optimizasyonu ve izleyici filtreleme aracı.", "Geliştirmede", "https://github.com/m4nyax"),
        StudioProduct("vara", "Vara", "Üretkenlik", "Sade arayüzlü, dikkat dağıtmayan günlük planlama ve kişisel düzen aracı.", "Planlanıyor", "https://github.com/m4nyax"),
        StudioProduct("spotlog", "SpotLog", "Kayıt & Arşiv", "Konum, anı ve gözlem notlarını düzenli kartlar halinde çevrimdışı saklayan günlük.", "Planlanıyor", "https://github.com/m4nyax"),
        StudioProduct("salyabelge", "SalyaBelge", "Belge & PDF", "Belgeleri hızlıca tarama, düzenleme, birleştirme ve PDF olarak dışa aktarma stüdyosu.", "Geliştirmede", "https://github.com/m4nyax")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("EKOSİSTEM", color = VoltLemon, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.6.sp)
                Text("SAYIN STUDIO", color = StudioWhite, fontSize = 24.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
            }
            OdakSecondaryButton("KVKK / Yasal", height = 36.dp, onClick = onOpenPrivacy)
        }

        // Studio Hero Card
        OdakCard(padding = 20.dp, spacing = 10.dp) {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.studio_logo),
                    contentDescription = "SAYIN STUDIO",
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.5.dp, VoltLemonBorder, RoundedCornerShape(18.dp))
                )
                Text(
                    text = "SAYIN STUDIO",
                    color = StudioWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.4.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Sade, reklamsız, gizlilik ve yerel veri öncelikli yazılım ekosistemi.",
                    color = StudioSilver,
                    fontSize = 11.5.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OdakSecondaryButton("GitHub", height = 38.dp, onClick = { openUrl("https://github.com/m4nyax") })
                    OdakPrimaryButton("Güncelleme Kontrolü", height = 38.dp, onClick = onCheckUpdate)
                }
            }
        }

        OdakSectionLabel("UYGULAMALAR", trailing = "${apps.size} ÜRÜN")

        apps.forEach { app ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(StudioSurface)
                    .border(1.dp, if (app.key == "odak_cpt") VoltLemonBorder else StudioBorder, RoundedCornerShape(16.dp))
                    .clickable { openUrl(app.url) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StudioAppBadgeIcon(appKey = app.key, sizeDp = 46.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(app.name, color = StudioWhite, fontSize = 14.5.sp, fontWeight = FontWeight.Black)
                        OdakStatusBadge(app.status, accent = app.key == "odak_cpt")
                    }
                    Text(app.category, color = VoltLemon.copy(alpha = 0.85f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(app.summary, color = StudioSilver, fontSize = 11.5.sp, lineHeight = 15.5.sp)
                }
            }
        }

        OdakCard(padding = 16.dp, spacing = 6.dp) {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("İLETİŞİM VE GERİ BİLDİRİM", color = StudioMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Text(contactEmail, color = StudioWhite, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { sendEmail() }) { Text("E-posta Gönder", color = VoltLemon, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                    TextButton(onClick = { copyEmail() }) { Text("Kopyala", color = StudioSilver, fontSize = 11.5.sp) }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = buildAnnotatedString {
                    append("Muhammed Enes ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Black, color = VoltLemon)) { append("SAYIN") }
                    append("  •  SAYIN STUDIO")
                },
                color = StudioSilver,
                fontSize = 13.sp,
                letterSpacing = 0.4.sp
            )
            Text("Odak v${BuildConfig.VERSION_NAME} • Tıbbi tanı aracı değildir", color = StudioMuted, fontSize = 10.sp)
        }
    }
}
