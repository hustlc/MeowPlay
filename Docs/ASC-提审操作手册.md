# MeowPlay App Store 提审操作手册（v1 全免费）

更新时间：2026-12-28（Asia/Shanghai）
适用版本：v1.0.0（build 由 CI run number 生成），iOS 17+，仅 iPhone，仅美国区，全免费、无内购。

> 这份手册只写「现在要做什么、点哪里、填什么」。文案正文在 `Docs/App-Store-Metadata.md`，背景与风险口径在 `Docs/上架方案-美国区-v1.md`。
> 标 **【你】** 的步骤必须由你本人完成（实名、付费、账号安全）；标 **【已就绪】** 的是代码/仓库里已经准备好的；标 **【待办】** 的是拿到账号后才能做、或还没做的。

---

## 0. 一页纸看板

| 环节 | 状态 | 说明 |
|---|---|---|
| 全免费产品形态、29 卡 / 8 分类、Cat → Human 录音单元 | 【已就绪】 | `6cdb11d`，CI 72 测试全绿 |
| 官网 Privacy / Terms / Support（Cloudflare Pages 自动部署） | 【已就绪】 | `https://meowplay-official.pages.dev/` |
| 提审英文文案（名称、副标题、描述、关键词、Review notes、截图脚本） | 【已就绪】 | `Docs/App-Store-Metadata.md` |
| `ITSAppUsesNonExemptEncryption=NO`、`TARGETED_DEVICE_FAMILY=1`、麦克风用途文案 | 【已就绪】 | `project.yml` |
| `PrivacyInfo.xcprivacy`（不跟踪、不收集、UserDefaults CA92.1） | 【已就绪】 | `MeowPlay/Resources/PrivacyInfo.xcprivacy` |
| 发布工作流 `ios-release.yml` + `ci/ExportOptions.plist`（macos-26 / Xcode 26 / API Key 自动签名 / validate / upload / dry_run） | 【已就绪】 | 本轮新增，首次真跑要等账号和 Secrets |
| 付费 Apple Developer Program 会员 | 【你】 | ¥688/年，iPhone 上 Apple Developer App 实名 + 付费 |
| App ID、ASC App 记录、协议、API Key、GitHub Secrets | 【你】 | 见第 1–2 节 |
| 首次签名上传 → TestFlight 处理完成 | 【待办】 | 账号就绪后由你触发 workflow，我协助看日志 |
| App Store 截图（6.9"，3–7 张） | 【待办】 | 必须从提交构建截取，仓库目前没有截图 |
| ASC 各表单填写 + 提交审核 | 【你+我】 | 第 4 节逐屏给答案 |

---

## 1. 付费开发者账号（P1，只有你本人能做）

### 1.1 在 iPhone 上注册（约 15 分钟 + 等审批）

1. App Store 下载 **Apple Developer** App（蓝色图标）。
2. 用你准备用来上架的 Apple ID 登录 → Account → **Enroll Now / 现在注册**。
3. 实体类型选 **Individual（个人）**：最快、不需要 D-U-N-S、不需要公司。卖家显示名会是你身份证姓名的拼音，不能隐藏、不能改成 MeowPlay（App 名仍叫 MeowPlay）。
4. 姓名、地址、电话必须与 **身份证完全一致**；地区选中国大陆，年费 **¥688**（US$99，自动续订）。
5. 按提示完成 **身份证拍照 + 自拍/人脸验证**，并在 App 内用绑定支付方式付年费。
6. 账号必须开启 **双重认证**（系统设置 → Apple ID → 登录与安全）。
7. 通常 24–48 小时通过，年底/节假预留 **3–5 个工作日**。通过前不要做后面的 ASC 步骤。

### 1.2 拿到 Team ID【回填给我】

通过后：
- Apple Developer App → Account → **Membership details** → 记下 **Team ID**（10 位字母数字，例如 `AB12CD34EF`）。注意：现在 Sideloadly 用的 `3L2SQ63ZBS` 是免费个人 team，**付费后 Team ID 会不同**。
- 同时确认 developer.apple.com 右上角账号 → Membership details 显示 **Apple Developer Program: Active**。

### 1.3 创建 App ID

developer.apple.com → Account → **Certificates, Identifiers & Profiles** → Identifiers → 点 **+** → 选 **App IDs** → **App**：
- Description：`MeowPlay`
- Bundle ID：**Explicit**，填 `com.meowplay.app`
- Capabilities：全部保持默认（不需要额外能力）
- 保存。若提示已存在（自动签名可能已代建），直接跳到下一步。

### 1.4 App Store Connect 新建 App

appstoreconnect.apple.com → **Apps** → **+** → **New App**：

| 字段 | 填写 |
|---|---|
| 平台 | iOS |
| 名称 | `MeowPlay: Cat Sounds`（若被占用，依次试 `MeowPlay – Cat Sounds`、`MeowPlay`；名称可之后改，但要重审） |
| 主要语言 | English (U.S.) |
| Bundle ID | `com.meowplay.app` |
| SKU | `MEOWPLAY001` |
| 用户访问权限 | Full Access |

### 1.5 协议（Business）

App Store Connect → **Business（商务）** → **Agreements, Tax, and Banking**：
- **Free Apps** 协议：点进去 → 联系信息填好 → **Accept**。这是必须的，不签无法上架也无法上传构建。
- **Paid Applications** 协议 / W-8BEN 税表 / 银行账户 / Small Business Program：v1 全免费、无内购，**全部不需要**，先不办（以后加打赏 IAP 或付费版再回来签 Paid、填 W-8BEN、加银行账户、申请小企业计划 15% 费率）。

### 1.6 创建 App Store Connect API Key（Admin 角色）

App Store Connect → **Users and Access（用户和访问）** → **Integrations（整合）** → **App Store Connect API** → **Team Keys** → 点 **+**：
- 名称：`MeowPlay CI Release`
- 访问权（角色）：**Admin**（不要选 App Manager——云端管理式分发证书会建不出来，报 `No signing certificate "iOS Distribution" found`）
- 生成后记录 **Key ID** 和本页顶部的 **Issuer ID**，并点 **Download API Key** 下载 `.p8`（**只能下一次**，妥善保存）。

---

## 2. 把发布凭据放进 GitHub（只填仓库 Settings，不要发聊天里）

GitHub 仓库 `hustlc/MeowPlay` → **Settings** → **Secrets and variables** → **Actions**：

**Repository secrets**（Secrets 页签）：
| 名称 | 值 |
|---|---|
| `ASC_KEY_ID` | 1.6 的 Key ID（10 位） |
| `ASC_ISSUER_ID` | 1.6 的 Issuer ID（UUID 格式） |
| `ASC_KEY_P8_B64` | `.p8` 文件内容的 Base64（单行）。Windows PowerShell 生成：`[Convert]::ToBase64String([IO.File]::ReadAllBytes("C:\路径\AuthKey_XXXXXXXXXX.p8"))` |

**Repository variables**（Variables 页签）：
| 名称 | 值 |
|---|---|
| `APPLE_TEAM_ID` | 1.2 的 Team ID |

不需要新建 Environment；工作流引用 `environment: app-store` 时 GitHub 会自动创建（无保护规则）。

---

## 3. 触发签名构建与上传

仓库 **Actions** → **iOS Release Upload (App Store Connect)** → **Run workflow**：

1. **第一次先点 dry run**：`dry_run = true`，`build_number` 留空，`runner = macos-26`。这一步只做：选 Xcode 26 → 注入 Team ID / build number → Archive → 自动签名导出 `MeowPlay.ipa` → 上传 artifact，不调用 Apple 上传接口。
   - 预期日志：`Selecting /Applications/Xcode_26…` → `project.yml: DEVELOPMENT_TEAM=…, CURRENT_PROJECT_VERSION=…` → `ARCHIVE SUCCEEDED` → `EXPORT SUCCEEDED`。
   - 常见失败：`No signing certificate` → API Key 角色不是 Admin，重建 Key；`No profiles` → Team ID 填错或漏 `-allowProvisioningUpdates`（工作流已带）；`bundle identifier is not available` → 1.3 的 App ID 没建好。
2. dry run 成功后，再跑一次 `dry_run = false`（或推 tag `v1.0.0` 触发）：会先 `altool --validate-app` 再 `altool --upload-app`，成功后 App Store Connect → **TestFlight** 下出现 build，状态「处理中」→ 十几分钟到一小时后变成「可测试」。
3. 构建号：`build_number` 留空时用 CI run number，天然唯一；要指定就填更大的整数。

> runner 备注：`macos-26` 早前出现过排队 15 分钟被自动取消的情况，重新 Run 即可；只有在它持续不可用时才把 `runner` 改成 `macos-15` 应急（能否上传以 Actions 日志里 `xcodebuild -version` 是否 26.x 为准）。

---

## 4. 提审：App Store Connect 逐屏填写

以下路径以 ASC 中文界面为准，括号里是英文名。文案整段从 `Docs/App-Store-Metadata.md` 复制。

### 4.1 App 信息（App Information）

| 栏目 | 答案 |
|---|---|
| 名称 | `MeowPlay: Cat Sounds` |
| 副标题 | `Play, watch, and connect` |
| 主要类别 | **Entertainment**；次要类别可留空 |
| 内容版权 | 选 **包含、展示或访问第三方内容（Yes, it contains, shows, or accesses third-party content）**，说明：第三方音频素材来自 Wikimedia Commons / Freesound，CC0 / Public Domain / CC BY 4.0，署名见 App 内 Settings › Sound credits 与官网 Support 页 |
| 年龄分级 | 点 **Set Age Rating / 编辑** → 新五级问卷，所有项（暴力、成人、赌博、恐怖、**位置共享、交友与婚恋** 等）均选 **无/否** → 预计 **4+**（以问卷结果为准） |

### 4.2 App 隐私（App Privacy）

- 问题「是否收集数据」→ 所有数据类型（联系信息、位置、用户内容、标识符、使用数据、诊断……）**全部不勾选** → 状态 **Data Not Collected（不收集数据）**。
- 说明口径：App 不发起网络请求、无第三方 SDK/统计、无账号；麦克风仅在用户点按录音时请求，音频只在本机处理、不上传，因此不属于数据收集。
- 不需要填隐私清单之外的追踪项（`PrivacyInfo.xcprivacy` 已声明 `NSPrivacyTracking=false`、不收集）。

### 4.3 定价与销售范围

- 价格：**Free（免费）**（无内购、无订阅）。
- 销售范围：**仅 United States**，其它国家/地区取消勾选（未上架地区不触发当地义务；欧盟要 DSA 商人身份，v1 不做）。

### 4.4 版本页面（1.0 Prepare for Submission）

| 栏目 | 填写 | 来源 |
|---|---|---|
| App 截图 | **6.9" 显示屏（iPhone 17 Pro Max / 16 Pro Max，1320×2868 PNG 或 JPG，3–7 张）**，按截图序列 7 张（第 1 张为目录+打赏卡，第 6 张为 Cat Translator 录音单元） | `Docs/App-Store-Metadata.md` › Screenshot sequence |
| 描述 | 整段复制 Description | 同上 |
| 关键词 | `cat sounds,meow,soundboard,kitten,cat play,pet journal,cat reaction,purr`（逗号分隔、无空格、总长 ≤100） | 同上 |
| 推广文本 | 整段复制 Promotional text（可随时改，无需重审） | 同上 |
| 支持 URL | `https://meowplay-official.pages.dev/support` | |
| 营销 URL | 留空或填 `https://meowplay-official.pages.dev/` | |
| 隐私政策 URL | `https://meowplay-official.pages.dev/privacy` | |
| 版权 | `2026 vista intelligence` | Runbook |
| 构建 | 选 TestFlight 里处理完成的 1.0.0 (build N) | 第 3 节 |
| 此版本的新增内容 | 可留空或写 `First release.` | |
| 登录信息 | **无需登录**（勾选「此 App 不需要登录」） | |
| 联系人信息 | 你的姓名、可接听电话的手机号、接收审核邮件的邮箱（用 `licong28@hotmail.com` 或你常用邮箱；务必能收信、能接电话） | |
| 备注（Review Notes） | 整段复制「Review notes」 | `Docs/App-Store-Metadata.md` |
| 附件 | 不需要（无测试账号、无内购） | |

> 截图尚未生成：必须从**提交的那次构建**截取，不能拿旧版或设计稿。最省事的做法是 build 上 TestFlight 后在真机/模拟器按 `Docs/App-Store-Metadata.md` 的 7 个画面截图；若要自动化，下一步可在 CI 加「模拟器截图」job（需要新增 UI 测试 target，本轮未做）。

### 4.5 出口合规

`project.yml` 已写 `ITSAppUsesNonExemptEncryption = NO`，上传后 TestFlight 的出口合规问题会自动豁免，无需每次手答。

---

## 5. 提交前最后核对（对应上架方案第七节，按 v1 全免费现状更新）

- [ ] `project.yml` 的 `DEVELOPMENT_TEAM` 不需要你手改：发布工作流在 CI 里注入（本地保持空串即可，避免免费 team 混入）。
- [ ] Secrets/Variables 四个名称拼写与第 2 节完全一致。
- [ ] ASC App 记录存在、Bundle ID = `com.meowplay.app`、SKU = `MEOWPLAY001`。
- [ ] Free Apps 协议 Accepted。
- [ ] App 隐私 = Data Not Collected；年龄分级问卷已完成；类别 Entertainment；销售范围仅美国；价格免费。
- [ ] 截图 6.9" 已上传、来自本次 build、不含付费墙/价格/订阅字样（全免费模式下 App 内不存在这些）。
- [ ] 描述、关键词、推广文本、审核备注已粘贴；审核备注里写明：无账号、无内购、无订阅、仅麦克风权限且录音不上传、Cat Translator 仅供娱乐。
- [ ] 构建已选中；备注写明「v1 仅美区」。
- [ ] 提交方式：**手动发布**（过审后自己点发布，可控上线日）。

---

## 6. 需要你回给我的信息（拿到账号后）

1. **Team ID**（已存 GitHub Variable 的话告诉我「已填」即可，不用发值）。
2. **Key ID / Issuer ID / `.p8`**：直接填进 GitHub Secrets，**不要发到聊天或文档里**；填完告诉我「Secrets 已配」。
3. dry run 或正式 run 的结果（链接或截图），我看日志定位问题。
4. 截图：等 build 上 TestFlight 后，我再给你 7 张图的逐屏截取步骤（或先做 CI 自动截图）。

账号一到位，按第 3 节分别跑一次 `dry_run = true` 和 `dry_run = false`，TestFlight 出现构建后即可按第 4 节填表、提交审核。
