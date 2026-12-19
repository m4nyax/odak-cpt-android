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
import androidx.compose.material3.OutlinedButton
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
import com.salyasumukogullari.odakcpt.ui.components.StudioAppBadgeIcon
import com.salyasumukogullari.odakcpt.ui.theme.StudioBlack
import com.salyasumukogullari.odakcpt.ui.theme.StudioBorder
import com.salyasumukogullari.odakcpt.ui.theme.StudioMuted
import com.salyasumukogullari.odakcpt.ui.theme.StudioSilver
import com.salyasumukogullari.odakcpt.ui.theme.StudioSurface
import com.salyasumukogullari.odakcpt.ui.theme.StudioWhite

private data class StudioProduct(
    val key: String,
    val name: String,
    val category: String,
    val summary: String,
    val status: String,
    val url: String
)

/**
 * Salyasümükoğulları Studio — KYKTagram tarzı sade siyah-beyaz Stüdyo & Ürün Vitrini.
 * Güncel simgeler, kısa açıklamalar, sayinenes66123@gmail.com iletişim kısayolu,
 * Muhammed Enes SAYIN imzası ve manuel OTA güncelleme kontrolü içerir.
 */
@Composable
fun OtherAppsScreen(
    onCheckUpdate: () -> Unit = {},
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
                putExtra(Intent.EXTRA_SUBJECT, "Salyasümükoğulları Studio — Odak-CPT v${BuildConfig.VERSION_NAME}")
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
        StudioProduct(
            key = "odak_cpt",
            name = "Odak-CPT",
            category = "Bilişsel Performans",
            summary = "Çeldiricili sürekli performans testi, 2D/3D + sesli uyaran motoru, odak oyunları ve çevrimdışı PDF karne.",
            status = "v${BuildConfig.VERSION_NAME} • Kurulu",
            url = "https://github.com/m4nyax/odak-cpt-android/releases/latest"
        ),
        StudioProduct(
            key = "kyktagram",
            name = "KYKTagram",
            category = "Öğrenci & Kampüs",
            summary = "KYK ve kampüs yaşamını tek çatı altında toplayan sade, hızlı ve topluluk odaklı sosyal deneyim.",
            status = "GitHub Sürümü",
            url = "https://github.com/m4nyax/kyktagram/releases/latest"
        ),
        StudioProduct(
            key = "salyakasa",
            name = "SalyaKasa",
            category = "Kişisel Finans",
            summary = "İnternetsiz çalışan, gizlilik odaklı bütçe, harcama ve birikim takip asistanı.",
            status = "Geliştirmede",
            url = "https://github.com/m4nyax"
        ),
        StudioProduct(
            key = "salyadpi",
            name = "SalyaDpi",
            category = "Ağ & Gizlilik",
            summary = "Yerel DNS/DoH yönetimi, bağlantı profili optimizasyonu ve izleyici filtreleme aracı.",
            status = "Geliştirmede",
            url = "https://github.com/m4nyax"
        ),
        StudioProduct(
            key = "vara",
            name = "Vara",
            category = "Üretkenlik",
            summary = "Sade arayüzlü, dikkat dağıtmayan günlük planlama ve kişisel düzen aracı.",
            status = "Planlanıyor",
            url = "https://github.com/m4nyax"
        ),
        StudioProduct(
            key = "spotlog",
            name = "SpotLog",
            category = "Kayıt & Arşiv",
            summary = "Konum, anı ve gözlem notlarını düzenli kartlar halinde çevrimdışı saklayan günlük.",
            status = "Planlanıyor",
            url = "https://github.com/m4nyax"
        ),
        StudioProduct(
            key = "salyabelge",
            name = "SalyaBelge",
            category = "Belge & PDF",
            summary = "Belgeleri hızlıca tarama, düzenleme, birleştirme ve PDF olarak dışa aktarma stüdyosu.",
            status = "Geliştirmede",
            url = "https://github.com/m4nyax"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "STÜDYO",
                color = StudioWhite,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp
            )
            TextButton(onClick = onBack) {
                Text("Geri", color = StudioSilver, fontSize = 13.sp)
            }
        }

        // Studio Hero Card (KYKTagram-aligned centered monochrome card)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSurface, RoundedCornerShape(16.dp))
                .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                .padding(vertical = 22.dp, horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.studio_logo),
                contentDescription = "Salyasümükoğulları Studio",
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
            )
            Text(
                text = "SALYASÜMÜKOĞULLARI STUDIO",
                color = StudioWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.8.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Sade, reklamsız, gizlilik ve yerel veri öncelikli yazılım ürünleri.",
                color = StudioMuted,
                fontSize = 11.5.sp,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { openUrl("https://github.com/m4nyax") },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("GitHub", color = StudioWhite, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onCheckUpdate,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Güncelleme Kontrolü", color = StudioWhite, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Section title
        Text(
            text = "UYGULAMALAR",
            color = StudioMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.6.sp,
            modifier = Modifier.padding(top = 4.dp, start = 2.dp)
        )

        // Product cards
        apps.forEach { app ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioSurface, RoundedCornerShape(15.dp))
                    .border(1.dp, StudioBorder, RoundedCornerShape(15.dp))
                    .clickable { openUrl(app.url) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StudioAppBadgeIcon(appKey = app.key, sizeDp = 46.dp)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = app.name,
                            color = StudioWhite,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = app.status,
                            color = StudioSilver,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .background(StudioBlack, RoundedCornerShape(6.dp))
                                .border(1.dp, StudioBorder, RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = app.category,
                        color = StudioMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = app.summary,
                        color = StudioSilver,
                        fontSize = 11.5.sp,
                        lineHeight = 15.5.sp
                    )
                }
            }
        }

        // Contact card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSurface, RoundedCornerShape(15.dp))
                .border(1.dp, StudioBorder, RoundedCornerShape(15.dp))
                .clickable { sendEmail() }
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "İLETİŞİM VE GERİ BİLDİRİM",
                color = StudioMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
            Text(
                text = contactEmail,
                color = StudioWhite,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { sendEmail() }) {
                    Text("E-posta Gönder", color = StudioWhite, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = { copyEmail() }) {
                    Text("Kopyala", color = StudioSilver, fontSize = 11.5.sp)
                }
            }
        }

        // Developer signature (Muhammed Enes SAYIN — surname bold)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = buildAnnotatedString {
                    append("Muhammed Enes ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Black, color = StudioWhite)) {
                        append("SAYIN")
                    }
                },
                color = StudioSilver,
                fontSize = 13.5.sp,
                letterSpacing = 0.4.sp
            )
            Text(
                text = "Odak-CPT v${BuildConfig.VERSION_NAME} • Tıbbi tanı aracı değildir",
                color = StudioMuted,
                fontSize = 10.sp
            )
        }
    }
}
