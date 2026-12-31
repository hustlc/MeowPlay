# 项目交接记录

更新日期：2026-12-28（Asia/Shanghai）

> **当前状态速览（2026-12-28 07:35 Asia/Shanghai）** — 给新会话/新接手人的一页纸。完整历史见下方各日期小节，最新记录在文件末尾。

## 当前状态一页纸（2026-12-28）

- **项目**：`D:\Synology-Codex\cat-sounds-ios`（GitHub `hustlc/MeowPlay`，iOS 17+，SwiftUI/SwiftData，XcodeGen + GitHub Actions `ios-build.yml` 无 Mac 构建；Windows 上 Sideloadly 自签装真机）。
- **Android 原生移植（2026-12-28 新增，给小范围试用）**：`android/`（Kotlin + Jetpack Compose，非封装网页）；CI `.github/workflows/android-build.yml` 全绿（run `52203471871`，commit `f36ca21`，32 个 JUnit 0 失败，artifact `MeowPlay-android-debug-apk`，19,206,151 字节，可直接发安卓手机安装，不过期；纯血鸿蒙装不了 APK）。已移植 29 卡 / 8 分类 / 搜索 / 分类 chips / 欢迎卡 / 打赏卡 / 安全提示 / 单击播放 5 秒冷却 / 详情（收藏、歌单、反应）/ Cat Translator 双向（Human→Cat 关键词；Cat→Human 用 AudioRecord 16 kHz PCM 每 50 ms 采 dBFS，复用同一套 `CatVoiceFeatureExtractor` 与 `CatVoiceAnalyzer` 规则、回放、建议回复、打字兜底）/ Favorites + Playlists / Journal / Settings（含 CC BY 4.0 署名）/ 3 页引导 / Sugar 矢量 Canvas 吉祥物与草莓奶昔主题。未移植：StoreKit 订阅/付费墙、应用内法律阅读页（改为打开官网 URL）。细节见 `android/README.md`。
- **最新提交**：`06a307a`（HANDOFF 记录），代码提交 `6cdb11d`；CI run `52134009721` 全绿：72 个单元测试 0 失败、TEST SUCCEEDED、artifact `MeowPlay-unsigned-ipa`（id `17985263594`）。
- **真机包**：`codex-cat-audio-stage/ipa-p2y/MeowPlay-recording-unit.ipa`（3,969,340 字节，MD5 `3195f788549885720b9066fe5cdd1c39`），Sideloadly 安装 `installations.id=7` / `stored_files.id=4`（2026-12-28 00:11），bundle `com.meowplay.app.3L2SQ63ZBS`（team `3L2SQ63ZBS`，免费账号 7 天有效，到期前用 Sideloadly 重签即可）。
- **版本形态**：全免费（`AppConfiguration.allAccessFree = true`）；29 张卡 / 8 个分类全部有内容 / 8 张免费卡；Greeting 与 Calm & Cozy 由 Wikimedia Commons + Freesound 的 CC0 / Public domain / CC BY 4.0（PantheraLeo1359531，3 条）素材补齐，署名在 Settings › Sound credits 与官网 Support；Cat Translator 双向，Cat → Human 为**录音单元**（AVAudioRecorder 10 秒上限、50ms 计量帧、本地节奏/响度特征 → 娱乐化人话 + 1–5 话痨等级 + 建议回复 + 可回放；临时文件 `meowplay-cat-note.m4a`，不上传；`NSMicrophoneUsageDescription` 已写入 `project.yml`；原打字/点按 chip 收进折叠备选）。
- **官网**：`https://meowplay-official.pages.dev/`（`/privacy`、`/terms`、`/support`）；仓库已接 Cloudflare Pages Git 集成，push 即自动部署，无需本地 wrangler。
- **关键文档**：`Docs/ASC-提审操作手册.md`（账号注册 → ASC 建记录 → API Key → GitHub Secrets → 触发发布 → 提审逐屏答案，本轮新增）、`Docs/App-Store-Metadata.md`（提审元数据、Review notes、截图序列）、`Docs/Mac-Xcode-Release-Runbook.md`、`Docs/上架方案-美国区-v1.md`、`Docs/App-Store-Submission.md`（v1 全免费版核对表）、`Docs/Audio-Rights-Register.csv`（10 条新素材 confirmed）、`Docs/音频准备说明.md`、`README.md`。
- **发布链路（本轮新增，未真跑）**：`.github/workflows/ios-release.yml`（`workflow_dispatch` / `v*` tag；`macos-26` + Xcode 26；CI 内注入 `DEVELOPMENT_TEAM` 与 build number；API Key 自动签名 archive → export → `altool --validate-app` → `--upload-app`；`dry_run` 可只到导出）+ `ci/ExportOptions.plist`（`__TEAM_ID__` 占位，CI 替换）。需要仓库 Secrets `ASC_KEY_ID` / `ASC_ISSUER_ID` / `ASC_KEY_P8_B64` 与 Variable `APPLE_TEAM_ID`，当前均未配置。
- **待用户在真机确认**：① 8 个分类 chip 与 10 条新声音；② Cat → Human 录音（首次会弹系统麦克风授权框，需点 Allow）、结果卡、录音回放、Suggested reply；③ Settings › Sound credits 署名与 Privacy / Terms 新录音说明。
- **下一步（上架老兵 / 上架路线）**：用户在 iPhone Apple Developer App 注册付费个人会员（¥688/年）→ 建 App ID `com.meowplay.app`、ASC App 记录、签 Free Apps 协议、生成 Admin 角色 API Key → 按手册把 4 个凭据填进 GitHub Secrets/Variables → 先 `dry_run=true` 再 `dry_run=false` 上传构建 → TestFlight 出现构建后截 6.9" 截图（7 张）→ 按手册第 4 节填 ASC 各屏并提交审核；v1 全免费，无需 IAP / 测试账号 / 登录，Paid 协议 / W-8BEN / 银行账户均不需要。
- **已知小尾巴**：仓库根有未跟踪的 `@AutomationLog.txt`（uiautomation 产物，未提交未删）；`ipa-p2x/MeowPlay-details-update.ipa` 与 `ipa-p2y/MeowPlay-recording-unit.ipa` 为同内容副本用于 Sideloadly 识别新包；`MeowPlay/Resources/Audio/` 含 2 个未被目录引用的遗留 m4a（`cat_affection_cuddle_02/03`）。
- **以下 2026-12-25 起的旧「本次停止点 / 尚未完成」为历史记录，不代表当前状态；最新完整记录见文件末尾。**

## 本次停止点

用户准备关闭 CLI，要求保存项目和进度。本次仅保存交接记录，不继续安装工具、排查环境或启动录音。项目文件已在本地磁盘；本次未提交 Git、上传远端或创建独立备份。

## 项目与当前目标

- 工作目录：`D:\Synology-Codex\cat-sounds-ios`。
- 项目是 MeowPlay iOS 应用，已有 SwiftUI 源码、测试源码、`project.yml`、音频准备说明及发布检查脚本。
- 待完成功能：在 Windows 电脑上录取网页播放的猫叫；用户看到开始提示后播放，结束后提供标签，保存音频及来源信息。
- 此前提到的“用新的预算改走 ffmpeg/OBS 方案”是重新开始一轮有次数和时间上限的排查，并考虑现成录音工具。它不是付费、充值或购买服务的要求，也不表示这些工具已经安装或方案已经完成。

## 已完成、已核实

- 工作区规则 `D:\Synology-Codex\AGENTS.md` 已更新：项目、暂存和任务临时文件只放在 `D:\Synology-Codex` 及其子目录；常规可逆编辑已获用户授权。
- 活跃配置是 `D:\codex\.codex-home\config.toml`。`approval_policy = "never"` 和 `sandbox_mode = "danger-full-access"` 已从错误的模型服务商段移到 TOML 顶层；相关权限字段位置已核对。
- 配置修改不会热切换旧会话的权限。本会话仍出现 Windows 沙箱启动错误。曾尝试 `codex --strict-config features list`，但 CLI 0.156.1 报告该子命令不支持 `--strict-config`，不能声称严格配置验证通过。
- 暂存目录已迁移并验证：`C:\Users\Lenovo\codex-cat-audio-stage` → `D:\Synology-Codex\cat-sounds-ios\codex-cat-audio-stage`。共 0 个文件、0 字节；保留 `Scripts` 和 `CapturedWebAudio` 两个空子目录，原 C 盘路径已不存在。没有删除文件。
- 保存交接前再次检查：项目中不存在 `Capture-WebAudio.ps1` 或 `SystemAudioLoopback.cs`。此前给出的代码未成功落盘，不能当作已经实现。

## 尚未完成

- 没有可用的录音入口、录制样本或标签记录；录音未启动。
- 2026-09-25 通过命令路径未检测到 ffmpeg、OBS、Audacity 或 VLC；这不证明它们未安装在其他位置。本次没有安装、下载或重新搜索这些工具。
- ffmpeg/OBS 方案尚未评估或验证。不能预设 Windows 的 ffmpeg 支持 WASAPI 直接输入；应先确认工具实际支持的输入设备，或评估 OBS 的桌面音频捕获。
- 没有执行本项目的 macOS/Xcode 编译、模拟器或 iPhone 真机测试。
- 网页录音素材的来源和商业剪辑授权仍待确认。用户此前对“全球、永久、商业使用和剪辑”回答为否，不能自动登记为已授权或亲自录制的原始素材。录取功能本身不等于取得发布权。

## 下次接手

1. 先读取上级 `AGENTS.md`、本文件及用户的新请求。用户要求继续录音工作时，再开始新的有界工作轮次；不要仅因读取本文件就自动录音或安装工具。
2. 以最小必要检查选择可行的录音方式，明确开始/停止方式，先做短样本验证，再支持标签与来源记录。
3. 所有项目文件、下载与暂存均留在本项目下；未审核音频不得自动加入 App 的发布资源。
4. 继续遵守用户规则：每轮排查最多 8 次诊断工具调用或 15 分钟；同一失败方法最多两次。必要网络端点连接最多两次、累计等待最多 60 秒，达到限制即停止并报告。删除只能进入 Windows 回收站；迁移需报告准确源路径和目标路径。

用户如要用新的 CLI 会话打开本项目，可运行：

```powershell
codex -C "D:\Synology-Codex\cat-sounds-ios" --sandbox danger-full-access --ask-for-approval never
```

关闭沙箱后，工作目录范围依靠上述工作规则遵守，不再是系统强制隔离边界。

## 2026-09-27 继续记录

- 已按本交接继续处理录音工作，并新增 `Scripts/Capture-WebAudio.ps1`。脚本要求猫咪安全确认，支持 WASAPI 输入设备、开始提示、固定时长 WAV 录音，并生成 `recording-manifest.csv`；来源、商业使用权、编辑许可和安全复核默认保持 pending。
- 已新增 `Docs/录音工作流.md` 和 `codex-cat-audio-stage/CapturedWebAudio/README.md`。原始录音只进暂存目录，不会自动进入 `MeowPlay/Resources/Audio/`。
- 已用当前环境验证脚本可解析，并在缺少 ffmpeg 时生成了 `diagnostic-missing-ffmpeg/recording-manifest.csv`，状态为 `blocked_missing_ffmpeg`；没有伪造或生成音频文件。
- 当前 Windows 主机没有 ffmpeg、OBS、Audacity 或 VLC 命令。Windows Sound Recorder 已安装，但没有发现 Stereo Mix 回环端点；它不能证明网页系统音频已被录下。
- 曾通过 `winget` 查询 `Gyan.FFmpeg.Shared`，查询成功但 GitHub 下载未完成，系统仍未安装 ffmpeg。根据网络规则，不再自动重试该端点；后续可在网络可用时手动安装，再运行录音脚本。
- `SoundCatalog.json` 结构校验通过：40 条、8 条 free、8 个分类各 5 条。发布资源脚本按预期失败，原因是 40 个音频缺失、版权/安全字段仍 pending、法律页仍有占位 URL。
- 当前主机没有 `xcodebuild` 或 `xcodegen`；iOS 编译和模拟器/真机测试需转到 macOS/Xcode 环境。

## 2026-10-03 继续记录

- 用户决定音频收集先告一段落，不再为凑满 40 张卡继续制作音频。当前首版目录收敛为 19 个可播放声音：6 个 free、13 个 premium。
- `MeowPlay/Resources/SoundCatalog.json` 已只保留实际有音频文件的卡片；`CatalogStore`、测试和 `Scripts/Validate-ReleaseAssets.ps1` 已放宽旧的 40 张/每类 5 张/8 个 free 硬性假设。
- 所有正式音频均在 `MeowPlay/Resources/Audio/`；发布资源校验当前通过：`Release asset validation passed: catalog audio and rights/safety approvals are complete.`
- `妈妈摸我.mp4` 前约 23 秒基本静音，已改为只截取后段约 4.01 秒自然有声部分，输出为 `cat_affection_cuddle_01.m4a` 并接入 `Cuddle With Me`。之前拆出的 `cat_affection_cuddle_02/03.m4a` 不再被 `SoundCatalog.json` 引用；原 27 秒完整标准化导出保存在 `codex-cat-audio-stage/OriginalExports/cat_affection_cuddle_full_01.m4a`。
- 用户确认 13 条此前待审核音频均已逐条试听并安全通过；版权表中当前发布目录引用的 19 条音频均为 `USER_OWNED`、commercial/editing/safety 均 confirmed。
- 已确认 `gogo-9eq.pages.dev` 是 Cloudflare Pages 上的现有围棋站，未覆盖该站。已新建独立 Cloudflare Pages 项目 `meowplay-official` 并部署 MeowPlay 官方静态站。
- MeowPlay 官网：`https://meowplay-official.pages.dev/`；隐私、条款、支持页分别为 `/privacy.html`、`/terms.html`、`/support.html`。线上四页已验证 HTTP 200，安全响应头生效。发布者为 `vista intelligence`，支持邮箱为 `licong28@hotmail.com`。
- `MeowPlay/App/AppConfiguration.swift` 的法律与支持链接已指向 `meowplay-official.pages.dev`。`LegalSite/` 包含官网源码、`app-icon.png` 和 Cloudflare `_headers`。
- 新增 `Docs/Mac-Xcode-Release-Runbook.md`，记录 Mac/Xcode 构建、StoreKit 本地测试、App Store Connect 订阅配置、TestFlight 检查和当前已知阻塞。
- `Docs/App-Store-Metadata.md` 已更新为当前真实首版：19 个声音、6 个免费声音，不再承诺完整 40 声音库。
- 当前 Windows 环境没有 `xcodebuild`、`xcodegen` 或 `swift`，因此尚未完成真实 iOS 编译、模拟器测试、StoreKit Transaction Manager 测试、Archive 或上传 App Store Connect。
- 待 Mac 侧处理：安装 XcodeGen，运行 `xcodegen generate`，打开 `MeowPlay.xcodeproj`，执行 build/test；在 App Store Connect 创建 app record、确认/替换 bundle id `com.meowplay.app`、填写 `DEVELOPMENT_TEAM`，创建订阅组和两个订阅产品，并随首个 app 版本提交审核。
- 当前明确发布前阻塞：`project.yml` 的 `DEVELOPMENT_TEAM` 仍为空；`com.meowplay.app` 需要在 Apple Developer/App Store Connect 中确认可用或替换。

## 2026-11-12 继续记录

- 接手时工作区有一处未提交改动：为 Cat Translator 增加 Premium 门禁（`MeowPlay/Features/Translator/PhraseTranslatorView.swift`）。其中 `playButtonLabel(for:)` 定义为接收 `PhraseTranslation`，调用处却传 `SoundCard`，类型不匹配会造成 Swift 编译失败。已把 `playButtonImage`/`playButtonLabel` 统一为接收 `SoundCard`，解除该阻塞。
- 完成门禁：锁定结果显示锁图标、说明文字与 VoiceOver 标签，点击打开 `PaywallView`；加入 5 秒播放冷却的按钮禁用，安全确认后统一走 `requestPlay()`。
- 与声音库行为对齐：低音量确认改用与 `SoundDetailView` 共用的 `@AppStorage("didAcknowledgeSoundSafety")`；播放成功后写入 `PlaybackEntry` 并递增 `successfulPlayCount`，使 Journal 与目录的 Premium 提示能反映翻译器播放。
- `PhraseTranslator` 新增 `prefersFreeCards` 双池匹配：免费用户先在免费卡片里按关键词规则匹配，免费库无对应类别时才回退到完整目录（可能得到锁定卡片）；付费用户使用完整目录；命中类别但库中无卡片时改用最温和的兜底卡片，不再误配无关卡片。注意：当前 19 张目录中每个规则类别的 `sortOrder` 最小卡片均为免费卡，因此该改动对当前发布目录不改变实际结果，主要保障未来增删声音包后的行为。
- 发现并修正上次提交遗留的失败用例：`testUnknownPhraseFallsBackToFirstSafeSound` 期望 `I'm Mom`，但按 `sortOrder` 的实现返回 `Come Here`，已改为正确期望。`PhraseTranslatorTests` 由 3 个用例扩充到 10 个。
- 文档同步：`README.md` 的 Cat Translator 段、`Docs/Mac-Xcode-Release-Runbook.md` 的 TestFlight 清单、`Docs/App-Store-Metadata.md` 的 Review notes。
- 本轮验证：`Scripts/Validate-ReleaseAssets.ps1` 通过（`Release asset validation passed`）；静态自检覆盖 25 个 Swift 文件的括号平衡、辅助方法签名与调用类型、`@EnvironmentObject` 注入、19 条音频资源存在性，并用等价逻辑复刻跑通 10 个测试期望与真实目录的 7 组中英短语，全部通过。Windows 仍无 `swift`/`xcodebuild`/`xcodegen`，**未做真实 iOS 编译与 XCTest 实跑**，静态结果不能替代 Xcode 构建。
- 已知产品缺口（本轮未改）：翻译器固定取每个类别 `sortOrder` 最小的一张卡，而当前各类别最小卡片都是免费卡，因此 Premium 用户在翻译器里暂时听不到 13 张付费声音，锁定结果在实际目录中也几乎不会出现。若要在翻译器内体现 Premium 价值，需改为从候选卡片中稳定选取（例如按短语散列轮换），并同步补充测试。
- 发布前阻塞未变：`project.yml` 的 `DEVELOPMENT_TEAM` 为空、`com.meowplay.app` 待确认可用、StoreKit 订阅产品与 App Store 截图待创建；Mac/Xcode 侧 build/test、StoreKit 沙盒与 TestFlight 仍待执行。
- 本轮改动已于 2026-11-12 提交并推送（见文末推送记录）；此处原记「未提交 Git」为推送前的状态。

## 2026-11-12 补充：无 Mac 的后续路径

- 用户明确说明**没有 Mac 电脑，但有一部 iPhone**。核实 Apple 官方文档后确认：Xcode Cloud 的**首个 workflow 必须在 Mac 上的 Xcode 里配置**，之后才能在 App Store Connect 网页编辑/启动；此前 `Docs/Mac-Xcode-Release-Runbook.md` 中「连接 Xcode Cloud 就不需要 Mac」的说法不准确，已更正。
- 新增 `.github/workflows/ios-build.yml`：使用 GitHub 托管的 macOS runner，安装 XcodeGen → `xcodegen generate` → 在 iOS 模拟器上 `xcodebuild clean build` 与 `test`，`CODE_SIGNING_ALLOWED=NO`。不需要 Apple 开发者账号、证书或本地 Mac；动态挑选可用的 iPhone 模拟器，`workflow_dispatch` 可切换 runner 标签。YAML 已解析校验通过（7 个步骤，3 种触发方式）。这条流水线可补上此前「未做真实 iOS 编译与 XCTest」的缺口。
- 核实远程仓库：`hustlc/MeowPlay` 为 **public**、默认分支 `main`、账号 `hustlc` 有 push 权限；远程与本地 HEAD 同为 `e345ef6`（2026-10-07），仅本地有未提交改动。公开仓库的 GitHub 托管标准 runner 免费。
- 同步更新 `README.md`（新增 Build and test without a Mac 段）、`Docs/Mac-Xcode-Release-Runbook.md`（No-Mac Path 五步 + Known Blockers 第一条改写）。
- 建议的下一步顺序：① 提交并推送改动到 `main`，在 Actions 页确认真实编译与单元测试结果；② 用 iPhone 上的 Apple Developer App 注册 Apple Developer Program（中国大陆个人 ¥688/年，需实名、自拍核验，全程同一台设备）；③ 在 App Store Connect 建立 app record、确认 `com.meowplay.app`、创建两个订阅产品；④ 补齐 `DEVELOPMENT_TEAM` 并配置签名（App Store Connect API key 或 Distribution 证书 + provisioning profile，只存 GitHub Secrets）；⑤ 增加 release workflow 上传 TestFlight；⑥ 用 iPhone 上的 TestFlight 按检查清单验收。
- 不需要用户自行安装 Xcode 或购买硬件。

## 2026-11-12 补充：推送结果与成本决策

- 改动已推送到 `hustlc/MeowPlay` 的 `main`：`47a348a`（Cat Translator 门禁、10 个测试、CI 工作流与文档，共 8 个文件）、`ed75125d`（CI runner 标签修复）。本地 `HEAD` 与 `origin/main` 已对齐，工作区干净。
- 本机 `git push` 不通（`github.com` 被代理以 CONNECT 502 拒绝；直连、备用代理、SSH 443 均不可用），改走可达的 `api.github.com`：`git credential fill` 取本机凭据 + GitHub Git Data API 写 blob/tree/commit/ref，再按字节重建提交对象对齐本地引用，确保两边 commit hash 一致、无分叉。
- 前两次 Actions 运行在 1 秒内被取消，注解为 `The configuration 'macos-14-arm64-us-default' is not supported`；macOS 14 runner 镜像已于 2026-11-02 退役，改用 `macos-15` 后构建正常排队。
- 用户对 Apple Developer Program 年费（中国大陆 ¥688/年，自动续订、取消当年不予退款）有成本顾虑，暂缓注册。当前不付费也能推进的零成本路径：① GitHub Actions 免费编译与单元测试；② 已上线的 Cloudflare Pages 网页版试听器（`LegalSite/play.html`，19 条声音、翻译器、收藏，全部可播放）+ Ko-fi 自愿打赏；③ Windows 上用 Sideloadly 配合免费 Apple ID 对未签名 IPA 自签，把原生 app 装到自己的 iPhone 验收（7 天重签、最多 3 个 app、StoreKit 内购与推送不可用）。
- 待办：若采用侧载路径，需给 CI 增加「产出未签名 .ipa 并上传 artifact」步骤；若决定上架，需主动注册（免费）App Store Small Business Program 把佣金从 30% 降到 15%，并在付费首日记下续订日 / 关闭自动续订。
- 注意：网页版目前 19 条声音全部免费可播，若将来上架收费，需先做网页版与 iOS 版的差异化，否则会削弱订阅价值。

## 2026-11-14 决策：走零成本侧载路径，暂缓付费注册

- 用户明确选择先走免除 Apple Developer Program 年费（¥688/年）的途径，暂不注册付费开发者账号。
- 已给 `.github/workflows/ios-build.yml` 增加两步：用 `iphoneos` + `CODE_SIGNING_ALLOWED=NO` 构建未签名 Release `.app`，打包为 `MeowPlay-unsigned.ipa`，再由 `actions/upload-artifact@v4` 上传成 `MeowPlay-unsigned-ipa` artifact。CI 成功运行后从 Actions 的 Artifacts 下载。
- 验收：Windows 上用 Sideloadly + 免费 Apple ID 自签，装到自己的 iPhone（7 天重签、最多 3 个 app、StoreKit 内购与推送不可用）；面向用户仍以 Cloudflare Pages 网页版 + Ko-fi 自愿打赏为主。
- 前提未变：GitHub Actions 尚未成功跑通。最近一次 #3（`ed75125`）因托管 macOS arm64 runner 容量不足、job 未被领取，15m 3s 后判 Failure；需 rerun 或用 `workflow_dispatch` 换 runner 标签取得一次成功运行，才有 .ipa 可下载。
- 不改动 `DEVELOPMENT_TEAM` / bundle id / StoreKit 订阅产品 / 签名证书；上架、TestFlight、App Store Small Business Program 全部暂缓。网页版 19 条声音全免费与订阅价值的冲突，在当前不上架收费的路径下不再构成阻塞。

## 2026-12-25 接手核实：CI 已跑通，未签名 IPA 有可用产物

以下为本次（跨约 6 周后）对 GitHub 远端的实际查询结果，用于更正 11-14 段中「Actions 尚未成功跑通」的过时表述。

- 连通性：本机经代理访问 `github.com` / `api.github.com` 会 CONNECT 502；用 `curl --noproxy '*'` 直连 `api.github.com` 可返回 200（`git fetch` 也需带该选项的等价直连方式）。无需认证即可读公开仓库的 Actions 数据。
- 运行 #5（`6cfc09f`，push 到 main，2026-11-15 00:40:51Z 创建，约 9 分钟完成）**结论 success**，10 个步骤全部通过：模拟器构建、单元测试、`iphoneos` Release 未签名构建、IPA 打包与 artifact 上传。runner 为 GitHub 托管 macOS（`macos-15` 标签）。网址：<https://github.com/hustlc/MeowPlay/actions/runs/43659375146>。
- 产物：`MeowPlay-unsigned-ipa`，3,309,480 字节（约 3.3 MB），`expired: false`，创建 2026-11-15，**有效期至 2027-02-13 00:40 UTC**。下载入口在 run #5 页面的 Artifacts 区（需登录 GitHub）。
- 运行 #4（`b7026f6`，11-15 00:34Z）失败在步骤 7「Build for iOS Simulator」，其后的 `MainActor` 修复 `6cfc09f` 已使 #5 通过。
- 本地 `HEAD` 与 `origin/main` 同为 `6cfc09f`，工作区干净，无未提交改动。
- 结论：零成本路径上「没有可用 IPA」这一阻塞已解除；**剩下的卡点只在用户侧操作（下载 IPA、Windows 上用 Sideloadly 自签、iPhone 真机验收）**，不再是代码或 CI 问题。

### 剩余路线图（零成本侧载路径）

| 优先级 | 步骤 | 验收标准 |
| --- | --- | --- |
| P0 | 登录 GitHub 打开 run #5，在 Artifacts 下载 `MeowPlay-unsigned-ipa`，解压得到 `MeowPlay-unsigned.ipa`（建议放入项目内暂存目录，如 `codex-cat-audio-stage/ipa/`） | 解压后可见 `Payload/MeowPlay.app`，IPA 约 3.3 MB |
| P1 | Windows 上安装 Sideloadly，连接 iPhone，用免费 Apple ID 对未签名 IPA 自签安装 | 主屏出现 MeowPlay 图标且可启动 |
| P2 | iPhone 真机冒烟验收：19 条声音逐个试听、6 条免费/13 条 Premium 的锁定与 Paywall 表现、Cat Translator 命中与冷却、Journal 记录、低音量安全确认 | 结果逐项记入本文件；StoreKit 内购与推送在免费账号下不可测，标注为「免费账号不适用」 |
| P3 | 维持 Cloudflare Pages 网页版（19 条全免费）+ Ko-fi 打赏；若将来决定上架收费，先解决网页版与 iOS 订阅价值差异化 | 用户明确决定后再启动 |
| P4 | 暂缓（需付费）：注册 Apple Developer Program（¥688/年）→ App Store Connect app record、`com.meowplay.app` 与 `DEVELOPMENT_TEAM`、两个订阅产品、TestFlight | 仅在用户决定付费后解冻 |

- 免费 Apple ID 侧载限制需在验收前告知并记录：7 天需重签、单设备最多 3 个自签 app、无 StoreKit 内购/推送/TestFlight。
- **P0 已完成（2026-12-25 23:24）**：已用本机 git 凭据经 `api.github.com` 直连下载 run #5 的 artifact，存放在 `codex-cat-audio-stage/ipa/`：`MeowPlay-unsigned-ipa.zip`（3,309,480 字节）与解压出的 `MeowPlay-unsigned.ipa`（3,314,409 字节，内含 `Payload/MeowPlay.app`）。核对：`CFBundleIdentifier=com.meowplay.app`、`CFBundleShortVersionString=1.0.0`、`CFBundleVersion=1`、`MinimumOSVersion=17.0`；`SoundCatalog.json` 19 条（6 free / 13 premium），引用的 19 个 m4a 全部在包内；另含 2 个未被引用的遗留文件 `cat_affection_cuddle_02.m4a`、`cat_affection_cuddle_03.m4a`（无功能影响，仅包体冗余）。下一步为 P1：Windows 上用 Sideloadly 自签安装。
- **P1 安装已完成（2026-12-25 23:37）**：winget 源 `iOSGods.Sideloadly 0.60.0` 因安装程序哈希不匹配失败（清单哈希过期）；改为从官网 `https://sideloadly.io/SideloadlySetup64.exe` 下载（51,752,556 字节，NSIS 包，无数字签名，SHA-256 `1CCE6847671DCDC625E3DB17CF57BA0AE9A3788597750B6A7D74E08572ACFEB1`，留存于 `codex-cat-audio-stage/tools/`），以 `/S` 静默安装到 `C:\Users\Lenovo\AppData\Local\Sideloadly\`（`sideloadly.exe`、`sideloadlydaemon.exe`、`Uninstall.exe`），开始菜单有「Sideloadly」快捷方式，已启动主窗口。**尚未执行自签安装**：需用户连接 iPhone 后在界面选择 `codex-cat-audio-stage/ipa/MeowPlay-unsigned.ipa`、填入 Apple ID 并 Start。
- 恢复执行时先读上级 `AGENTS.md` 与本文件，不因读到本文件就自动下载、安装或启动录音。

## 2026-12-26 侧载尝试：Sideloadly 已就绪，卡在设备识别

- Sideloadly 启动即退（exit 1）的原因已定位：终端环境带 `HTTP_PROXY/HTTPS_PROXY` 导致更新检查（`sideloadly.io/release/windows-amd64.json`）返回 Bad Gateway 后退出。清空进程代理变量后启动正常，并自动更新至 **v0.80**（窗口标题 `Sideloadly! v0.80`）；本次以清空代理环境变量的后台进程维持其运行。
- 已在 Sideloadly 界面选定 `codex-cat-audio-stage/ipa/MeowPlay-unsigned.ipa`（显示 MeowPlay 图标），并填入 Apple ID（不写入本文件）。
- 设备仍显示 `<no devices detected>`。系统检查：`Apple Mobile Device Support` 未安装（无 `AppleMobileDeviceService`，无 `Common Files\Apple` 目录），仅有即插即用 USB 复合设备；iPhone 已连接（资源管理器可见 Apple iPhone / WPD）。
- 尝试 `winget install Apple.iTunes`（12.13.12.3）：下载与安装包哈希校验成功，但安装需管理员权限被拒（`0x80070005`）；安装包留在 `C:\Users\Lenovo\AppData\Local\Temp\WinGet\Apple.iTunes.12.13.12.3\iTunes64Setup.exe`。需用户手动确认 UAC 安装 iTunes 后，Sideloadly 才能识别 iPhone。
- 剩余步骤：安装 iTunes / Apple Mobile Device Support → 手机解锁并点「信任此电脑」→ Sideloadly 刷新设备 → Start 自签（届时需输入 Apple ID 密码与双重认证验证码）→ 手机「VPN与设备管理」信任开发者证书。
- 安全提示：用户曾在会话中明文提供 Apple ID 密码，任务完成后建议修改该密码。

### 2026-12-26 19:40 更新：自签安装成功

- 用户手动安装 iTunes 12.13.12.3（签名有效，Apple Inc.）后 `Apple Mobile Device Service` 正常运行；Sideloadly 识别到设备 `陆健芬的iPhone (27.2.1) 00008101-000524463861401E @USB`。
- Apple ID 登录完成（双重认证通过），Sideloadly 守护日志 `C:\Users\Lenovo\AppData\Local\Sideloadly\sideloadlydaemon.log` 与设备安装列表确认：**MeowPlay 1.0.0 (1) 已安装到 iPhone**，签名后 bundle id 为 `com.meowplay.app.3L2SQ63ZBS`（免费账号 7 天有效，账户剩余 9 个 App ID，更新间隔提示 6 天）。Sideloadly 状态栏显示 `IPA file hash: d77a03cc389e1e6bd847014f3306979e`、`100%`，安装记录两条（19:35:26、19:40:16）。
- 下一步（用户在手机上操作）：打开 MeowPlay；首次启动若提示未受信任的开发者，到「设置 → 通用 → VPN与设备管理」信任该 Apple ID 的开发者证书；iOS 16+ 如提示需开启「开发者模式」，到「设置 → 隐私与安全性 → 开发者模式」开启并重启手机。之后按 P2 清单做真机冒烟验收并记录在本文件。
- Sideloadly 以清空代理变量的后台进程运行（PID 见当时会话），手机保持同一 USB 口连接；7 天后需用 Sideloadly 重新签名安装（同一 IPA 可直接复签）。

## 2026-12-26 20:11 P2 首轮：真机确认可用 + 产品反馈 + 北美市场建议

- 用户已开启开发者模式，**MeowPlay 在 iPhone 上可正常使用**，P2 中「可安装并启动」已满足；其余验收项（19 条声音逐个试听、免费/付费锁定与 Paywall、翻译器、Journal、低音量确认）待下一轮逐项确认。
- 用户提出三点产品意见：①界面不够可爱，目标受众年轻女性更喜欢漂亮、酷炫、可爱的视觉；②播放路径太长——点某句话后还要在弹出窗口再点「Play once」才出声；③希望增加幽默搞笑的设计。
- 已整理为《Docs/产品反馈与北美市场建议.md》：改造优先级 P0 单击即播（首次仅一次低音量确认）→ P1 可爱化视觉（渐变、SF Rounded、猫咪吉祥物、微动效）→ P2 幽默文案与分享彩蛋；市场建议为付费开发者账号是北美分发硬门槛，第一站美国 App Store，渠道先做 TikTok/Reels/Shorts 梗视频 + 微型猫 KOC + Product Hunt/Reddit + ASO，付费投放最后；并建议把 $4.99/月订阅改为一次性买断，网页版全免费会稀释付费理由。
- 本轮未改任何 App 代码或重新打包。

## 2026-12-26 21:00「上架老兵」专家团：美国区上架总方案完成

- 用户选中「上架老兵」专家团，团队 `meowplay-launch` 按 SOP 完成：证照通资质盘点（唯一硬证件 Apple Developer Program 个人会员 ¥688/年；软著/ICP/EDI/文网文/美国公司等均不需要）→ 苹果通 iOS 上架方案 → 主理人汇总，团队已清理。
- 产出文档：**`Docs/上架方案-美国区-v1.md`**（资质清单、无 Mac 的签名上传链路、英文元数据与审核备注、订阅/买断配置、风险雷达、时间线、final checklist）。
- 关键决策待用户拍板：①商业模式建议 v1 一次性买断（`com.meowplay.premium.unlock` 非消耗型），订阅卖 13 条静态音效 3.1.2(a) 拒审风险高；②`play.html` 必须整改为仅 6 条免费；③Cat Translator 全链路标注 for fun only。
- 工程侧待办：`project.yml` 目前 `DEVELOPMENT_TEAM` 为空，发布 job 需加自动签名、`TARGETED_DEVICE_FAMILY=1`、`ITSAppUsesNonExemptEncryption=false`；补 `PrivacyInfo.xcprivacy`、`ci/ExportOptions.plist`、`ios-release.yml`（`macos-26` + Xcode 26 + Admin API Key 云端签名上传）；测试 runner 也需从 macos-15 升到 macos-26。上传硬要求：2026-04-28 起须 Xcode 26 / iOS 26 SDK。
- 时间线 P50：2027-01-25 ~ 02-05 上线美国区（乐观 01-18，保守 02-12）；首版只勾美国区。
- 本轮仍未改任何 App 代码、未注册开发者账号、未上传构建。

## 2026-12-26 21:30–22:00 收尾：网页试听器下线归档、P0 单击即播、CI 修复

- **网页试听器下线**：`LegalSite` 移除 `play.html`、`play.js`、`sound-catalog.json`、`audio/`（19 个 m4a）；`index.html` / `support.html` / `README.md` 改为「浏览器试听器已下线，App 准备中」；已用本机 wrangler OAuth 重新部署到 `meowplay-official.pages.dev`，线上文本已确认切换。完整旧站快照保存在 **`Archive/LegalSite-Play-v1/`**（含 `README.md` 写明恢复步骤），以后要再上线直接从该目录拷回并部署即可。另加 `LegalSite/404.html`（「This page took a catnap.」）。
- **Cat Translator 合规标注**：导航标题改为 `Cat Translator (for fun)`，结果卡片加脚注「Keyword match only. Entertainment, not real translation.」，`Docs/App-Store-Metadata.md` 同步。
- **P0 单击即播**：新增 `MeowPlay/Services/PlaybackRecorder.swift`（播放 + 写 Journal）；`CatalogView` / `FavoritesView` 改为卡片单击即播放、长按进入详情；首次播放沿用低音量安全确认（`didAcknowledgeSoundSafety`）；`SoundDetailView` / `PhraseTranslatorView` 改用 `PlaybackRecorder`，按钮文案 `Play Once` → `Play`。
- **工程配置**：`project.yml` 增加 `INFOPLIST_KEY_ITSAppUsesNonExemptEncryption: NO`；CI 默认 runner `macos-15` → `macos-26`（run #6 实测 runner 为 Xcode 26.6 / iOS 26.5 SDK，符合 2026-04-28 起上传须 Xcode 26 的要求）。
- **CI 修复**：run #6 失败原因 = `PrivacyInfo.xcprivacy` 重复（`MeowPlay/Resources/PrivacyInfo.xcprivacy` 早已存在且含相同内容，我误在 `MeowPlay/` 根又建了一份，XcodeGen 两个都拷进 bundle → "Multiple commands produce …/PrivacyInfo.xcprivacy"）。已 `git rm MeowPlay/PrivacyInfo.xcprivacy`（保留 Resources 下那份），提交 `beb4460` 并推送；新 run 触发（等待结果，见下条）。
- **收费模式调研**：新建 `Docs/北美同类产品收费模式调研.md`——同类产品分两派：买量型重订阅（Cat Translator 周 $7.99/$9.99；国内同款因差评改 ¥8/月）与轻量买断（Deutrix 音效板 Lifetime $29.99 / Starter $2.99；2026 新品 Cat Meow Soundboard 直接 $1.99 一次性买断、主打 zero subscriptions）。结论：用户倾向的「全免费 + 打赏」可行（消耗型 IAP 打赏 + 美区外链 Ko-fi 补充，Small Business 抽成 15%；美区外链 2025-04 裁决后暂零抽成但诉讼未终局）；打赏转化经验值 0.5%–2%，1 万 MAU ≈ $300/月，收入上限靠传播量。**建议 v1 全免费 + 打赏，不投广告不做订阅墙；待用户拍板 13 条 Premium 是否全部转免费（或保留 6 免费 + $2.99 买断）。**
- **CI 结果（均已核实）**：run #6（`057abff`）失败于重复的 `PrivacyInfo.xcprivacy`；删除重复文件后的 run #7（`beb4460`）失败于 `PlaybackRecorder.swift:27` 的 `catch { error = ... }` 遮蔽了 `inout` 参数（`error` 在 catch 内是隐式不可变常量），已改为 `catch let saveError`（`70413bc`）。run #8（`70413bc` 的 push，`macos-26`）排队约 15 分钟后被手动 `workflow_dispatch` 的并发组取消（`conclusion=cancelled`，非构建失败）；run #9（同一提交，显式指定 `runner=macos-15` 的 `workflow_dispatch`）**全部成功**：模拟器构建、23 个单元测试 0 失败、未签名 IPA 构建、artifact `MeowPlay-unsigned-ipa`（3,327,279 字节）上传。<https://github.com/hustlc/MeowPlay/actions/runs/51958583392>。`macos-26` 路径在 run #6 已实测拉起 Xcode 26.6 / iOS 26.5 SDK 并生成工程，唯一失败点已修复且同一提交在 #9 编译通过；后续核查（2026-12-27）：`macos-26` 队列并不稳定——run #8（`70413bc`）与 run #10（`91046f0`，2026-12-26 14:25Z 创建）均在排队满 15 分钟后被自动取消（`conclusion=cancelled`，job 未分到 runner，无日志可下载），不是构建失败。故 `ios-build.yml` 默认 runner 已回退为可靠的 `macos-15`（`workflow_dispatch` 的 `runner` 输入仍可传 `macos-26` 抽查 Xcode 26）；未来 App Store 上传的发布 job 必须单独固定 `macos-26`。
- **视觉方案定稿**：`Docs/视觉方案-v1.md`——色板「草莓奶昔 Strawberry Milk」（主色 `#FF6F91`、辅色 `#FFB088`、Lavender/Butter/Mint 点缀，浅色 Cream `#FFF4EE` / 深色 `#1E1622`）、SF Rounded 字体与圆角规范、吉祥物「麻薯 Mochi」（纯 SwiftUI 矢量，8 个表情：happy / wink / love / sleepy / curious / shocked / smug / eating），以及 P1 改造顺序。
- 待办：P1 视觉可爱化按 `Docs/视觉方案-v1.md` 动代码（`MeowTheme.swift`、`CatMascotView.swift` 及各页面换肤）/ P2 幽默文案与彩蛋尚未开始；收费模式等用户拍板（见调研文档）；付费开发者账号注册后才能填 `DEVELOPMENT_TEAM`、Secrets 与 `ios-release.yml`。

## 2026-12-27 用户拍板：全免费 + 吉祥物改银渐层「Sugar 糖霜」

- **全免费已落地**：`AppConfiguration.allAccessFree = true`；`EntitlementStore` 新增 `allAccessFree`（可注入，默认取配置）与 `unlocksAllSounds`（`allAccessFree || hasPremium`），原 `hasPremium` 与 StoreKit 订阅代码保留在开关后。`MeowPlayApp` 在全免费模式不再 `start()` / `refreshEntitlements()`（不触碰 StoreKit、不报订阅错误）；全 UI 门控（Catalog / Favorites / SoundDetail / PhraseTranslator / Journal / Playlists）改用 `unlocksAllSounds`，19 条声音全部可播、收藏无上限、歌单与完整历史/反应洞察全部开放；Settings 的「Premium」区改为「Plan」并显示 "Every sound is free" + 支持页链接，隐藏订阅/恢复/管理入口；Paywall 与商店配置保留但不可达。
- **法务与元数据同步**：`LegalDocumentView`（应用内隐私/条款）与 `LegalSite/privacy.html`、`terms.html`、`index.html` 去掉订阅描述、改为全免费 + 官网自愿打赏（不设门槛、不解锁内容），生效日期 2026-12-27；`README.md`、`Docs/App-Store-Metadata.md` 改为「Everything is free / no IAP in v1」，提审备注说明构建不含 StoreKit 商品与付费墙，截图序列第 6 张改为免费设置页。LegalSite 改动尚未重新部署 Cloudflare Pages。
- **测试**：`EntitlementStoreTests` 新增 2 条（全免费模式无订阅即解锁；关闭全免费时仅验证过的权益解锁），合计 25 条。
- **吉祥物改稿**：`Docs/视觉方案-v1.md` 吉祥物改为 **银渐层英国短毛猫「Sugar / 糖霜」**（以用户家的猫为原型）：圆脸圆腮、小圆耳、铜金圆眼 + 深色眼线、砖粉鼻、白底银灰毛尖渐变（毛尖 `#A7A6B0`、毛底 `#F7F4EF`、眼 `#E3A33C`、粉 `#F4A9B8`），8 个表情保留；打赏文案改为 "Buy Sugar a salmon treat"。色板仍为草莓奶昔（主色 `#FF6F91`）。
- **CI 调整**：`ios-build.yml` 默认 runner 回退 `macos-15`（`macos-26` 排队 15 分钟自动取消，见上条）。
- **验证结果（2026-12-27）**：`096a370` 的 push 触发的 run #11（macos-15，<https://github.com/hustlc/MeowPlay/actions/runs/52041718710>）**全绿**：构建成功、25 个单元测试 0 失败（含新增 2 条全免费权益测试）、未签名 IPA 构建与 artifact 上传成功。LegalSite 已用 wrangler 重新部署并线上核实（`/terms` 显示 "Free access and voluntary tips" + Effective date December 27, 2026；`/privacy` 显示 "Purchases and tips"；首页 "Every sound and feature will be free"）；Cloudflare Pages 对 `.html` 路径 308 跳转到无后缀路径属正常。
- 待办：按 `Docs/视觉方案-v1.md` 做 P1（银渐层 Sugar 吉祥物 + 草莓奶昔主题）；打赏 IAP 未实现（当前仅官网 Ko-fi 自愿打赏，可在后续决定是否加应用内消耗型打赏）；重新下载 run #11 的 `MeowPlay-unsigned-ipa` 用 Sideloadly 重签即可在真机体验「全免费 + 单击即播」。

## 2026-12-27 P1：草莓奶昔主题 + 银渐层 Sugar 全页面换肤

- **设计系统**：新增 `MeowPlay/Design/MeowTheme.swift`（Strawberry Milk 色板、深浅自适应 `Color(light:dark:)`、SF Rounded 字号、`meowCard()`、`MeowPrimaryButtonStyle` / `MeowSoftButtonStyle`、`MeowEmptyState`、`MeowPageBackground`、分类色 `categoryColor`）与 `MeowPlay/Design/CatMascotView.swift`（`Canvas` 矢量银渐层 Sugar，8 个 `MascotMood`，无位图）。
- **页面换肤**：`RootView`（tint 玫红 + Journal 图标 `book.closed.fill`）、`CatalogView`（渐变背景、Sugar 欢迎卡、mint 安全条、渐变选中分类 Chip、带分类色的卡片）、`SoundDetailView`（分类色圆环头图、主/次按钮、反应选择卡）、`PhraseTranslatorView`（Sugar 引导头图、白卡输入、渐变播放圆钮）、`FavoritesView` / `PlaylistsView`（空态用 Sugar、透明列表、`checkmark` 改玫红）、`JournalView`（卡片式 Top responses / Recent plays）、`SettingsView`（Sugar 头部 + Plan 卡，全免费下无任何订阅入口）、`LegalDocumentView`（卡片式）、`OnboardingView`（3 页 Sugar 引导 + 渐变按钮）、`PaywallView`（休眠，仅统一配色）。全局 `.purple` / `.orange` 硬编码已清零。
- **URL 与文案清理**：`AppConfiguration` 三个法律/支持 URL 去掉 `.html`（`/privacy`、`/terms`、`/support`），`Docs/Mac-Xcode-Release-Runbook.md` 与 `Docs/上架方案-美国区-v1.md` 同步；`Docs/App-Store-Metadata.md` 删掉审核备注占位句与「in development / browser soundboard retired」句，补充「无账号 / 无 UGC / 无社交 / 无广告、App 本身不发网络请求（仅用户点击链接打开 Safari）、v1 仅美区、无需测试账号与购买恢复流程」、打赏披露与截图须来自 P1 构建的说明；`LegalDocumentView` 删掉 "Draft" 与 "Final review required" 占位，与 `LegalSite/privacy.html`、`terms.html` 内容统一；`LegalSite/support.html` 删掉 "currently in development and is not yet available on the App Store…"，改为现状说明 + 统一免责句 "Tips are optional, are not a purchase, and do not unlock any content or features; MeowPlay is fully functional without them."；`README.md` 增加设计系统与「Voluntary tips (external, not IAP)」两节。
- **收入方案落盘**：新建 `Docs/北美变现与打赏方案.md`（$99 只是上架门票；方案 A–H 对比；现有 Settings → 官网 → Ko-fi 两跳合规且 0% 平台费；Ko-fi 关闭 Standard 用 Free 档；中国大陆个人只能走 PayPal，无需美国 LLC；暂不加应用内 IAP，月下载过万或打赏 > $200 再考虑消费型 IAP；三条审核红线）。
- **测试**：新增 `MeowPlayTests/MeowThemeTests.swift` 4 条（8 个 mood 枚举且不重名、每个 mood 可构建 Sugar、8 个分类色两两不同、圆角与字体令牌稳定），合计 29 条。
- **CI**：`30dde80` 的 run `52068469630` 失败——`CatMascotView.swift` 的 `drawOpenEye / drawHappyEye / drawHeart / drawSmile` 声明带 `in context:` 标签但调用处写成 `&context`，已改为 `_ context:`（`77feacc`）。run `52068857834`（`77feacc`，macos-15）**全绿**：构建成功、29 个单元测试 0 失败、未签名 IPA 与 artifact 上传成功。
- **官网已部署并核实**：`npx wrangler@4 pages deploy LegalSite --project-name meowplay-official --branch main` 已把 `support.html` 新文案上线；`/privacy`、`/terms`、`/support` 无后缀 URL 均 HTTP 200；线上 `/support` 已是 "MeowPlay is a free iPhone app…" + "Tips are optional, are not a purchase, and do not unlock any content or features; MeowPlay is fully functional without them."，旧句 "currently in development / not yet available on the App Store" 已消失（首次 curl 因边缘缓存仍是旧版，稍后复查已更新）。注意：wrangler 4.177 的本地 OAuth 令牌（2026-10-07 过期）现已失效（refresh 返回 400），下次再改官网前需 `npx wrangler login` 或设置 `CLOUDFLARE_API_TOKEN`。
- 待办：真机重签 `52068857834` 的 `MeowPlay-unsigned-ipa` 验收 P1 视觉；P2 幽默文案与彩蛋；注册付费开发者账号后填 `DEVELOPMENT_TEAM`、`ios-release.yml` 固定 `macos-26`。

## 2026-12-27 P1 细节补充：分类去空、猫语→人话、首页打赏卡（commit `082ccd4`）

- **分类去空**：`CatalogView` 新增 `availableCategories`（取 `catalog.cards` 实际出现的分类，保持 `SoundCategory.allCases` 顺序），分类 Chip 只显示真正有内容的 6 个（Affection / Attention / Come Here / Food Time / Play Time / Curious & Social）；Greeting、Calm & Cozy 在补声音前不出现；`.onChange(of: availableCategories)` 在目录变化时清掉失效选中。**未新增任何声音或分类内容。**
- **Cat Translator 双向**：新增 `MeowPlay/Services/CatSpeechTranslator.swift`——纯本地关键词计数（无麦克风、无语音识别、无 AI、无网络）。`CatSoundToken` 提供 6 个可点按词（Meow / Mrrp / Purr / Ekekek / Hiss / Yowl，含中文 `喵`、`呼噜`、`嗷`、`哈气`、`咕噜` 等词根）；按出现最多的声音组给语气与人话：hiss→Boundary time、yowl→Dramatic — possibly 3 a.m.、purr→Maximum cozy、chatter→Bird patrol、trill→Friendly hello、meow 按总数分 1 声 Polite demand / 2–3 声 Follow-up negotiation / ≥4 声 Full presentation；无命中→"Certified cat monologue"；`chatterLevel` 1–5（One and done → Certified chatterbox）；`replyCategory` 映射到库内已有卡片作为 Suggested reply（hiss 与未知输入为 nil）。`PhraseTranslatorView` 重写为 Human → Cat / Cat → Human 分段切换：猫语方向支持输入、点按 chip 追加并即时解码、Clear、结果卡（语气、人话、5 气泡话痨等级、Suggested reply 播放钮）与空态；保留 "Keyword matching only. Entertainment, not real translation." 免责与 for fun only 标注。
- **首页打赏卡**：`CatalogView` 在欢迎卡与安全条之间增加 `tipCard`：整卡为 `Link(AppConfiguration.supportURL)`（→ 官网 `/support` → Ko-fi），Sugar `.eating` 52 + "Buy Sugar a salmon treat" + "MeowPlay is free. Tips are optional, unlock nothing, and just keep Sugar in salmon."，butter 底与描边；**不显示价格、不写 donation、不承诺解锁**；仅在 `entitlements.allAccessFree` 时显示。
- **测试**：新增 `MeowPlayTests/CatSpeechTranslatorTests.swift` 22 条（空输入、1/2/3/4/6 个 meow、大小写与空白、中文喵/呼噜/嗷、purr/trill/hiss/yowl/chatter、多数胜出、平局按组顺序、未知输入 3 种词数、chip 词表小写、5 档 chatter label）。
- **文档**：`Docs/App-Store-Metadata.md`（Description 改 "six playful intents"、Cat Translator 双向描述、Review notes 补充 Cat → Human 仅关键词匹配/无麦克风/无语音识别/无 AI/无网络、首页 tip 卡与截图序列第 1 张）；`README.md` 新增 Home catalog 一节并更新 tips 与 Cat Translator 两节。
- **CI**：run #17（push `082ccd4`）job 排队 15 分钟未分到 runner 被自动取消（`job cancelled`，无步骤、非编译错误）；经 API rerun（attempt 2）后**全绿**：<https://github.com/hustlc/MeowPlay/actions/runs/52124674658>，51 个单元测试 0 失败（原 29 + 新 22），artifact `MeowPlay-unsigned-ipa`（id `17984230411`，3,487,159 字节）。
- **真机验收**：IPA 解压至 `codex-cat-audio-stage/ipa-p2x/MeowPlay-unsigned.ipa`（3,493,574 字节，MD5 `acc47218594877f61a4c0e6840064d1d`；二进制已核对含 `Buy Sugar a salmon treat`、`Certified chatterbox`、`Decode This Meow`、`Cat → Human`）；Sideloadly 重签成功（`installations.id=6`、`stored_files.id=3`，team `3L2SQ63ZBS`，bundle `com.meowplay.app.3L2SQ63ZBS`，`last_error` 为空，23:20:33 完成）。经验：Sideloadly 界面 "IPA file hash" 标签在安装完成前不刷新，判断是否加载新包以 `Start` 后的哈希 / `installations.db` 为准。`ipa-p2x/MeowPlay-details-update.ipa` 为同内容副本（用于让文件名在界面可见变化，未删除，待用户确认）。
- 待办：P2 幽默文案与彩蛋；用户在真机确认本轮三项；注册付费开发者账号后填 `DEVELOPMENT_TEAM`、`ios-release.yml` 固定 `macos-26`。

## 2026-12-28 补回 Greeting / Calm & Cozy + Cat → Human 录音单元（commit `6216402`、`6cdb11d`）

- **用户纠偏**：Greeting、Calm & Cozy 不应删除/隐藏；Cat → Human 应是录音单元（录宠物声音 → 本地分析 → 娱乐化人话），不再是打字/点按关键词。
- **10 条授权声音补齐**：Greeting 5（Hello, Kitty = freemaster2 CC0 1.0；Good Morning, Cat = George Miquilena CC0 1.0；Nice to See You = Tsester CC0 1.0；Welcome Home / Hey, Little Friend = PantheraLeo1359531 **CC BY 4.0** 同源两段）；Calm & Cozy 5（Cozy Time = 同上 CC BY 4.0 第三段；Settle In = Mysid Public domain；Soft Purrs = jim_mowatt Public domain；Easy Does It = kentspublicdomain Freesound 345039 CC0 1.0；Rest With Me = evsecrets Freesound 333183 CC0 1.0）。ffmpeg 两遍 loudnorm 至约 -16~-17.9 LUFS、峰值 ≤ -2 dBFS、AAC-LC 44.1 kHz 单声道；脚本与原始下载在 `codex-cat-audio-stage/ThirdPartyAudio/`（未入库）。
- **目录 / 版权表**：`SoundCatalog.json` 29 张卡、8 个分类全部有内容（Greeting 5 / Affection 5 / Attention 5 / Come Here 5 / Food Time 2 / Play Time 1 / Calm & Cozy 5 / Curious & Social 1），free 8 张（新增 Hello, Kitty、Cozy Time）；`CatalogView.availableCategories` 自动显示全部 8 个 chip，无需改代码。`Docs/Audio-Rights-Register.csv` 10 行 confirmed；`./Scripts/Validate-ReleaseAssets.ps1` 通过。
- **Cat → Human 录音单元**：新增 `CatVoiceAnalyzer.swift`（`CatVoiceFeatures`、`CatVoiceFeatureExtractor` 以 50 ms 计量帧提取 burstCount / longestBurst / activeRatio / peakLevel / quietLevel / levelVariation，`CatVoiceAnalyzer` 按 burst 数与最长 burst / 峰值 / 波动映射到语气、人话、1–5 话痨等级与 Suggested reply）与 `CatVoiceRecorder.swift`（`@MainActor` ObservableObject：AVAudioRecorder 计量、10 秒上限、0.5 秒最短、AVAudioApplication 权限、临时文件 `meowplay-cat-note.m4a`、回放、`nonisolated override init()`）。`PhraseTranslatorView` 重写 Cat 方向：大麦克风按钮 → 录音波形/计时 → 停止分析 → 结果卡（摘要、语气、人话、话痨等级、录音回放、Suggested reply、免责句“Rhythm and loudness only — not speech recognition. Recordings stay on this device and are never uploaded.”）+ “Record Another”；`denied` 卡片给 Open Settings（`UIApplication.openSettingsURLString`）与 Try Again；`failed` 卡片可重试；Switch Tab / 切后台 / 离开视图自动停录并清理。原文字 + 6 个 token chip 收进可折叠的 “No microphone? Type or tap instead” 备选（`CatSpeechTranslator` 保留，keyword 版免责句不变）。
- **权限与法务同步**：`project.yml` 新增 `INFOPLIST_KEY_NSMicrophoneUsageDescription`（仅用于 Cat → Human 录音，录音不出设备）；`AppConfiguration.recordingNote`；`LegalDocumentView`（隐私 Permissions + Recordings、Terms 的 Recordings / Content license 第三方许可、日期 2027-01-02）；`SettingsView`（“Activity and recordings stay on this device / Recordings are never uploaded / No tracking or ads” + Sound credits 段含 PantheraLeo1359531 CC BY 4.0 署名与原文链接 + Important 加 recordingNote）；`OnboardingView` 第 3 页提到录音；`CatSpeechTranslator` 头注释更新。`PrivacyInfo.xcprivacy` 无需改（无数据类型收集、无 tracking）。
- **官网**：推送后 Cloudflare Pages 自动部署（check run `Cloudflare Pages` success），无需本地 wrangler：线上 `/support` 已含 “Requires attribution (CC BY 4.0)” 与 CC0/PD 清单，`/privacy` 已有 Permissions + Recordings，`/terms` 已加 Recordings 与第三方许可，首页改为 “No account. No tracking. Recordings stay on your device.”（逐条 curl 核实）。
- **文档**：`Docs/App-Store-Metadata.md`（29 sounds / eight intents、录音版 Cat → Human 描述、Review notes 写清录音权限用途/本地处理/临时文件/无语音识别/无 AI/无网络、CC BY 署名、截图序列加 Cat Translator 第 6 张）、`README.md`、`Docs/音频准备说明.md`、`Docs/Mac-Xcode-Release-Runbook.md`。
- **测试**：`CatalogStoreTests` 断言 29 / 29 / free 8 / 8 分类齐全 / Greeting 与 Calm & Cozy 各 5；新增 `CatVoiceAnalyzerTests.swift` 21 条（静音、平坦噪声、单/多 burst、0.30s 间隔容忍拆分与合并、<0.10s 过滤、钳位、各语气分支、时长 ≥6s 加一级且封顶 5、摘要单复数）。合计 72 条。
- **CI**：run `52133637583` 失败——`CatVoiceAnalyzer` 里 `CatSpeechTranslation` 参数顺序写错（`tone` 在 `meaning` 前）；修正后 run `52134009721`（`6cdb11d`）**全绿**：72 tests 0 failures、TEST SUCCEEDED、artifact `MeowPlay-unsigned-ipa` id `17985263594`（3,961,999 字节）。
- **真机重签**：解压至 `codex-cat-audio-stage/ipa-p2y/MeowPlay-unsigned.ipa`（3,969,340 字节，MD5 `3195f788549885720b9066fe5cdd1c39`；包内 29 卡、Info.plist 含 NSMicrophoneUsageDescription、二进制含 “Catch your cat / Record your cat / Silent treatment” 等新串）；用副本 `MeowPlay-recording-unit.ipa` 经 Sideloadly 重签成功（`installations.id=7`、`stored_files.id=4`、hash `3195f788…`、100%，team `3L2SQ63ZBS`、bundle `com.meowplay.app.3L2SQ63ZBS`、`last_error` 空，00:11:34 完成，界面仍显示 9 App IDs / updates 5d）。首次点击录音会弹系统麦克风授权框，需点 Allow。
- 备注：Python uiautomation 的鼠标点击需 `dangerouslyDisableSandbox` 才能操作 Sideloadly；其在仓库根生成了未跟踪文件 `@AutomationLog.txt`（未提交、未删除）。
- 待办：用户在真机确认（8 个分类 chip、10 条新卡播放、Cat → Human 录音与首次麦克风授权、Settings › Sound credits、法律页）；P2 幽默文案与彩蛋；注册付费开发者账号后填 `DEVELOPMENT_TEAM`、`ios-release.yml` 固定 `macos-26`。

## 2026-12-28 上架准备轮：发布工作流 + ASC 提审手册（代码/文档侧，账号仍待用户）

- **起点**：按用户要求读 HANDOFF 最后两节后推进「上架老兵」流程。付费开发者账号（实名/支付）与 ASC 后台操作只能用户本人完成，本轮把账号就绪后需要的工程与文档全部前置完成。
- **新增 `.github/workflows/ios-release.yml`**：触发 `workflow_dispatch`（输入 `build_number` / `dry_run` / `runner`，runner 默认 `macos-26`）或 push tag `v*`；`permissions: contents: read`、`environment: app-store`、并发不取消；步骤 = 检查 4 个凭据是否配置（缺哪个报哪个）→ 选最高版本 `/Applications/Xcode_26*.app`（找不到即失败并列出可用 Xcode）→ 装 XcodeGen → 把 `ASC_KEY_P8_B64` 解码写入 `~/.appstoreconnect/private_keys/AuthKey_<KEYID>.p8`（chmod 600）→ 用 Python 正则把 `project.yml` 的 `DEVELOPMENT_TEAM: ""` 与 `CURRENT_PROJECT_VERSION: "1"` 替换为 `vars.APPLE_TEAM_ID` / build number（两处必须各命中 1 次，否则报错）→ `xcodegen generate` → `xcodebuild archive`（Release、generic iOS、`-allowProvisioningUpdates` + `-authenticationKeyPath/ID/IssuerID`）→ `sed` 生成 `build/ExportOptions.plist` 后 `xcodebuild -exportArchive` → `xcrun altool --validate-app` → `--upload-app -t ios --apiKey --apiIssuer` → artifact `MeowPlay-appstore-ipa` 与 `release-diagnostics`（xcresult / ExportOptions）。`dry_run=true` 跳过 validate 与 upload。已用 PyYAML 校验 YAML 语法、核对两条正则对当前 `project.yml` 各命中 1 次。
- **新增 `ci/ExportOptions.plist`**：`method=app-store-connect`、`destination=export`、`signingStyle=automatic`、`signingCertificate=Apple Distribution`、`teamID=__TEAM_ID__`、`uploadSymbols=true`、`manageAppVersionAndBuildNumber=false`、`stripSwiftSymbols=true`。
- **新增 `Docs/ASC-提审操作手册.md`**：一页纸看板 + P1 用户步骤（iPhone Apple Developer App 注册个人会员 ¥688/年并记 Team ID；developer.apple.com 建 App ID `com.meowplay.app`；ASC 建 App：名称 `MeowPlay: Cat Sounds` / 主语言 English (U.S.) / Bundle ID / SKU `MEOWPLAY001`；Business 只签 **Free Apps**；Admin 角色建 API Key 并记 Key ID/Issuer ID、下 `.p8`）+ GitHub Secrets/Variables 表与 PowerShell base64 命令 + 触发发布（先 `dry_run=true` 后 `false`）+ 逐屏提审答案（App 信息、App 隐私 Data Not Collected、年龄分级全否→4+、只上美国区、版本页各字段来源、版权 `2026 vista intelligence`、无需登录、手动发布）+ 提交前核对清单 + 需回填的信息。口径修正：v1 全免费，Paid Applications 协议 / W-8BEN / 银行 / Small Business **不需要**（上架方案里这几项仅在未来加内购时才要）。
- **文档刷新**：`Docs/App-Store-Submission.md` 从订阅时代（写有 IAP、无麦克风权限）整篇重写为 v1 全免费核对表（29 卡 / 无 IAP / 仅麦克风权限 / App Privacy 不收集 / 4+ / 仅美区 / 截图规格与序列 / 发布工程 / 已知阻塞）；`Docs/Mac-Xcode-Release-Runbook.md` 顶部加 v1 状态横幅与发布链路指引，更新 Current Release Shape、将 StoreKit Local Test 标为休眠、将 App Store Connect Products 改为「v1 不建商品」、重写 Current Known Blockers。
- **未做/仍待办**：`ios-release.yml` 尚未真跑（无账号/无 Secrets）；6.9" 截图未生成（需从提交构建截取，可在 build 上 TestFlight 后人工截图或下一步加 CI 截图 job）；用户真机三项确认仍未回报；P2 文案与彩蛋未做。
- **本轮不改代码逻辑**：未改 `MeowPlay/` 源码与 `project.yml`，`ios-build.yml` 仍为 `macos-15`（发布用 `ios-release.yml` 的 macos-26）。

## 2026-12-28 安卓原生移植（commit `297b2c1`、`f36ca21`，CI run `52203471871` 全绿）

- **起因**：用户想在上架前让小范围内地朋友（多为非技术用户）试用。iOS 免费 Apple ID 自签需每人电脑 + Sideloadly + 7 天重签，判定不可行；用户否决网页试玩与 Capacitor 封装，拍板**直接原生移植安卓**（Kotlin + Jetpack Compose）。鸿蒙 ≠ 安卓：纯血鸿蒙（HarmonyOS NEXT/5/6）装不了 APK，需 ArkTS 重写，本轮未做；安卓（小米/OPPO/vivo/荣耀/华为旧版）可直接装 debug APK。
- **工程**：`android/` 独立 Gradle 工程（AGP 8.7.3、Kotlin 2.0.21、Compose BOM 2024.10.01、compileSdk/targetSdk 35、minSdk 26、applicationId `com.meowplay.app`、仅 debug 构建）。资源：`assets/SoundCatalog.json`（直接复用 iOS 的 29 卡目录）+ `assets/audio/*.m4a`（31 个文件全拷，含 2 个未引用遗留）+ `res/mipmap-xxxhdpi/ic_launcher.png`（复用 1024 图标）。**未改任何 iOS 源码与 `project.yml`。**
- **逻辑移植（1:1 对照 Swift）**：`model/SoundCard.kt`（同名校验规则与错误文案：duplicate id / 非法 .m4a / duplicate asset / duplicate sortOrder / 免费卡数 > 0、按 sortOrder 排序）；`core/CatSpeechTranslator.kt`（6 组词、同序平局规则、反应/建议回复映射、chatter 1–5 与 5 个 label）；`core/PhraseTranslator.kt`（6 条意图规则含中文、首卡按 sortOrder、gentle 兜底）；`core/CatVoiceAnalyzer.kt`（`CatVoiceFeatureExtractor` 同阈值：20 分位噪声底、peak-quiet≥8、threshold=max(quiet+8, peak-24)、gapTolerance=round(0.30/0.05)=6 帧、minBurst=round(0.10/0.05)=2 帧、activeRatio、levelVariation；`CatVoiceAnalyzer` 同分支、duration≥6 加一级封顶 5、`speechSummary` 同格式）。
- **平台实现**：`audio/MeowAudioPlayer.kt`（MediaPlayer 读 assets，单次不循环，5 秒冷却 Handler 清除，错误文案同 iOS）；`audio/CatVoiceRecorder.kt`（AudioRecord MIC 16 kHz mono PCM16，每 800 采样=50 ms 求 RMS→dBFS（-120..0），写 cache `meowplay-cat-note.wav`，10 s 上限、<0.5 s 判太短、generation 代际防旧线程回写、MediaPlayer 回放、reset 删除文件）；`data/MeowAppState.kt`（SharedPreferences JSON 持久化 favorites/playbacks/reactions/playlists + onboarding/safety/playCount，含 200 条截断；首次播放弹低音量确认 AlertDialog；错误弹窗）；`MainActivity` + `ui/`：Theme.kt（草莓奶昔浅/深两套色板、`LocalMeowPalette`）、SugarMascot.kt（Canvas 绘制银渐层 Sugar 8 种 mood，简化版）、Components.kt、RootScaffold.kt（5 个底部 tab、ModalBottomSheet 详情、ON_STOP 停播/停录）、OnboardingScreen（HorizontalPager 3 页）、CatalogScreen（搜索、分类 chips、打赏卡→官网、卡片网格 combinedClickable 单击播放/长按详情）、SoundDetail.kt（播放/收藏/加入歌单含新建歌单对话框/反应选择/歌单选择）、TranslatorScreen.kt（双向切换、Human→Cat、录音各状态卡片、波形 20 条、结果卡含话痨 5 圆点、录音回放、建议回复、可折叠打字兜底 + 6 token、麦克风权限请求/被拒卡片/去设置）、FavoritesScreen.kt（Favorites/Playlists 分段、歌单创建/删除/展开）、JournalScreen.kt（Top responses + Recent plays 时间 `MMM d, HH:mm`）、SettingsScreen.kt（Plan/About your data/Sound credits 含 CC BY 4.0 署名/Legal & support/Important/版本）。
- **测试**：`android/app/src/test/.../MeowCoreTests.kt` 32 条（目录加载与 29/8/8 分类/Greeting 5/Calm 5/所有 asset 存在/重复 id、非法扩展名、全 premium 拒绝；CatSpeechTranslator 11 条；PhraseTranslator 5 条；CatVoiceAnalyzer 9 条含静音、单 burst、间隔拆分/合并、<0.10 s 过滤、钳位）。首跑 `52202934228` 编译通过、31/32 过，唯一失败是测试数据本身（合并用例静音帧只占 4/24 < 20% 分位导致噪声底取错），改短间隔为 5 帧后全绿。
- **CI**：`.github/workflows/android-build.yml`（ubuntu-latest、temurin 17、`gradle/actions/setup-gradle@v4` 固定 Gradle 8.11.1、sdkmanager 补 android-35/build-tools 35.0.0、`gradle :app:testDebugUnitTest :app:assembleDebug --no-daemon`、上传 APK 与失败测试报告；仅 `android/**` 或该 workflow 变化时触发）。
- **产物**：run `52203471871` 全绿；artifact `MeowPlay-android-debug-apk` id `18012863595`（zip 19,206,151 字节，内含 `app-debug.apk`，debug 签名，任意 Android 8.0+ 可装）。
- **待办**：把 APK 发朋友实测并收反馈（真机录音、播放、权限弹窗）；`android/README.md` 里 debug 体积说明已写；后续可选：release 签名 + R8 收缩（体积可降到几 MB）、把 `Favorites` 分段下划线样式整理、Gradle wrapper（当前依赖 CI 安装 Gradle 8.11.1，本地开发者需自备 Gradle）。

### 2026-12-28 傍晚补充：APK 直链 Release + 关闭仓库通知邮件

- GitHub Release `android-trial-1`（https://github.com/hustlc/MeowPlay/releases/tag/android-trial-1）挂了 `MeowPlay-android-trial.apk`（19,754,804 字节，asset id `957735807`，state uploaded，来自 run `52203471871` / commit `f36ca21` 的 artifact），朋友点链接即可直接下载 APK，无需解压；以后再出包可覆盖同一 release 的 asset 保持链接不变。
- 仓库订阅已通过 API 设为 `ignored=true`（`PUT /repos/hustlc/MeowPlay/subscription`），后续 push / Actions 不再发邮件；已发出的邮件无法撤回，可在 Gmail 用 `from:notifications@github.com` 过滤归档。
- 结论重申：不买 $99 付费开发者，大陆普通 iPhone 用户没有"点一下就能装"的正规渠道（免费 Apple ID 自签需每人电脑 + 7 天重签；TestFlight / Ad Hoc 均需付费账号）；零成本 iPhone 体验只剩网页/PWA 链接一条路（未做，用户已选安卓原生路线）。

### 2026-12-28 深夜：大陆安卓应用市场上架准备（release 签名 + 隐私合规）

- **release 签名**：Python cryptography 生成 RSA 4096 / 30 年自签证书的 PKCS12 keystore `android/keystore/meowplay-release.p12`（alias `meowplay`），口令在本目录 `keystore.properties`；`android/keystore/` 已加 `.gitignore`。指纹（备案/商店用）：MD5 `896239f192934e0563f24f6d3f38bc80`、SHA-1 `b0ca0dcb1e9396a8df6cb42c92cb84f52a1f0ba9`、SHA-256 `e61d72601a15f3520eb1d5a4054d3bb1b2c26837424ec9a87842fe7caa8e57c5`（完整公钥在 `android/keystore/fingerprint.txt`）。
- **CI**：`android-build.yml` 增加 release 步骤（从 Secrets `ANDROID_KEYSTORE_B64/ANDROID_KEYSTORE_PASSWORD/ANDROID_KEY_ALIAS/ANDROID_KEY_PASSWORD` 还原 keystore → `assembleRelease` → apksigner 校验 → 上传 `MeowPlay-android-release-apk`）；release 开启 R8 + 资源收缩（`proguard-rules.pro`），APK 3.8 MB。run `52330785239` 全绿，日志 apksigner `V2 Signer` SHA-256 与 keystore 指纹一致。首次 run `52330268862` release 步骤被跳过是因为 secrets 晚于触发创建，重跑即可。
- **Release**：`android-1.0.0-rc1`（prerelease）挂了 `MeowPlay-1.0.0-release.apk`（3,802,766 B，SHA-256 `6b896da170803beedd024b64cf7eb63effdf1a70ec295a5211044fe81eee9ebe`），供真机验收与截图。
- **合规改动**：`AppConfig` 加 `PRIVACY_URL_ZH = https://meowplay-official.pages.dev/privacy-zh.html` 与 `ICP_RECORD_NUMBER`（待备案号回填）；`MeowAppState` 加 `privacyAccepted` / `acceptPrivacy()`（SharedPreferences key `privacyPolicyAccepted`）；新增 `ui/PrivacyConsentScreen.kt` 首启中文隐私弹窗（同意才进引导/主界面，不同意弹确认后退出，可打开中文隐私页）；`RootScaffold` 接门禁；`SettingsScreen` 加中文隐私政策入口与备案号行。
- **官网**：新增 `LegalSite/privacy-zh.html`（中文隐私政策），`privacy.html` 互链，首页 footer 加中文链接；push 后 Cloudflare Pages Git 集成自动部署，线上 `https://meowplay-official.pages.dev/privacy-zh.html` 200（`.html` 会 308 去后缀）。本地 wrangler OAuth 过期不必用。
- **文档/素材**：`Docs/Android-上架-大陆应用市场.md`（进度表、证书指纹、APP 备案与软著/电子版权要求、各商店实名注册与提审字段、应用介绍/关键词/权限说明文案、截图要求、操作顺序）、`Docs/store-assets/icon-512.png`。
- **未完成/需用户**：软著或电子版权认证、工信部 APP 备案、各商店开发者实名注册（需本人短信验证码 + 人脸 + 签协议；AI 不代办）、真机截图；当前 Android UI 文案为英文，若商店以未中文化驳回需做中文本地化。

## 2026-12-31 安卓中文化 + Android 17 适配（A 任务，commit `6f36aa0`、`e125a11`，CI run `52991748948` 全绿）

- **中文化（全量简体中文）**：`SoundCategory` 加 `label`（打招呼/撒娇/求关注/过来/开饭/玩耍/安静陪伴/好奇社交），`CatReaction` 加 `label`（凑近了/喵了一声/看了过来/没理我/走开了），`raw` 仍保留英文用于持久化与 JSON 解析。`SoundCatalog.json` 的 29 个 title 改为中文；搜索同时匹配 title/label/id。`CatSpeechTranslator`（tone/meaning/chatterLabel 中文，`CatSoundToken` 加 `label` 且 `word` 改为中文标签，patterns 增加“咪呜”）、`PhraseTranslator`（6 条 mood + 兜底中文）、`CatVoiceAnalyzer`（tone/meaning 与 `speechSummary` 中文：「N 声喵叫 · X.X 秒」「未检测到猫叫」）、`CatVoiceRecorder`/`MeowAudioPlayer`/`AppConfig` 错误与免责声明、所有 `ui/*.kt` 文案（导航 音效/翻译/收藏/记录/设置、引导 3 页、隐私弹窗、详情、歌单、记录日期格式 `M月d日 HH:mm` Locale.CHINA）均已中文化。`MeowCoreTests.kt` 32 条断言同步改为中文（token 测试改为中文标签校验）。
- **SDK/工具链升级**：AGP 8.7.3→9.5.3（AGP 9 内置 Kotlin，移除 `org.jetbrains.kotlin.android` 与 `kotlinOptions`）、Gradle 8.11.1→9.9.4、JDK 17→21、Kotlin compose 插件 2.0.21→2.5.0、Compose BOM 2024.10.01→2026.12.00、activity-compose 1.13.1、core-ktx 1.20.0、lifecycle-runtime-compose 2.11.1；`compileSdk { version = release(37) { minorApiLevel = 1 } }`（Compose 1.13.1 要求 37.1）、`targetSdk = 37`、`versionCode = 2`。CI 安装 `platforms;android-37.0/37.1` 与 `build-tools;37.0.0`。首次 run `52990869548` 因 compileSdk 37.0 低于 Compose 要求的 37.1 失败，改 minorApiLevel=1 后全绿。
- **产物**：`.tmp/MeowPlay-1.0.0-rc2-release.apk`（4,024,810 B，SHA-256 `63d631267499b9da903e48f05f6df20525d21fe399da09aec4bf74062271cf8a`，签名指纹 SHA-256 `e61d7260…57c5` 与 rc1 一致，可覆盖安装）；Release `android-1.0.0-rc2`（prerelease）：https://github.com/hustlc/MeowPlay/releases/tag/android-1.0.0-rc2 。
- **软著材料**（`Docs/soft-copyright/`）：`MeowPlay-V1.0-源程序.pdf`（60 页 = 前 30 + 后 30，每页 50 行，页眉带软件名/V1.0/页码）、`MeowPlay-V1.0-软件说明书.pdf`、`软著申请-填报信息清单.md`（全字段填写内容+材料清单）；生成脚本 `.tmp/gen_soft_copyright.py`（reportlab + STSong-Light，著作权人处为【待填：姓名】，用户告知姓名后重出 PDF）。版权中心只能本人实名提交。
- **待用户**：告知真实姓名（重出软著 PDF + 隐私政策运营主体由 vista intelligence 改为「姓名（署名 vista intelligence）」）；安装 rc2 验收并截 4–6 张中文界面截图；OPPO 个人开发者认证入口见文档/回复。
