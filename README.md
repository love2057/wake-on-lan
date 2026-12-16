# 远程唤醒 · Wake-on-LAN

包名 `com.longge.wol` ｜ compileSdk 36 / minSdk 26 ｜ Kotlin 2.2.21 + Compose BOM 2025.12.01
当前版本 **v1.0.0** ｜ 暖纸白 + 墨黑 + 少量朱红 ｜ 单页 Compose，无第三方网络/序列化库

> 给电脑发一个 102 字节的 WOL 魔术包。内网填 IP + MAC，外网填域名 + 端口 + IP + MAC；发过一次就自动保存，下次点一下卡片直接唤醒。

## 下载

最新安装包（Android 8.0 / API 26 及以上）：

- **[下载 远程唤醒 v1.0.0 APK](https://github.com/love2057/wake-on-lan/releases/download/v1.0.0/wake-on-lan-v1.0.0.apk)**（约 11.75 MB）

安装时若提示「未知来源」，请在系统设置中允许安装未知应用。
APK 使用 Android Debug 证书签名，方便直接安装；如用于长期分发建议自建正式签名。

## 截图

| 首页（浅色） | 首页（深色） |
|---|---|
| ![首页浅色](screenshots/home-light.png) | ![首页深色](screenshots/home-dark.png) |

| 内网：IP + MAC | 外网：域名 + 端口 + IP + MAC |
|---|---|
| ![内网表单](screenshots/lan-filled.png) | ![外网表单](screenshots/wan-form.png) |

| 内网发送成功 · 自动保存 | 外网发送成功 |
|---|---|
| ![内网成功](screenshots/lan-success.png) | ![外网成功](screenshots/wan-success.png) |

| 超长域名卡片 · 端口固定可见 | 点击已保存卡片直接唤醒 |
|---|---|
| ![长域名卡片](screenshots/long-domain-card.png) | ![一键唤醒](screenshots/quick-wake.png) |

## 图标方案

默认采用 **01 脉冲环**（暖纸底 + 墨色开口圆环 + 朱红点，已做成自适应图标），另附 9 套候选，共 10 套：

![10 套图标方案](icons-preview.png)

| 编号 | 名称 | 编号 | 名称 |
|---|---|---|---|
| **01（当前默认）** | **脉冲环** | 06 | 开关 |
| 02 | 信号弧 | 07 | 折叠箭头 |
| 03 | 负形电源 | 08 | 极简 W |
| 04 | 方波脉冲 | 09 | 刻度环 |
| 05 | 破晓 | 10 | 魔术包矩阵 |

各方案 SVG / HTML 源文件在 `design/icons/`，渲染与预览步骤见 `design/icons/build_icons.sh`；默认图标资源在
`app/src/main/res/drawable/ic_launcher_foreground.xml` 与 `app/src/main/res/mipmap-anydpi-v26/`。

---

## 一、怎么用

| 场景 | 要填什么 | 实际发包行为 |
|---|---|---|
| **内网** | IP 地址 + MAC 地址 | 向 `IP:9` 发一份魔术包，同时向 `255.255.255.255:9` 广播一份兜底；任一目标发出即成功 |
| **外网** | 域名、端口号、IP 地址、MAC 地址 | 同时向 `域名:端口` 与 `IP:端口` 各发一份；域名解析失败不影响 IP 备用路径；端口默认 9 |

1. 选「内网 / 外网」，填好字段，点「发送魔术包」。
2. 发送成功后自动保存为常用设备并置顶，表单内容也会记住为「上次配置」。
3. 下次打开 App：表单自动回填上次配置，点主按钮即可；或直接点下方已保存卡片，整卡点击立即按该配置重发。
4. 卡片右侧可「载入到表单」修改，或删除（带确认框，防误删）。

### 输入规则与保存口径

- **MAC**：支持 `AA:BB:CC:DD:EE:FF`、`AA-BB-…`、`aabb.ccdd.eeff`、`AABBCCDDEEFF`、小写及含空格写法；统一规范化为大写冒号分隔。
- **IPv4**：严格四段 `0–255`，拒绝 `1.2.3.04` 这类前导零写法。
- **端口**：`1–65535`，默认 `9`。
- **域名**：容忍误粘贴的 `http://` / `https://`、路径、`:端口`、空格等，自动取出主机名。
- **错误提示**：逐字段中文提示；修改时实时校验，修正后自动消失；非法输入不发包、不保存。
- **自动保存**：按 `模式 + 规范化 MAC + 主目标` 去重，重复发送只更新并置顶；最多保存 20 条，超出淘汰最久未用。
- **修改配置**：同一设备的端口或备用 IP 改动后再次发送，会原地更新同一张卡片。
- **容错**：重启后恢复卡片列表与上次配置；损坏的本地「上次配置」不会把脏数据回填进表单。
- **旧结果清理**：载入卡片、切换内网/外网、手动编辑任一字段时，会清掉上一次发送结果条，避免误读。

## 二、协议口径

```
魔术包 = 6 字节 0xFF + 16 次重复的 6 字节目标 MAC = 102 字节
```

- 不支持 SecureOn 密码（本工具只发标准魔术包）。
- 内网目标列表：`IP:9` 在前，`255.255.255.255:9` 在后；IP 本身是 `255.255.255.255` 时自动去重。
- 外网目标列表：`域名:端口` 在前，`IP:端口` 在后；域名与 IP 相同时自动去重。
- 每个目标独立解析、独立发送，单个域名 DNS 失败或单个目标异常不会阻断其它目标。
- **UDP 没有回执**：「发送成功」只代表魔术包已从手机交给系统发出，不代表电脑一定已开机；电脑端需自行在 BIOS / 网卡驱动 / 系统里开启 Wake-on-LAN（通常还需关闭 Windows 快速启动）。
- 发送期间短暂持有 `WifiManager.MulticastLock` 提高 Wi-Fi 下广播成功率，结束后在 `finally` 释放。

## 三、界面与设计

- **配色**：暖纸白 `#F2F1ED` + 墨黑 + 暖灰，极少量朱红 `#C00000` 只做状态点；无绿色、无渐变、无动态取色；跟随系统深色模式。
- **排版**：系统 SansSerif 建立字阶，地址 / MAC / 端口用等宽字体；卡片标题里的端口固定宽度不参与压缩，长域名优先省略域名部分，端口始终可见。
- **交互**：分段模式切换、自定义输入下划线聚焦态、字段级错误、页面内结果条（成功朱红实心点 / 失败空心红环）、发送中禁用防连点、成功轻触觉反馈、删除确认对话框。
- **适配**：edge-to-edge 状态栏/导航栏/键盘 insets，表单可滚动；竖屏为主，横屏可用；系统字体放大 1.3 不破版。

## 四、权限与隐私

- 全部数据只存在本机 `SharedPreferences`（`wol_store.xml`），**不联网上报、不统计、不申请存储权限**。
- 仅声明 4 项普通权限：
  - `INTERNET`（发送 UDP 魔术包）
  - `ACCESS_NETWORK_STATE`
  - `ACCESS_WIFI_STATE`
  - `CHANGE_WIFI_MULTICAST_STATE`（发送期间短暂持有 MulticastLock）
- 无运行时危险权限申请；无自建 Service / Receiver / Provider。

## 五、工程结构

```
app/src/main/java/com/longge/wol/
├── MainActivity.kt            入口（edge-to-edge、深浅色状态栏图标、ViewModel 注入）
├── AppViewModel.kt            StateFlow 状态机：校验 → 发送 → 自动保存 / 上次配置 / 删除确认
├── core/                      纯 Kotlin 逻辑（无 Android 依赖，JVM 单测覆盖）
│   ├── MacAddress.kt Ipv4.kt WolPort.kt HostName.kt
│   ├── MagicPacket.kt WolTargets.kt DeviceProfile.kt WolRequest.kt
│   └── WolValidator.kt ProfileList.kt PacketSender.kt
├── data/
│   ├── LastUsed.kt            上次配置模型与纯逻辑校验（LastUsedRules）
│   ├── ProfileCodec.kt        org.json 编解码（脏数据按条容错）
│   └── ProfileStore.kt        SharedPreferences 持久化（commit 落盘）
├── net/UdpWolSender.kt        UDP 发送（Dispatchers.IO、广播、超时、MulticastLock、逐目标异常隔离）
└── ui/
    ├── Theme.kt               调色板 / 字阶 / WolTheme
    ├── Atoms.kt               品牌标记、脉冲图标、分段控件、主按钮、状态条
    ├── Field.kt               自定义输入字段
    ├── ProfileSection.kt      常用设备列表 / 卡片 / 空状态 / 删除确认对话框
    └── Screen.kt              单页主界面
app/src/test/java/com/longge/wol/   JVM 单测：core 10 个测试类 45 例 + data 1 个测试类 8 例，合计 53 例
design/icons/                       10 套图标 SVG / HTML 源、生成脚本、预览页
screenshots/                        README 所用界面截图
```

## 六、构建与测试

环境：JDK 17、Android SDK Platform 36、Build-Tools 36.0.0。Gradle Wrapper 会自动下载 Gradle 8.14.3。

```bash
# macOS / Linux
export JAVA_HOME=/path/to/jdk-17
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:testDebugUnitTest :app:assembleRelease
```

```bat
:: Windows
set JAVA_HOME=C:\path\to\jdk-17
set ANDROID_HOME=C:\path\to\android-sdk
gradlew.bat :app:testDebugUnitTest :app:assembleRelease
```

也可以直接用 Android Studio 打开工程，缺少 `local.properties` 时由 IDE 自动生成 SDK 路径。
Release 产物：`app/build/outputs/apk/release/app-release.apk`（release 构建当前复用 debug 签名，可直接安装）。

## 七、质量验证

- **JVM 单元测试 53 例全部通过（0 失败 / 0 跳过）**：魔术包 102 字节逐字节序列、MAC 全格式与非法输入、IPv4 / 端口 / 域名清洗、LAN 与 WAN 目标列表及去重、魔术包请求、设备去重与 20 条淘汰、Profile 编码往返、脏数据 / 损坏 lastUsed 容错。
- **独立验收两轮通过**：干净安装、构建与签名核对、真实 UDP 抓包、重启持久化、深色模式、键盘遮挡、字体缩放、横屏、超长输入。
- **真实 UDP 实测**：内网发送、外网域名路径、外网备用 IP 路径、点击已保存卡片直发等场景合计捕获 20 个真实 UDP 包，全部为 102 字节且通过 `6×0xFF + 16×MAC` 逐字节校验；全部目标失败时 0 包、不保存、不崩溃。

## 八、已知限制

1. UDP 无回执，发送成功不等于电脑一定被唤醒；不同路由器/交换机的广播与端口转发行为需自行确认。
2. 外网模式要求路由器已配置好 UDP 端口转发（指向内网广播地址或目标机），并建议搭配 DDNS 域名使用。
3. 不支持 SecureOn 密码、IPv6、定时唤醒、批量唤醒；一次只发当前表单或当前卡片对应的一台设备。
4. APK 当前为 debug 签名；深色模式只跟随系统，没有手动开关；横屏为可用而非专门排版。
5. 图标默认 01，切换其它候选需要替换自适应图标资源后重新构建；候选源文件均已保留。

## 九、版本

- **v1.0.0**（2026-12-16，versionCode 1）：首发。内网 / 外网魔术包发送、字段级校验、发送成功自动保存与置顶、整卡一键唤醒、重启恢复上次配置、深色模式、10 套图标方案。
