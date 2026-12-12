# Shizuku（Android 17 兼容 · 精简版）

基于 [RikkaApps/Shizuku](https://github.com/RikkaApps/Shizuku) **v13.6.0** 源码修改：一方面修复 Android 17（API 37）上的授权问题，另一方面按「只做无线调试启动」的思路大幅裁剪功能与界面。

- 版本名：`13.6.2-android17`
- versionCode：`130702`
- compileSdk / build-tools：37 / 37.0.0，targetSdk：36，minSdk：24，NDK：r29（29.0.14206865）
- 仅构建 `arm64-v8a`，语言仅 `values` + `values-zh-rCN`

## 下载与安装

[Release](https://github.com/lhj3432/Shizuku/releases) 中的 APK 为自签名（`CN=Shizuku, OU=Custom Build`），**与官方版签名不一致**，安装前需先卸载官方 Shizuku 及其配对的授权应用。

- 仅支持 64 位 ARM 设备（arm64-v8a）
- 启动方式仅保留「无线调试」，需 Android 11 及以上
- 适配 Android 17：无需额外设置，直接授权即可

## 一、Android 17 兼容修复

Android 17 为虚拟设备支持调整了 `IPackageManager` / `IPermissionManager` 的接口签名，Shizuku 内置的按旧 AIDL 预编译的隐藏 API 桩（`rikka.hidden`）调用对不上系统服务，表现为「授权应用管理」列表为空、新授权申请静默失败（上游 issue #2180）。

1. 新增 `common/.../util/PackageManagerCompat.java`：改用系统自带的 `ApplicationPackageManager` 客户端类完成包查询与权限授予/撤销（它的签名永远与当前系统一致），并按「隐藏 API → 公共 API → 旧桩 → `pm` 命令」多级回退。
2. 服务端 `ShizukuService`、`BinderSender`、`ShizukuConfigManager`、`ShizukuUserServiceManager` 的包名/权限调用全部改走该兼容层，覆盖应用列表、授权计数、授权/撤销、客户端绑定校验。
3. 编译目标升到 compileSdk 37 / build-tools 37 / NDK r29。

> targetSdk 保持 36。Android 17 从 targetSdk 37 起强制「本地网络保护」，会封锁 mDNS 与局域网 socket，导致无线调试配对检测不到端口，因此这里刻意不升 targetSdk。

## 二、本轮精简改造

**启动方式**

- 移除终端授权（rish / shell 相关代码、`moe.shizuku.shell` 模块与依赖）
- 移除「通过连接电脑启动」（`adb` 电脑端启动流程及相关文案）
- 移除 root 启动选项、`su` 提权分支与对应 `LaunchMethod` 取值
- 仅保留「无线调试」与系统已授权应用直接启动两条路径

**界面**

- 移除右上角菜单入口及整个菜单框架；原「关于」对话框内容改为首页列表最后一块
- 关于块内嵌应用图标、名称、版本号与源码链接，右侧提供「设置」文字入口
- 关于块右侧不再显示灰色说明文字
- 首页底部「了解 Shizuku」引导块已删除
- 状态卡片内嵌操作按钮：运行中显示「停止」（二次确认后退出），未运行显示「启动」并直接调起无线调试启动流程
- 无线调试卡片只保留「配对」与「分步骤指南」，两者并排、配对在左；不再重复放置启动按钮
- 修复从「应用管理」返回首页时「已授权 N 个应用」数字不刷新的问题
- 修复点击右上角设置图标闪退（设置页组件栈由第三方 preference 库改为 AndroidX 原生 `ListPreference` / `SwitchPreferenceCompat`）

**设置**

- 语言设置项整体移除：不再提供语言切换，界面语言完全跟随系统
- 移除「黑色夜间主题」开关，设置页仅保留「深色主题」（跟随系统 / 浅色 / 深色）与「使用系统取色」两项
- 打包时过滤语言资源：仅保留 `values`、`values-zh-rCN`，剔除上游 60 余种语言包，包体约 2.3 MB → 1.8 MB

**其他**

- 移除 `material-preference`、`simplemenu-preference`、libsu 等不再使用的依赖
- 清理无引用布局、drawable、字符串、尺寸与工具类（`FixedAlwaysClipToPaddingEdgeEffectFactory`、若干通知常量等）
- release 保持 `minifyEnabled` + `shrinkResources`，仅启用 v2 签名

## 三、编译

```bash
git clone <this repo>
cd Shizuku

# 指定 SDK 路径
echo "sdk.dir=/path/to/android-sdk" > local.properties

# 可选：自定义签名；不配置则回落到 debug 签名
cat > signing.properties <<PROPS
KEYSTORE_FILE=/absolute/path/to/signing.jks
KEYSTORE_PASSWORD=your-password
KEYSTORE_ALIAS=your-alias
KEYSTORE_ALIAS_PASSWORD=your-password
PROPS

./gradlew :manager:assembleRelease
```

产物：`manager/build/outputs/apk/release/shizuku-v13.6.2-android17-release.apk`

需要的 SDK 组件：platform-tools、platforms;android-37.0、build-tools;37.0.0、ndk;29.0.14206865；JDK 21。

## 四、版本记录

### 13.6.2-android17（130702）

- 无线调试卡片「配对」按钮移到「分步骤指南」左侧并排显示，移除卡片内重复的启动按钮
- 移除设置页「黑色夜间主题」开关及其主题叠加逻辑
- 版本号递增，README 重写

### 13.6.1-android17（130701）

- 修复 Android 17 授权应用管理为空、授权失败
- 移除终端 rish、连接电脑启动、root 启动
- 移除语言切换（跟随系统），仅打包 `values` + `values-zh-rCN`
- 移除右上角菜单与「了解 Shizuku」引导块，关于内容移至首页底部
- 状态卡片内嵌启动 / 停止按钮，设置入口移至关于块右侧
- 修复设置页闪退、应用管理返回后授权计数不刷新

## 说明

- 签名与本仓库产物无关，自行生成的签名与原版不同，覆盖安装前需先卸载官方版本。
- `api/` 目录为上游 `Shizuku-API` 子模块内容，已内联到本仓库，便于直接编译。
- 本项目仅面向中文用户，未做多语言适配。

## License

沿用上游 Apache License 2.0，见 `LICENSE`。
