# 类型安全导航可通过 Kotlin 单例查找首页路由的生成序列化器。
-keepclassmembers,allowoptimization class com.wellcherish.welldevicecontrol.feature.home.route.HomeRoute {
    public static final com.wellcherish.welldevicecontrol.feature.home.route.HomeRoute INSTANCE;
    public kotlinx.serialization.KSerializer serializer();
}

# 清单组件由平台默认规则处理；Xlog 的 JNI 成员由 third:log 的 consumer rules 保留。
