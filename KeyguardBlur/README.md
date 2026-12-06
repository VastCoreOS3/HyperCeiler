# 数据显示增强 · 独立 LSPosed 模块

把 HyperCeiler「其他 → 数据显示」这一组功能（控制中心亮度/音量条上方的百分比数值）单独做成一个可独立安装的 LSPosed 模块，不依赖 HyperCeiler 本体、不依赖 Miuix 界面库、也不做任何系统版本准入判断。

## 安装与启用

1. 安装 APK（`数据显示增强-1.0.0.apk`）。
2. LSPosed → 模块 → 启用「数据显示增强」。
3. 作用域勾选 **系统界面（com.android.systemui）**（默认已包含 `miui.systemui.plugin`，可保留）。
4. 重启手机，或在 LSPosed 中重启「系统界面」进程。
5. 打开模块图标（或 LSPosed 里的「设置」）可开关亮度值 / 音量值显示；改完同样需要重启系统界面进程。

## 与 HyperCeiler 版本的差异

| 项 | HyperCeiler | 本模块 |
| --- | --- | --- |
| 百分比样式 | 关闭 / 内联 / 显式 三档 | 固定「内联」 |
| 版本准入 | 有 `isVersionListed` 门槛 | 无，任何版本都加载 |
| 界面依赖 | Miuix + Preference | 纯系统控件，单页 |
| 配置来源 | HyperCeiler 主 SharedPreferences | 自己的 `config.xml`（`getRemotePreferences("config")`） |
| 主体代码 | 590 行 `VolumeOrQSBrightnessValue.kt` | 同文件，逐字搬入，只改 import 与包名 |

功能内部的 HyperOS 3 / 4 分支判断（`isMoreHyperOSVersion(3f)`、`isMoreAndroidVersion(36)`）全部保留，因为那是布局与字段名差异，不是准入限制。

## 工程结构

```
DataDisplay/
├── build.gradle.kts              # AGP 9.5.1，Kotlin 版本钉在 2.4.10（EzHookTool 编译版本）
├── settings.gradle.kts
├── keystore/datadisplay.jks      # 固定签名，保证后续版本可覆盖安装
└── app/
    ├── build.gradle.kts          # compileSdk 37 / minSdk 35，libxposed 用 compileOnly
    └── src/main/
        ├── AndroidManifest.xml
        ├── resources/META-INF/xposed/
        │   ├── module.prop       # minApiVersion=101 / targetApiVersion=102
        │   ├── java_init.list    # 入口类
        │   └── scope.list        # com.android.systemui、miui.systemui.plugin
        ├── res/values/strings.xml
        └── java/io/github/vastcoreos/datadisplay/
            ├── DataDisplayModule.kt      # 入口：环境初始化 + 安装 Hook
            ├── SettingsActivity.kt       # 极简设置页
            ├── hooks/DataDisplayHooks.kt # 功能主体（原 VolumeOrQSBrightnessValue）
            └── util/                     # Prefs / Log / DeviceCompat / SupportSV / ResourceView / Blur
```

## 关键实现

- **入口**：`DataDisplayModule` 继承 `io.github.libxposed.api.XposedModule`，在 `onModuleLoaded` 调 `EzXposed.initOnModuleLoaded`，在 `onPackageReady`（`com.android.systemui`）调 `EzXposed.initOnPackageReady`，再用 `EzXposed.onTargetReady { }` 安装 Hook。
- **Hook 点**：`com.android.systemui.shared.plugins.PluginInstance$PluginFactory#createPluginContext`。命中 `ComponentName("miui.systemui.plugin", "miui.systemui.controlcenter.MiuiControlCenter")` 时，用返回 `ContextWrapper` 的 ClassLoader 去安装数值 Hook——因为要改的 View 属于控制中心插件 APK，不是 SystemUI 自己的类。
- **字段兼容**：插件实例上的组件名字段，HyperOS 4 叫 `componentName`，HyperOS 3 及以前叫 `mComponentName`，两个都读。
- **配置**：`Prefs.attach(getRemotePreferences("config"))` 失败时不影响功能，直接走默认值（启用、亮度、音量均开）。

## 构建

CI 工作流在仓库分支 `datadisplay-module` 的 `.github/workflows/datadisplay.yml`（macos-latest + JDK 25 + `assembleRelease`），推送该分支即自动出包：

```
gh run download <run-id> --repo VastCoreOS3/HyperCeiler -D out
```

本地构建需要 Android SDK 37 与 JDK 25：

```
./gradlew assembleRelease
```

## 已知限制

- 只实现「内联」样式；HyperCeiler 的「显式」样式走 `NewBrightnessPct` / `NewShowVolumePct`，未包含。
- 配置在进程内是 `lazy` 读取的，改开关后必须重启系统界面进程。
- 超级音量（`ro.vendor.audio.volume_super_index_add`）与高级材质背景相关的分支按原逻辑保留，非 HyperOS 设备上这些调用会被静默跳过。