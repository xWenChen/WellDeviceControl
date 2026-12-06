# Xlog 的 native 方法通过 JNI 符号绑定，配置对象由原生层按字段名读取。
-keep class com.tencent.mars.xlog.Xlog { native <methods>; }
-keep class com.tencent.mars.xlog.Xlog$XLogConfig { <fields>; }
-keep class com.tencent.mars.xlog.Xlog$XLoggerInfo { <fields>; }
