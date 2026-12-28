package com.meowplay.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meowplay.app.AppConfig
import com.meowplay.app.data.MeowAppState

@Composable
fun SettingsScreen(state: MeowAppState, modifier: Modifier = Modifier) {
    val palette = meowPalette()
    val context = androidx.compose.ui.platform.LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text("Settings", color = palette.textPrimary, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        }
        item {
            MeowCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    SugarMascot(mood = MascotMood.HAPPY, size = 60.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("MeowPlay", color = palette.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text(
                            "Made for curious cats and their humans.",
                            color = palette.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
        item {
            SettingsSection(title = "Plan") {
                Text("♥  Every sound is free", color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "Every sound and feature is free. No subscriptions, no ads, no account. If MeowPlay makes you smile, voluntary tips are welcome on the support page.",
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 17.sp,
                )
                SettingsLinkRow(text = "Support MeowPlay", onClick = { openUrl(context, AppConfig.SUPPORT_URL) })
            }
        }
        item {
            SettingsSection(title = "About your data") {
                SettingsLine("No account")
                SettingsLine("Activity and recordings stay on this device")
                SettingsLine("Recordings are never uploaded")
                SettingsLine("No tracking or ads")
            }
        }
        item {
            SettingsSection(title = "Sound credits") {
                Text(
                    "Several sounds come from Creative Commons and public-domain recordings on Wikimedia Commons and Freesound. Sounds that require attribution are credited here:",
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 17.sp,
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "“Weibliche Britisch Kurzhaar will Futter C1277 MIAUEN” by PantheraLeo1359531",
                        color = palette.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "Wikimedia Commons · CC BY 4.0 · trimmed, filtered, and loudness-normalized for MeowPlay",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                SettingsLinkRow(text = "View source and license", onClick = { openUrl(context, AppConfig.CC_BY_SOURCE_URL) })
                SettingsLinkRow(text = "Full credits on the support page", onClick = { openUrl(context, AppConfig.SUPPORT_URL) })
            }
        }
        item {
            SettingsSection(title = "Legal & support") {
                SettingsLinkRow(text = "隐私政策（中文）", onClick = { openUrl(context, AppConfig.PRIVACY_URL_ZH) })
                SettingsLinkRow(text = "Privacy", onClick = { openUrl(context, AppConfig.PRIVACY_URL) })
                SettingsLinkRow(text = "Terms", onClick = { openUrl(context, AppConfig.TERMS_URL) })
                SettingsLinkRow(text = "Support", onClick = { openUrl(context, AppConfig.SUPPORT_URL) })
                if (AppConfig.ICP_RECORD_NUMBER.isNotBlank()) {
                    Text(
                        "ICP备案号：${AppConfig.ICP_RECORD_NUMBER}",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                    )
                }
            }
        }
        item {
            SettingsSection(title = "Important") {
                Text(AppConfig.DISCLAIMER, color = palette.textSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                Text(AppConfig.RECORDING_NOTE, color = palette.textSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                Text("Begin at low volume and stop if your cat seems uncomfortable.", color = palette.textSecondary, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
        item {
            Text(
                "Version ${AppConfig.APP_VERSION}",
                color = palette.textSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(start = 6.dp, bottom = 8.dp),
            )
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    val palette = meowPalette()
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title.uppercase(),
            color = palette.textSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 6.dp),
        )
        MeowCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsLine(text: String) {
    val palette = meowPalette()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
            imageVector = Icons.Filled.Favorite,
            contentDescription = null,
            tint = palette.roseInk,
            modifier = Modifier.size(14.dp),
        )
        Text(text, color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SettingsLinkRow(text: String, onClick: () -> Unit) {
    val palette = meowPalette()
    Text(
        text = text,
        color = palette.roseInk,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 2.dp),
    )
}
