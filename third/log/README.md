# :third:log

业务模块添加 `implementation(project(':third:log'))`，导入 `com.wellcherish.wellcameracontrol.third.log.WLog`。在每个使用日志的进程的 `Application.onCreate()` 中先调用 `WLog.initialize(this)`，再记录业务事件。

```kotlin
WLog.d("Camera", "正在连接设备")
WLog.i("Camera", "连接成功")
WLog.w("Camera", "连接超时")
WLog.e("Camera", "设备连接失败")
```

日志通过 Tencent Mars Xlog 异步写入应用私有目录 `files/wlog/<进程名>/logs`。可调试应用记录 DEBUG 及以上级别并输出到 Logcat，其他构建记录 INFO 及以上级别。业务方负责在写入前对消息脱敏。
