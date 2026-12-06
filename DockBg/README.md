# 锁屏按钮模糊 · 独立 LSPosed 模块

把 HyperCeiler「锁屏 → 锁屏按钮背景模糊 / 使用高级材质 / 背景颜色 / 背景半径」这一组功能单独做成独立模块，不依赖 HyperCeiler 本体与 Miuix，不做系统版本准入。

## 安装与启用

1. 安装 `锁屏按钮模糊-1.0.0.apk`。
2. LSPosed → 模块 → 启用「锁屏按钮模糊」。
3. 作用域勾选 **系统界面（com.android.systemui）**。
4. 重启手机，或 LSPosed 里重启系统界面进程。
5. 点模块图标可调：启用 / 模糊开关 / 使用高级材质 / 背景颜色 / 背景半径（10–60 dp）。
6. 锁屏需要有默认主题，且按钮区域有图标才看得到效果。

## 两条实现路径（按系统版本自动选择）

- **HyperOS < 2.0.200**：Hook `com.android.keyguard.injector.KeyguardBottomAreaInjector#updateLeftIcon / updateRightIcon`，直接改 `mLeftButton` / `mRightButton` 的背景。
- **HyperOS ≥ 2.0.200**：锁屏快捷按钮搬进了 AOD 插件（`com.miui.aod` 的 `ShortcutPluginImpl`）。Hook `PluginInstance$PluginFactory#createPluginContext`，命中该插件后拿插件 ClassLoader 钩 `com.miui.keyguard.shortcuts.controller.ShortcutViewLayoutController#updateShortcutView`。

判断依据是 `ro.mi.os.version.code` 与 `ro.mi.os.version.incremental` 的第三段，非 MIUI 设备走第一条路径。

## 两种模糊方式

- 关闭「使用高级材质」：`ViewRootImpl#createBackgroundBlurDrawable` 造真模糊 Drawable，包成 `LayerDrawable` 按半径内缩，作为按钮背景。
- 开启「使用高级材质」：调 View 的私有方法 `setMiViewBlurMode(1)` / `setMiBackgroundBlurMode(1)` / `setMiBackgroundBlurRadius(100)` / `addMiBackgroundBlendColor(color, 101)`，并用 `Outline` 把按钮裁成圆形。

背景颜色同时用于：混合色、以及按钮图标深浅判断（`isBottomIconRectIsDeep`）。

## 工程结构

```
KeyguardBlur/
├── build.gradle.kts / settings.gradle.kts     # AGP 9.5.1 + 内置 Kotlin
├── keystore/datadisplay.jks                   # 固定签名
└── app/src/main/
    ├── resources/META-INF/xposed/{module.prop,java_init.list,scope.list}
    └── java/io/github/vastcoreos/keyguardblur/
        ├── KeyguardBlurModule.kt   # 入口 + 路径选择 + 插件 Hook
        ├── SettingsActivity.kt     # 极简设置页
        ├── hooks/BlurButton.kt     # 主体：KeyguardBottomAreaInjector 路径
        ├── hooks/AodBlurButton.kt  # 主体：AOD 插件 ShortcutViewLayoutController 路径
        └── util/                   # Prefs / Log / DeviceCompat / MiBlur / BlurDrawable
```

## 构建

分支 `keyguard-blur` 上的 `.github/workflows/keyguardblur.yml`（macos-latest + JDK 25 + `assembleRelease`），推送即出包：

```
gh run download <run-id> --repo VastCoreOS3/HyperCeiler -D out
```

## 已知限制

- 只实现锁屏按钮这一组；同一页的「隐藏屏幕底部解锁提示」「锁屏时隐藏状态栏」不包含。
- 配置在进程内 `lazy` 读取，改完必须重启系统界面进程。
- 非默认主题、或锁屏按钮被主题替换时可能看不到效果。
