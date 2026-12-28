package com.meowplay.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * First-launch privacy notice required by mainland China app stores:
 * the user must read and agree before any other feature (and before any
 * runtime permission request) is available.
 */
@Composable
fun PrivacyConsentScreen(
    onAgree: () -> Unit,
    onOpenPolicy: () -> Unit,
    onExit: () -> Unit,
) {
    val palette = meowPalette()
    var showDeclineDialog by remember { mutableStateOf(false) }

    MeowBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))
            SugarMascot(mood = MascotMood.WINK, size = 96.dp)
            Text(
                text = "隐私保护提示",
                color = palette.textPrimary,
                fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            MeowCard(modifier = Modifier.fillMaxWidth().weight(1f)) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "欢迎使用 MeowPlay（开发者：vista intelligence）。我们非常重视你的个人信息保护，请在使用前阅读以下说明：",
                        color = palette.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 21.sp,
                    )
                    PrivacyPoint(
                        title = "不收集个人信息",
                        body = "本应用不要求注册账号，不收集、不上传、不向第三方共享你的个人信息；应用内没有广告、没有第三方统计或推送 SDK。"
                    )
                    PrivacyPoint(
                        title = "麦克风权限说明",
                        body = "仅当你主动点击“录制猫叫”进行猫语翻译时，才会申请麦克风权限。录音用于在本机分析节奏与音量，最长约 10 秒，不会上传服务器。"
                    )
                    PrivacyPoint(
                        title = "录音与本地数据",
                        body = "录音保存在本机临时目录，重新录音、离开翻译页面或关闭应用后即删除。收藏、歌单、播放记录与猫咪反馈仅保存在本机。"
                    )
                    PrivacyPoint(
                        title = "你的权利",
                        body = "你可以随时在系统设置中撤回麦克风权限，或通过“清除数据/卸载应用”删除全部本地记录。本应用为娱乐与互动用途，不提供真实的动物语言翻译或兽医建议。"
                    )
                    Text(
                        text = "点击“同意并继续”，即表示你已阅读并同意《MeowPlay 隐私政策》。",
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                    )
                }
            }
            MeowSoftButton(
                text = "查看完整《隐私政策》",
                onClick = onOpenPolicy,
                modifier = Modifier.fillMaxWidth(),
            )
            MeowPrimaryButton(
                text = "同意并继续",
                onClick = onAgree,
                modifier = Modifier.fillMaxWidth(),
            )
            MeowSoftButton(
                text = "不同意并退出",
                onClick = { showDeclineDialog = true },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (showDeclineDialog) {
        AlertDialog(
            onDismissRequest = { showDeclineDialog = false },
            containerColor = palette.card,
            title = {
                Text(
                    "需要同意隐私政策后才能使用",
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    "MeowPlay 不会收集你的个人信息，但需要你同意上述说明后才能继续使用。你可以关闭应用，或返回再次阅读。",
                    color = palette.textSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDeclineDialog = false
                    onExit()
                }) {
                    Text("退出应用", color = palette.roseInk, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeclineDialog = false }) {
                    Text("返回", color = palette.textSecondary)
                }
            },
        )
    }
}

@Composable
private fun PrivacyPoint(title: String, body: String) {
    val palette = meowPalette()
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = "•  $title", color = palette.roseInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text(text = body, color = palette.textSecondary, fontSize = 13.sp, lineHeight = 19.sp)
    }
}
