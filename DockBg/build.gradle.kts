plugins {
    id("com.android.application") version "9.5.1" apply false
    // 只为把 Kotlin 版本固定到 2.4.10（EzHookTool 1.3.0 的编译版本），由 AGP 9 内置 Kotlin 使用
    id("org.jetbrains.kotlin.android") version "2.4.10" apply false
}