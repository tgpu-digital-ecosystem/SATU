package com.example.ui.satu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.SatuStrings
import com.example.ui.components.SatuCard
import com.example.ui.components.SatuPrimaryButton
import com.example.ui.components.SatuSecondaryButton
import com.example.ui.components.SatuText
import com.example.ui.components.ScreenTitle
import com.example.util.DocumentExporter

@Composable
fun SatuFeedbackScreen(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val title = SatuStrings.get("settings_support_title", language)
    val desc = when (language) {
        AppLanguage.MS -> "Hantar cadangan, laporan pepijat atau maklum balas terus kepada pasukan SATU."
        AppLanguage.EN -> "Send suggestions, bug reports, or feedback directly to the SATU team."
        AppLanguage.AR -> "أرسل اقتراحاتك أو تقارير الأخطاء أو ملاحظاتك مباشرة إلى فريق SATU."
        AppLanguage.ZH -> "直接向 SATU 团队发送建议、问题报告或使用反馈。"
        AppLanguage.TA -> "பரிந்துரைகள் அல்லது பிழை அறிக்கைகளை SATU குழுவிற்கு அனுப்பவும்."
        AppLanguage.ID -> "Kirim saran, laporan bug, atau masukan langsung ke tim SATU."
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(cs.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenTitle(title = title, subtitle = desc)
            SatuCard {
                SatuText(text = desc, style = MaterialTheme.typography.bodyMedium)
                SatuPrimaryButton(
                    text = SatuStrings.get("settings_email_btn", language),
                    icon = Icons.Default.Email,
                    onClick = { DocumentExporter.openUrl(context, "mailto:moesaffin@gmail.com?subject=SATU%202.0%20Feedback") },
                    modifier = Modifier.testTag("feedback_email_button")
                )
                SatuSecondaryButton(
                    text = SatuStrings.get("action_whatsapp", language),
                    icon = Icons.AutoMirrored.Filled.Chat,
                    onClick = { DocumentExporter.shareViaWhatsApp(context, "SATU 2.0 Feedback:") },
                    modifier = Modifier.testTag("feedback_wa_button")
                )
            }
        }
    }
}
