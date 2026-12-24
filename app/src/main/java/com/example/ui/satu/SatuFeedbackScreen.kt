package com.example.ui.satu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.ui.SatuUiState
import com.example.ui.components.SatuCard
import com.example.ui.components.SatuSecondaryButton
import com.example.ui.components.ScreenTitle
import com.example.ui.theme.SurfacePage
import com.example.ui.theme.TextSecondary
import com.example.util.DocumentExporter
import java.net.URLEncoder

@Composable
fun SatuFeedbackScreen(state: SatuUiState) {
    val context = LocalContext.current
    val lang = state.language

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfacePage),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenTitle(
                title = when (lang) { AppLanguage.MS -> "Maklum Balas"; AppLanguage.EN -> "Feedback"; AppLanguage.AR -> "ملاحظات" },
                subtitle = when (lang) {
                    AppLanguage.MS -> "Kongsi cadangan untuk menambah baik SATU."
                    AppLanguage.EN -> "Share your suggestions to improve SATU."
                    AppLanguage.AR -> "أرسل اقتراحاتك لتحسين SATU."
                }
            )
            SatuCard {
                Text(
                    when (lang) {
                        AppLanguage.MS -> "Hubungi pasukan TGPU terus melalui WhatsApp atau e-mel."
                        AppLanguage.EN -> "Reach the TGPU team directly via WhatsApp or email."
                        AppLanguage.AR -> "تواصل مع فريق TGPU مباشرة عبر واتساب أو البريد الإلكتروني."
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )
                SatuSecondaryButton(
                    text = "WhatsApp",
                    icon = Icons.Default.Chat,
                    onClick = {
                        val msg = URLEncoder.encode("SATU Beta feedback:", "UTF-8")
                        DocumentExporter.openUrl(context, "https://wa.me/60126143812?text=$msg")
                    }
                )
                SatuSecondaryButton(
                    text = "Email",
                    icon = Icons.Default.Mail,
                    onClick = {
                        DocumentExporter.openUrl(context, "mailto:mamduh@tgpugulf.com?subject=SATU%20Beta%20Feedback")
                    }
                )
            }
        }
    }
}
