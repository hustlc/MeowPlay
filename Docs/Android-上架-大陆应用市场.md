# MeowPlay 安卓版 · 中国大陆应用市场上架手册

> 更新：2026-12-28。范围：Android 版（`com.meowplay.app`）上架华为、小米、OPPO、vivo、荣耀、腾讯应用宝等国内商店，让用户搜 “MeowPlay” 即可下载。纯血鸿蒙（HarmonyOS NEXT）应用市场只收 ArkTS 应用，本手册不覆盖。

## 0. 当前进度总览

| 项目 | 状态 | 说明 |
| --- | --- | --- |
| Release 签名 keystore | ✅ 已完成 | `android/keystore/meowplay-release.p12`（PKCS12，alias `meowplay`）；密码在同目录 `keystore.properties`。**已加入 .gitignore，不会进仓库** |
| GitHub 签名 Secrets | ✅ 已配置 | `ANDROID_KEYSTORE_B64`、`ANDROID_KEYSTORE_PASSWORD`、`ANDROID_KEY_ALIAS`、`ANDROID_KEY_PASSWORD`；CI push 到 main 会自动出 release APK |
| R8 收缩 / 资源压缩 | ✅ 已完成 | `android/app/build.gradle.kts` release 构建启用 `isMinifyEnabled` + `isShrinkResources` |
| 中文隐私政策页面 | ✅ 已完成（待部署生效） | `LegalSite/privacy-zh.html` → https://meowplay-official.pages.dev/privacy-zh.html |
| App 首次启动隐私弹窗 | ✅ 已完成（随 release APK 生效） | `ui/PrivacyConsentScreen.kt`：同意后才能进入引导/主界面；设置页有中文隐私政策入口 |
| 512×512 商店图标 | ✅ 已生成 | `Docs/store-assets/icon-512.png` |
| 软件著作权 / 电子版权认证 | ⬜ 需你本人申请 | 个人可办；见 §3 |
| 工信部 APP 备案 | ⬜ 需你本人申请 | 填写信息见 §2；见 §3 |
| 各商店开发者实名注册 | ⬜ 需你本人完成 | 短信验证码 + 人脸识别 + 签署协议只能本人操作；见 §4 |
| 应用截图 | ⬜ 需真机截取 | 用已安装 release APK 的手机截 4–6 张；见 §6 |

## 1. 签名证书信息（备案 / 商店表单会用到）

以下为公开的证书指纹（非密钥），可直接复制填写：

- 应用包名：`com.meowplay.app`
- 签名证书 MD5：`896239f192934e0563f24f6d3f38bc80`
- 签名证书 SHA-1：`b0ca0dcb1e9396a8df6cb42c92cb84f52a1f0ba9`
- 签名证书 SHA-256：`e61d72601a15f3520eb1d5a4054d3bb1b2c26837424ec9a87842fe7caa8e57c5`
- 证书主题：`CN=MeowPlay, OU=Android, O=vista intelligence, C=CN`
- 公钥（Base64 SubjectPublicKeyInfo，完整值见 `android/keystore/fingerprint.txt`）
- 密钥算法：RSA 4096，有效期 30 年（至 2056 年）

**务必自行备份** `android/keystore/meowplay-release.p12` 与 `keystore.properties`（建议 U 盘 + 网盘各一份）。丢失后无法再更新已上架应用，只能换包名重新上架。不要发到聊天群、不要提交到 Git。

每次出包：push 到 `main`（或在 GitHub Actions 手动触发 `Android Build (APK + unit tests)`），下载 artifact `MeowPlay-android-release-apk` 里的 `app-release.apk`。正式商店只提交这个 release APK，不要提交 debug APK。

## 2. 上架前必须拿到的两个资质

### 2.1 工信部 APP 备案（必须）

- 入口：通过云服务商/接入商的备案系统提交（例如腾讯云、阿里云的「APP 备案」）。个人可备，不要求企业。
- 需要填写：主办者姓名/身份证号、APP 名称 `MeowPlay`、包名 `com.meowplay.app`、运行平台 Android / iOS、签名 MD5（见 §1）、公钥、服务内容（工具/娱乐类，无需服务器）、负责人手机号与邮箱。
- 审核周期：接入商初审 1–3 个工作日 + 管局审核约 1–2 周（最长 20 个工作日）。
- 备案通过后拿到备案号，填到各商店上架表单，并回填到 `android/app/src/main/java/com/meowplay/app/AppConfig.kt` 的 `ICP_RECORD_NUMBER`（设置页会显示）。
- iOS 版将来上中国区 App Store 也需要同一备案号。

### 2.2 软著或电子版权认证（必须）

- 华为、小米、OPPO、vivo、荣耀、应用宝上架均要求《计算机软件著作权登记证书》或第三方电子版权认证。
- 路线 A（免费但慢）：中国版权保护中心「计算机软件著作权登记」，个人著作权人，需源代码前后各 30 页 + 软件说明书 + 身份证，普通流程约 30–60 个工作日。
- 路线 B（付费、快）：第三方电子版权认证（如易版权等），通常 1–5 个工作日出证、几百元，多数商店接受；具体以各商店当期审核要求为准。
- 关键一致性：软件名称（建议 `MeowPlay 猫叫音效软件` 或 `MeowPlay`）、版本号 `1.0.0`、著作权人（你本人姓名）需与商店注册主体一致。

## 3. 逐平台实名注册与提交（需你本人操作）

> 说明：实名注册需要**接收你手机号的短信验证码、本人人脸识别、签署平台协议**，这些只能你本人完成；我无法代收短信、代过人脸或代签协议，也不会打开/上传你的身份证照片。你完成账号注册后，我可以帮你把每个平台要填的文案、权限说明、证书指纹逐项整理好（见 §5），并陪你逐屏核对。

统一流程：手机号注册 → 实名认证（身份证 + 人脸）→ 创建应用（名称 `MeowPlay`，包名 `com.meowplay.app`）→ 填写 §5 信息 → 上传 release APK 与截图 → 提交软著/电子版权、备案号 → 提交审核。

| 平台 | 开发者入口 | 个人开发者 | 备注 |
| --- | --- | --- | --- |
| 华为应用市场 | developer.huawei.com（华为开发者联盟） | 支持 | 审核较严，务必保证 App 内能打开隐私政策、首次启动有隐私同意 |
| 小米应用商店 | dev.mi.com（小米开放平台） | 支持 | 需软著/电子版权 + 备案 |
| OPPO 软件商店 | open.oppomobile.com | 支持 | 需实名；应用名与软著保持一致 |
| vivo 应用商店 | dev.vivo.com.cn | 支持 | 需实名；审核会实测权限申请时机 |
| 荣耀应用市场 | developer.honor.com | 支持 | 需实名；同华为系 |
| 腾讯应用宝 | open.qq.com | 支持 | 个人开发者需实名，可能要求手持身份证照片 |
| 360 / 百度手机助手 | 可选同步 | 支持 | 非必须，可后补 |

注意：

1. 应用名称先在各商店搜一下 `MeowPlay`，确认没有同名占位；如有冲突，用「MeowPlay 猫叫音效」并在软著里用一致名称。
2. 类目选 **实用工具 / 娱乐**，**不要选游戏**（游戏需要版号，我们不需要）。
3. 免费、无内购、无广告：无需支付资质、无需版号。
4. 当前 Android 界面文案主要为英文，部分国内商店审核可能要求中文界面或至少中文名称/简介；若被以「未中文化」驳回，需要把 UI 文案做一套中文（可作为下一步）。

## 4. 商店提交信息（直接复制）

**应用名称**：`MeowPlay`（商店允许副标题时用 `MeowPlay 猫叫音效`）

**一句话简介**：`猫叫音效与趣味猫语翻译，和猫咪一起玩的小工具`

**应用介绍**：

```text
MeowPlay 是一款为爱猫人士打造的猫叫音效与趣味猫语翻译应用，所有功能完全免费，无广告、无内购、无需注册账号。

【29 种猫叫与猫咪声音】覆盖 8 大分类，一键播放，支持收藏、歌单与播放记录。
【趣味猫语翻译】
· 人 → 猫：输入一句话，MeowPlay 从音效库中挑选合适的猫叫作为回应；
· 猫 → 人：录制最多 10 秒的猫叫，在手机本地分析节奏与音量，生成轻松有趣的“喵语”解读（仅供娱乐，不是真实翻译）。
【只在本机处理】不申请网络权限、不收集个人信息；录音仅在本机临时处理，不上传，离开页面即删除。
【温馨提醒】请从较低音量开始播放；如果猫咪走开、飞机耳或显得不适，请立即停止。本应用仅供娱乐与互动，不提供兽医或行为训练建议。
```

**关键词**：`猫叫, 猫语翻译, 猫咪, 猫叫模拟器, 逗猫, 猫咪翻译, MeowPlay`

**权限说明**：

- `RECORD_AUDIO（麦克风）`：仅在你主动点击“录制猫叫”进行猫→人趣味分析时申请；用于录制最长约 10 秒的猫叫并在本机分析，不上传；拒绝后不影响其他功能。
- 本应用不申请网络、存储、定位、通讯录、相机等其他权限（Android 版 Manifest 无 INTERNET 权限）。

**隐私政策 URL**：`https://meowplay-official.pages.dev/privacy-zh.html`

**开发者信息**：vista intelligence ｜ 联系邮箱：licong28@hotmail.com ｜ 官网：https://meowplay-official.pages.dev/

**软著/电子版权**：软件名称 MeowPlay（版本 1.0.0），著作权人 = 你本人

**APP 备案号**：备案通过后填写（同时回填 `AppConfig.ICP_RECORD_NUMBER`）

## 5. 截图与素材要求

- 商店图标：512×512 PNG，见 `Docs/store-assets/icon-512.png`。
- 截图：4–6 张竖屏，建议 1080×1920 或 1080×2400（用手机系统截屏即可，不要带手机状态栏更好）。建议顺序：① 首页音效列表 ② 分类/搜索 ③ 猫→人翻译结果 ④ 人→猫翻译 ⑤ 收藏/歌单 ⑥ 设置页（含“隐私政策（中文）”入口）。
- 不建议自己 P 图伪造界面，审核可能比对实际界面。

## 6. 操作顺序建议

1. 拉取本次提交后的 CI release APK，安装到手机确认：首次启动出现「隐私保护提示」，点「查看完整《隐私政策》」能打开网页，同意后正常进入。
2. 用手机截图（4–6 张）。
3. 提交软著或电子版权认证（个人身份证）。
4. 提交 APP 备案（§1 与 §2.1 信息）。
5. 拿着备案号 + 版权证书，按 §3 逐个平台注册实名、提交（§4 文案）。
6. 拿到备案号后回填 `AppConfig.ICP_RECORD_NUMBER`，出下一版更新即可。
