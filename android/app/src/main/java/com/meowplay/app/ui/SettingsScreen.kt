package com.meowplay.app.ui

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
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
            Text("设置", color = palette.textPrimary, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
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
                            "为好奇的猫咪和爱它们的人而做。",
                            color = palette.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
        item {
            SettingsSection(title = "使用方案") {
                Text("♥  所有音效均可免费使用", color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "所有音效和功能都免费开放，无订阅、无广告、无需注册账号。如果 MeowPlay 让你会心一笑，欢迎到支持页面自愿赞赏。",
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 17.sp,
                )
                SettingsLinkRow(text = "支持 MeowPlay", onClick = { openUrl(context, AppConfig.SUPPORT_URL) })
            }
        }
        item {
            SettingsSection(title = "你的数据") {
                SettingsLine("无需注册账号")
                SettingsLine("使用记录和录音只保存在本机")
                SettingsLine("录音从不上传")
                SettingsLine("没有追踪，没有广告")
            }
        }
        item {
            SettingsSection(title = "音效来源与致谢") {
                Text(
                    "部分音效来自 Wikimedia Commons 和 Freesound 上采用知识共享（Creative Commons）许可或公有领域的录音。需要署名的音效在此列出：",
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
                        "Wikimedia Commons · CC BY 4.0 · 经裁剪、滤波与响度归一化后用于 MeowPlay",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                SettingsLinkRow(text = "查看原始来源与许可协议", onClick = { openUrl(context, AppConfig.CC_BY_SOURCE_URL) })
                SettingsLinkRow(text = "完整致谢（支持页面）", onClick = { openUrl(context, AppConfig.SUPPORT_URL) })
            }
        }
        item {
            SettingsSection(title = "法律与支持") {
                SettingsLinkRow(text = "隐私政策（中文）", onClick = { openUrl(context, AppConfig.PRIVACY_URL_ZH) })
                SettingsLinkRow(text = "隐私政策（英文）", onClick = { openUrl(context, AppConfig.PRIVACY_URL) })
                SettingsLinkRow(text = "用户协议", onClick = { openUrl(context, AppConfig.TERMS_URL) })
                SettingsLinkRow(text = "支持与反馈", onClick = { openUrl(context, AppConfig.SUPPORT_URL) })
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
            SettingsSection(title = "重要提示") {
                Text(AppConfig.DISCLAIMER, color = palette.textSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                Text(AppConfig.RECORDING_NOTE, color = palette.textSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                Text("请从低音量开始播放，如果猫咪看起来不舒服请立即停止。", color = palette.textSecondary, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
        item {
            Text(
                "版本 ${AppConfig.APP_VERSION}",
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
            text = title,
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
