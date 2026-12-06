# 模块入口类通过 LSPosed 反射实例化，必须保留
-keep class io.github.vastcoreos.datadisplay.DataDisplayModule { *; }
-keep class io.github.vastcoreos.datadisplay.hooks.** { *; }
