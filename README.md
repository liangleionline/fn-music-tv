<p align="center">
  <img src="docs/assets/logo.svg" width="108" height="108" alt="飞牛音乐 TV 增强版 Logo">
</p>

<h1 align="center">飞牛音乐 TV 增强版</h1>

<p align="center">面向 Android TV 与电视盒子的飞牛音乐第三方客户端 · 基于「回声台」二次开发</p>

<p align="center">
  <a href="https://github.com/liangleionline/fn-music-tv/releases"><img alt="GitHub Release" src="https://img.shields.io/github/v/release/liangleionline/fn-music-tv?style=flat-square"></a>
  <a href="https://github.com/liangleionline/fn-music-tv/releases"><img alt="Downloads" src="https://img.shields.io/github/downloads/liangleionline/fn-music-tv/total?style=flat-square&amp;label=Downloads"></a>
  <a href="https://github.com/liangleionline/fn-music-tv/releases"><img alt="Latest Downloads" src="https://img.shields.io/github/downloads/liangleionline/fn-music-tv/latest/total?style=flat-square&amp;label=Latest"></a>
  <img alt="Stars" src="https://img.shields.io/github/stars/liangleionline/fn-music-tv?style=flat-square">
  <img alt="Forks" src="https://img.shields.io/github/forks/liangleionline/fn-music-tv?style=flat-square">
  <a href="LICENSE"><img alt="License" src="https://img.shields.io/github/license/liangleionline/fn-music-tv?style=flat-square"></a>
  <img alt="Views" src="https://hits.sh/github.com/liangleionline/fn-music-tv.svg?style=flat-square&amp;label=Views&amp;color=2ea44f">
  <img alt="Platform" src="https://img.shields.io/badge/Platform-Android%20TV-3DDC84?style=flat-square">
</p>

<p align="center"><sub>下载量 = GitHub Release 官方统计（累计 / 最新版）；Views = hits.sh 统计的本页加载次数（第三方计数，非 GitHub 官方流量）</sub></p>

---

## 项目来源

本仓库是开源项目 **回声台**（[QiaoKes/fn-music-tv](https://github.com/QiaoKes/fn-music-tv)）的**二次开发分支（fork）**。

- 原项目由 [QiaoKes](https://github.com/QiaoKes) 开发维护，使用 Kotlin、Compose for TV 与 Media3 构建，是针对电视大屏、横屏布局、遥控器和触屏操作做了专门适配的飞牛音乐第三方 Android TV 客户端。
- 本分支以原作者 **v1.1.2** 代码为基线，围绕**电视端搜索、文件夹浏览、歌单管理、播放体验与可维护性**做了一系列增强与修复，目前已发布至 **v1.2.23**（版本线：v1.1.2 增强版 → v1.1.3 … v1.1.8 → v1.2.1 … v1.2.23）。
- 与原项目相同，本项目也是**第三方客户端，与飞牛官方无关**。使用前请确保已部署可访问的飞牛音乐服务，并遵守相关服务条款。

> 感谢原作者 QiaoKes 的出色工作。如果本增强版对你有帮助，也欢迎回到原仓库给原作者一个 Star。

## 本分支做了什么（变更记录）

| 版本 | 日期 | 主要内容 |
| --- | --- | --- |
| **v1.2.23** | 2026-12-14 | 修掉歌曲列表（全部歌曲 / 专辑 / 歌手 / 歌单 / 文件夹内歌曲）上下移动时「光标先动、屏幕后动」：焦点落行的那一帧直接用 dispatchRawDelta 把该行拉回锚点，并屏蔽框架 bring-into-view 的二次补滚，滚屏与换行同帧完成；连拍 28 帧高亮框一帧未动，内容每次前进一行 |
| **v1.2.22** | 2026-12-14 | 修掉「冷启动第一次进文件夹、按住下到底再按上，框弹回最后一行、要按好几次才上得去」：到边界时残留的方向积压从未被清空，落地后的泵会把它消费掉、把刚上移的焦点又拽回最后一行；现在到边界即清零、反向按键立刻作废旧方向，积压上限收到 ±4。CPU 压到 loadavg 7.3 复现验证：边界恒 pending=0，按上只走一行不回弹 |
| **v1.2.21** | 2026-12-14 | 文件夹网格连按方向键的最后一层画面问题：在网格内屏蔽 Compose 框架的「把焦点卡片挪到视觉支点」补滚（消除"框到位、画面又动一下"的撕裂帧），方向键改成每帧只放行一行，滚动改按目标行绝对定位、连发不漂；实机逐帧验证 0 间隔连按 120 次上下焦点恒在锚点行、到顶停在返回按钮、到底不再跑出屏幕 |
| **v1.2.20** | 2026-12-14 | 修掉按住方向键连发时选择框乱蹦、甚至跑到左上角「返回」按钮上（到边界时按键不再漏给系统默认焦点搜索）；滚动量改按实测行高精确计算，焦点真正落上目标卡片才推进行号，落不上就隔帧重试并回滚；顺带修掉「最底一行按上、底下屏幕跳一下」和「歌曲列表里按上下被文件夹网格劫持」 |
| **v1.2.19** | 2026-12-14 | 修掉左右移动时选择框「往上跳一行又落回来」：锚点对齐只在焦点换了行时才执行，同一行内换列不再动滚动位置 |
| **v1.2.18** | 2026-12-14 | 固定光标滚动改为同帧完成：方向键由列表自己接管，先滚内容再落焦点，选择框不再出现「先往下跑一行、列表随后才滚」的两段动作；上下移动保持所在列不变 |
| **v1.2.17** | 2026-12-13 | 文件夹列表改为「固定光标」滚动：按上下键时选择框停在可视区第 2 行不再往下跑，改由画面整体滚动跟随；进入目录落第一项、退回上级恢复位置的行为保持不变 |
| **v1.2.16** | 2026-12-13 | 文件夹浏览两处体验修复：进入任意目录一律从第一条开始（不再因为「正在播放的歌曲在本目录」跳到中间）；从歌曲页退回目录、再退回上级文件夹时，恢复到刚才所在文件夹的位置并聚焦它（按目录记忆滚动位置） |
| **v1.2.15** | 2026-11-19 | 应用内更新改为读取本仓库最新 GitHub Release：打开 App 自动检查、设置页可手动检查，有更新弹窗提醒，APK 走 GitHub 官方直链下载（自动跟随受信任跳转），签名/大小/SHA-256 校验不变 |
| **v1.2.14** | 2026-10-24 | 专辑按专辑名合并（同一专辑不同艺术家不再拆成多张卡片）；专辑详情按碟号分组（CD1/CD2…，无碟号进「＃」组），组内按曲目号→标题→文件名排序；服务端无标签时用 HTTP Range 读 ID3/FLAC 兜底解析碟号与曲目号 |
| **v1.2.13** | 2026-10-24 | 修复上一版启动闪退（数据库索引声明与迁移脚本不一致）；文件夹索引直读方案随之稳定生效 |
| **v1.2.12** | 2026-10-24 | 歌曲索引改为 SQLite 结构化直存，取代 4~8MB 大 JSON 编解码：文件夹冷启动从 61 秒降到秒级 |
| **v1.2.11** | 2026-10-24 | 目录树落盘改用无拼音轻量结构（纯字段复制、零计算），1.2 万首序列化/反序列化 1~2 秒 |
| **v1.2.10** | 2026-10-24 | 目录树独立落盘，冷启动不依赖索引锁与网络；文件夹加载诊断（来源/耗时/歌曲数）写入崩溃日志 |
| **v1.2.9** | 2026-10-24 | 歌曲索引补全 `folderPath` 字段，冷启动不再回退网络全量；索引刷新周期放宽到 7 天 |
| **v1.2.8** | 2026-10-24 | 歌曲索引与歌手/专辑索引拆分构建、分开加锁，文件夹只依赖歌曲索引；登录后台预构建目录树 |
| **v1.2.7** | 2026-10-24 | 播放页连续切歌后返回，先滚动列表定位当前播放行再落焦点高亮，覆盖文件夹/搜索/歌单等所有列表页 |
| **v1.2.6** | 2026-10-24 | 从文件夹、搜索结果点歌时按所在列表构建播放队列，「下一首 / 上一首」可正常切换 |
| **v1.2.5** | 2026-10-24 | 修复文件夹 / 搜索结果点歌后播放页一直显示「尚未选择歌曲」，所有入口点歌均正常出声 |
| **v1.2.4** | 2026-10-24 | 修复文件夹页 ANR 闪退（大曲库主线程阻塞超 10 秒）：目录树构建移至后台线程，并优先复用歌曲索引 |
| **v1.2.3** | 2026-10-23 | 新增「文件夹」浏览（按 NAS 目录树找歌）；首页「随机漫游」改为「文件夹」，收藏在左、文件夹在右 |
| **v1.2.2** | 2026-10-16 | 搜索性能大提速：预计算拼音索引（内存 + 磁盘持久化，启动秒级恢复），搜索改纯字符串过滤毫秒级出结果；24h 后台静默重建，索引不可用时自动回退流式扫描 |
| **v1.2.1** | 2026-10-16 | 「午夜流光」全新 UI 正式并入 main，与 CD 模式默认修复整合发布 |
| **v1.1.8** | 2026-10-15 | CD 模式默认修复 v2：老安装「大海报」一次性迁移回 CD 模式；设置页聚焦/选中视觉区分 |
| **v1.1.7** | 2026-10-15 | 搜索结果严格按命中项分类（歌曲区只按歌名匹配）；播放界面默认 CD 模式第一轮修复 |
| **v1.1.6** | 2026-10-14 | 搜索彻底修复：索引构建不依赖服务端 total，多策略兜底扫描根治 zzh/wf 搜不到；启动后台预取 |
| **v1.1.5** | 2026-10-14 | 搜索分页自适应回退；搜索诊断写入崩溃日志；键盘隐藏时按确定重开；默认播放界面改 CD |
| **v1.1.4** | 2026-10-13 | 搜索页焦点与键盘优化；歌手/专辑全量索引；修复分页扫描提前停止 |
| **v1.1.3** | 2026-10-12 | 搜索功能重构（流式分页匹配，规避大曲库卡顿与崩溃）；新增设置页「崩溃日志」查看 |
| **v1.1.2 增强版** | 2026-10-04 | 相对原版首版增强：首页歌单模块与排序、歌单同步、本地搜索、缓存管理、后台播放、登录历史、HTTPS 修复等 |

各版本完整更新说明见 [CHANGELOG.md](CHANGELOG.md)。

## 功能特性

- **电视端原生体验**：适配 Android TV 启动器、横屏显示与 D-pad 遥控器焦点操作，同时支持触屏点击与滑动浏览。
- **音乐库浏览**：支持歌单、歌手、专辑与全部歌曲浏览，可进入详情页播放完整列表。专辑按**专辑名合并**展示：同一张专辑下不同艺术家的曲目收在同一张卡片里；专辑详情按**碟号分组**（`CD1`、`CD2`…，没有碟号的曲目统一进 `＃` 组），组内按曲目号排序，曲目号缺失时按标题、标题为空按文件名。
- **文件夹浏览**（本分支）：按 NAS 目录结构找歌，逐层进入子目录、返回键逐层上溯，卡片显示目录内歌曲数；进入目录固定从第一条开始，退回上级时回到刚才那个文件夹的位置并聚焦它；列表采用电视端「固定光标」滚动——方向键下移时选择框停在第 2 行不动、画面整体上滚，往回按则画面下滚（滚动与焦点变更在同一帧完成，不会出现「框先走、列表后滚」；左右移动只换列、不动画面，不会上下跳）；歌曲索引落 SQLite、目录树落盘，冷启动秒级打开。
- **完整播放队列**：支持列表循环、随机播放、单曲循环与顺序播放。
- **沉浸式播放器**：提供 CD 模式与大海报模式，可在设置中随时切换；**默认 CD 模式**（唱片机界面），并自动修复老安装误存的大海报设置。
- **全新界面「午夜流光」**（本分支）：深蓝黑配色体系、首页品牌化主视觉、渐变功能卡、播放页氛围光晕与唱片高光，纯播放时电视即氛围屏。
- **歌词显示**：默认在线匹配高置信度的原文与译文并缓存；匹配不到或在线源异常时自动使用飞牛歌词。
- **灵活连接 NAS**：支持 HTTP、HTTPS、FNID 自动选路、访问码验证、断网恢复与多服务器、多账号登录历史。
- **本地缓存**：缓存封面与音乐库资料，可设置图片缓存上限、查看占用空间并一键清空。
- **歌单管理增强**（本分支）：首页歌单模块、全部歌单长按排序、我的页同步自建歌单。
- **本地搜索**（本分支）：中文 / 英文 / 拼音全拼 / 拼音首字母，覆盖歌曲、歌手、歌单、专辑；**预计算拼音索引，毫秒级出结果**。
- **崩溃日志**（本分支）：设置页一键查看最近崩溃堆栈与系统进程退出原因。
- **应用内更新**（本分支）：每次打开 App 自动读取本仓库最新 Release，有新版弹窗提醒（可忽略某版本）；设置页「检查更新」可随时手动检查，更新包经 GitHub 官方直链下载，并校验包名、版本号、签名与 SHA-256。
  - 注意：**v1.2.14 及更早版本**的检查更新仍指向旧的自定义清单地址（实际不可用），需先覆盖安装到 **v1.2.15** 才能使用应用内更新；此后各版本沿用同一套机制。
  - 设备需能访问 `api.github.com` 与 `github.com`；网络不通时手动检查会提示失败，可直接用 Release 里的 APK 覆盖安装。

## 下载与安装

前往本仓库 [Releases](https://github.com/liangleionline/fn-music-tv/releases) 下载最新版 APK（当前最新为 `fn-music-tv-1.2.23-sideload-release.apk`）。

> **版本保留策略**：Release 区只保留最近 **3 个**版本，更早的版本会定期下线；如需历史版本，可从 git 提交历史自行构建。

- 支持 **Android 6.0（API 23）及以上**的电视、盒子与投影设备；通用包包含 `arm64-v8a`、`armeabi-v7a`、`x86` 与 `x86_64` 四种架构。
- 可通过 U 盘、文件管理器或 ADB 安装：

  ```sh
  adb install fn-music-tv-1.2.23-sideload-release.apk
  ```

- 若系统拦截安装，请在设备设置中允许当前文件管理器或安装工具「安装未知应用」。
- **升级说明**：本分支各版本使用**同一签名**，可互相覆盖安装、数据不丢；但与原作者（QiaoKes）的官方包**签名不同**。若设备上已安装原版，请**先卸载原版**再安装本版（原版数据不会保留）。

## 首次登录

登录页「NAS 地址或 FNID」支持以下填写方式：

| 连接方式 | 填写示例 | HTTPS 开关 |
| --- | --- | --- |
| 局域网 HTTP | `192.168.1.10:5666` | 关闭 |
| HTTPS 域名 | `nas.example.com` | 打开 |
| 完整 URL | `http://nas.example.com:5666` 或 `https://nas.example.com` | 自动识别 |
| FNID | `yourfnid` | 无需设置，自动探测直连与中继 |

登录步骤：

1. 填写 NAS 地址、域名或 FNID（使用自定义端口时请一并写入地址）。
2. 输入飞牛音乐账号和密码。
3. 若 NAS 开启了外网访问码，请在「安全码」中填写；未启用时留空。
4. 需要下次自动恢复会话时勾选「保持登录」。
5. 选择「登录」，应用会验证访问码和账号并连接飞牛音乐服务。

开启「保持登录」后，应用会在系统安全存储中加密保存服务器、账号、密码摘要、安全码与登录 token（不保存明文密码）。历史记录按服务器与账号区分，选择历史账号可直接登录，行尾可删除单条记录，底部可清除全部记录；**本分支支持从登录历史中选择并自动填充服务器、账号与密码**。

## 搜索使用说明（本分支新增）

搜索支持中文、英文、**拼音全拼**与**拼音首字母**，均不区分大小写：

| 输入 | 期望结果示例 |
| --- | --- |
| `小虎` | 小虎队（中文子串） |
| `xhd` | 小虎队（拼音首字母） |
| `xiaohu` | 小虎队（拼音全拼） |
| `wf` | 王菲（拼音首字母） |
| `eyes` | Eyes on Me（英文标题子串） |

搜索结果按「歌曲 / 歌手 / 歌单 / 专辑」分类展示，点击歌曲即可直接播放。

## 查看崩溃日志（本分支新增）

若 App 发生崩溃，重新打开 App 后按以下路径查看：

```
设置 → 崩溃日志 → 查看
```

弹窗会显示最近一次崩溃的完整堆栈（含崩溃时间与线程）。Android 11+ 还会附加系统记录的最近进程退出原因（ANR、原生崩溃、内存不足被终止等）。如需协助排查，把弹窗内容拍照发回即可。

## 遥控器与触屏操作

| 按键 | 操作 |
| --- | --- |
| 方向键 | 移动焦点、浏览列表或选择播放器控制项 |
| 确认键 | 打开页面、播放歌曲或执行当前操作 |
| 返回键 | 返回上一级；首页连续按两次退出应用 |

播放页面的控制栏会自动隐藏，按方向键或确认键可再次显示。触屏设备可直接点击导航、歌曲卡片与播放器按钮，并通过横向或纵向滑动浏览内容。

## 从源码构建

环境要求：JDK 21、Android SDK 36、Android SDK Platform Tools。

```sh
git clone https://github.com/liangleionline/fn-music-tv.git
cd fn-music-tv
./gradlew :app:assembleSideloadDebug
```

调试产物位于 `app/build/outputs/apk/sideload/debug/`。发布版（sideloadRelease）需要使用私有签名密钥，请在本地自行配置后构建。

## 发布流程（维护者）

客户端的「检查更新」只读**本仓库最新 Release**，因此每次发版除 APK 外，还必须上传 `update.json`：

1. 提升 `version.properties` 中的 `VERSION_CODE` 与 `VERSION_NAME`（包内版本号，客户端据此判断是否为新版本）。
2. 构建发布包：`:app:assembleSideloadRelease`，产物在 `app/build/outputs/apk/sideload/release/`。
3. 生成更新清单（版本号取自 `version.properties`，大小与 SHA-256 直接读 APK）：

   ```powershell
   pwsh tool/update-manifest/generate-update-json.ps1 `
     -ApkPath app/build/outputs/apk/sideload/release/fn-music-tv-1.2.20-sideload-release.apk `
     -ReleaseTag v1.2.20 `
     -OutputPath update.json
   ```

4. 创建 Release（标题 `vX.Y.Z`，正文写更新说明，客户端弹窗直接展示），并上传三个资产：
   `fn-music-tv-X.Y.Z-sideload-release.apk`、同名的 `.sha256`、`update.json`。
5. 同步更新 README、CHANGELOG 与仓库 About 描述。
6. Release 区只保留最近 3 个版本，更早的连同 tag 一起删除（说明保留在 CHANGELOG）。

`update.json` 字段与客户端校验一一对应：`schemaVersion`（固定 1）、`packageName`、`versionName`、
`versionCode`、`title`、`notes`、`apk.url`（GitHub 直链）、`apk.size`、`apk.sha256`（小写 64 位）、
`publishedAt`（ISO-8601）、`githubReleaseUrl`。任何一项缺失或不合法，客户端都会明确提示而不是静默失败。

客户端下载后仍会做二次校验：文件大小与 SHA-256、安装包包名、`versionCode` 是否高于当前版本、签名是否一致，全部通过才交给系统安装程序。

## 项目结构

```text
app/             Android TV 应用、Compose 界面与应用集成
core/model/      音乐库、队列、播放模式等领域模型
core/data/       服务端 API、会话、本地数据库（Room + SQLite 歌曲索引）与缓存
core/lyrics/     在线歌词源、候选评分、歌词解析与匹配编排
core/playback/   Media3 播放服务与队列
baselineprofile/ Baseline Profile 基准配置生成
contracts/       模块间契约（更新清单等示例定义）
third_party/     vendored 开源库（Accompanist 歌词组件、Gaze 胶囊、Media3 FLAC 解码等）
tool/            发布元数据生成等构建辅助脚本
docs/            文档、界面截图与设计资源
```

## 第三方组件致谢

- [Accompanist Lyrics Core](https://github.com/6xingyv/Accompanist-Lyrics)：YRC、KRC 等同步歌词格式的解析与统一歌词模型。
- [Accompanist Lyrics UI](https://github.com/6xingyv/Accompanist)：逐字高亮、双语展示与自动滚动歌词组件。
- [LDDC](https://github.com/chenmozhijin/LDDC)：多歌词源检索、匹配策略与歌词格式处理的实现参考。
- [pinyin4j](https://sourceforge.net/projects/pinyin4j/)：汉字转拼音，支撑拼音搜索（本分支引入）。
- AndroidX、Compose for TV、Media3 等开源项目为本项目提供了基础能力。

## 开源许可

本项目沿用原项目采用的 **GNU General Public License v3.0**（[LICENSE](LICENSE)）。

GPL-3.0 是 copyleft 协议：你可以使用、修改与分发本项目，但**分发修改版本时必须同样以 GPL-3.0 开源，并提供对应的源代码**。本分支的所有修改同样以 GPL-3.0 开放，任何再分发都应保留原作者与本分支的版权说明。
