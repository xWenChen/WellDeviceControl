# WellCameraControl Compose 路由技术方案

## 一、模块层级图

实线表示依赖，虚线表示构建期生成或提供索引。`camera:contract` 和 `camera:ui` 是示例模块名。三种方案共享契约与页面分离的结构，方案 C 使用第三方注解及处理器。

```mermaid
flowchart TB
    App["app · 安装路由表和创建导航宿主"]
    Caller["调用方 feature"] --> Contract["camera:contract · 参数、结果、稳定路径"]
    Caller --> Runtime["third:router · 分发、拦截与结果协议"]
    App --> Camera["camera:ui · 页面入口与生成的模块表"]
    App --> Runtime
    Camera --> Contract
    Camera --> Runtime
    Camera --> Ann["router:annotations · 页面声明"]
    Processor["router:processor · KSP"] --> Ann
    Processor -.-> Camera
    Camera -.-> Merge["可选 Gradle 聚合任务 · 按 variant 合并索引"]
    Merge -.-> App
```

## 二、初始化时序图

```mermaid
sequenceDiagram
    participant K as 业务模块 KSP
    participant F as 业务模块
    participant G as app 构建
    participant A as MainActivity
    participant H as Compose 导航宿主
    K->>F: 校验声明，生成参数绑定和模块路由表
    alt 显式安装模块
        G->>F: 编译对各模块生成表的直接引用
    else 全自动安装模块
        F-->>G: 提供当前 variant 的路由索引
        G->>G: 校验跨模块冲突，生成 AppRoutes
    end
    A->>H: 创建当前窗口的宿主
    H->>H: 安装路由表，建立目的地与 URI 索引
    H->>H: 绑定或恢复返回栈与待交付结果
    H->>H: 显示恢复条目或处理首次启动入口
```

## 三、路由调用与返回结果时序图

```mermaid
sequenceDiagram
    actor C as 调用页
    participant R as Router
    participant I as 拦截器链
    participant H as 导航宿主
    participant P as 目的地
    alt 字符串入口
        C->>R: page(uri).goForResult(PresetResultContract)
        R->>R: 匹配模板并构造 PresetArgs
    else 类型化入口
        C->>R: page(CameraRoutes.Preset).withParam { ... }.goForResult()
        R->>R: 查找同一目的地绑定
    end
    alt 路径未知或参数非法
        R-->>C: NotFound 或 InvalidArgs
    else 请求有效
        R->>I: 执行全局及页面拦截器
        alt 拒绝或重定向
            I-->>R: Deny 或 Redirect
            R->>R: 拒绝时结束，重定向时沿用请求 ID 重新分发
        else 放行
            R->>H: 记录调用页实例和请求 ID
            H->>P: 按展示与动画策略打开目的地
            P->>H: 提交结果，或由用户关闭
            H->>H: 保存完成或取消状态，再移除目的地
            H-->>C: 按请求 ID 交付结果
        end
    end
```

## 四、方案选择

| 方案 | 宿主与注册方式 | 适用条件 | 主要成本 |
| --- | --- | --- | --- |
| A．Navigation Compose + KSP | NavHost 管理返回栈，每个模块自动生成目的地注册函数 | 全屏和 Dialog 居多，希望保留自有路由协议 | 需要明确 Sheet 如何入栈、关闭与恢复 |
| B．Navigation 3 + KSP | 应用持有返回栈，KSP 生成 entry 注册 | Sheet 和 Dialog 经常叠加，要求自定义返回、动画或多层展示 | 应用负责条目身份、场景策略和状态恢复 |
| C．Compose Destinations + 薄适配层 | 使用第三方注解、KSP 和导航图，应用补充统一分发 | 交付速度优先，接受库的页面声明与图结构 | 需要核对版本兼容性，避免重复维护 URI 定义 |

**项目建议选 A 起步。** 现有文件清单中包含 `third/router` 和 `core/debugtool/router`。前者可承载运行时协议，后者可作为路由调试能力的接入位置。用“相机详情打开预置位选择器，选中后返回预置位 ID”验证一条完整流程。若产品一开始就要求连续叠加 Sheet、独立恢复每层并统一处理返回手势，优先选 B。

### A．Navigation Compose 管理返回栈

Navigation Compose 自 2.8.0 起支持可序列化的类型化目的地。KSP 为全屏页面生成 `composable<T>` 注册，为 Dialog 生成 `dialog<T>` 注册，并通过 `toRoute<T>()` 还原参数。业务调用可以直接传参数对象，外部 URI 通过生成的匹配器转换成同一对象。[Android 类型安全导航](https://developer.android.com/guide/navigation/design/type-safety)

下面是拟议的页面声明签名。参数、结果与页面在实际项目中分别定义，示例省略函数实现。

```kotlin
@Serializable
data class PresetArgs(val cameraId: Long, val channel: Int = 1)

@Serializable
data class PresetResult(val presetId: Long)

@RoutePage(
    path = CameraPaths.Preset,
    presentation = Presentation.Dialog,
    interceptors = [CameraAccessInterceptor::class],
    transition = TransitionPreset.Default,
)
@Composable
fun PresetPage(args: PresetArgs, result: ResultSender<PresetResult>)
```

KSP 可从函数签名推导参数类和结果类，省去注解内重复的 `argsClass` 和 `resultClass`。约定每个类型化目的地使用独立参数类型，无参目的地使用可序列化的 `data object`，无需结果的页面省略 `ResultSender`。只给能够独立打开的页面入口加注解，内部 UI 组件继续接收数据和事件。

| 声明 | 宿主行为 |
| --- | --- |
| FullScreen | 注册普通页面，对进入、退出和返回分别应用动画策略 |
| Dialog | 使用 Dialog 目的地。窗口宽度、遮罩、关闭行为与窗口动画交由 Dialog 宿主 |
| ActionSheet | 提供统一的 Sheet 宿主或自定义导航目的地。若关闭上层页面后需要恢复 Sheet，应给 Sheet 独立条目、实例 ID 和可恢复参数 |
| interceptors | 为每条路由生成有序标识，运行时通过工厂或依赖注入获取支持挂起检查的拦截器 |
| transition | 映射到相应宿主支持的动画；生成阶段报告不支持的展示与动画组合 |

### B．Navigation 3 显式管理条目

保持 A 的注解与调用协议，把生成目标换成 Navigation 3 的 entry 注册。导航时将可恢复的 key 加入栈，由 `NavDisplay` 和场景策略决定显示哪些条目。Navigation 3 支持应用控制返回栈，也支持一个场景显示多个目的地。[Android Navigation 3](https://developer.android.com/guide/navigation/navigation-3)

例如返回栈为 `[CameraDetail#17, PresetPicker#18]` 时，Sheet 场景同时绘制底层详情和顶层选择器。再次打开相同参数的选择器时分配新实例 ID，这样两个条目的 UI 状态和结果接收方可以区分。应用需明确叠层顺序、可见条目、状态保存与返回动画；这些也是选 B 前需要评估的维护成本。

### C．Compose Destinations 复用现成代码生成

使用库提供的页面注解、类型化 direction、导航图和结果传递能力。应用层维护 `Router.page(uri).go()`，把稳定路径转换成库生成的 direction，并在提交导航前执行拦截器。内部类型化入口也走相同的拦截逻辑。若采用库本身的深链约定，尽量复用其声明，避免两份路径表产生差异。[Compose Destinations](https://github.com/raamcosta/compose-destinations)

引入前核对项目所用 Kotlin、KSP、Navigation Compose 与目标库版本，并确认该版本对 Bottom Sheet 和跨模块结果的支持。若仍需自定义生成器来实现大部分页面声明，方案 A 的依赖关系更简单。

## 五、公共协议与边界

### 参数、策略和实例的归属

`@Serializable` 参数描述本次打开的业务对象，例如相机 ID、通道号。默认展示形式、拦截器和动画放在目的地声明中。请求 ID、来源条目 ID 和完成状态属于单次调用。页面确实支持多种形式时，可以声明允许的展示集合，再由调用方选择覆盖值。

### 字符串到参数的映射

以模板 `/cameras/{cameraId}/preset` 为例，输入 `/cameras/42/preset?channel=2` 生成 `PresetArgs(cameraId = 42L, channel = 2)`。先按路径段匹配，再对每段解码一次。路径占位符绑定同名必填字段，查询参数缺省时沿用 Kotlin 默认值。数值溢出、必填字段缺失和重复标量查询参数返回 `InvalidArgs`。建议第一版只支持标量和枚举，复杂业务数据通过 ID 查询。

### 拦截与结果

字符串、类型化调用及外部深链进入同一个分发入口。执行顺序为参数校验、全局拦截、页面拦截、提交导航。拦截器返回 Allow、Deny 或 Redirect。重定向保留请求归属并检测循环。调试记录路由模板、来源实例、展示形式与结果状态，避免记录原始 URI 或完整参数。

结果以 `callerEntryId + requestId` 定位，区分 Completed、Cancelled 和 Failed。系统返回、下滑和点击遮罩进入同一取消逻辑，重复关闭只完成一次。可提供挂起式调用，但进程重建会销毁原协程。若需恢复，须持久化待交付结果，让调用页恢复后按请求 ID 接收和确认消费。会触发设备操作的结果按请求 ID 保证幂等。

类型化调用可以让生成器暴露绑定参数与结果的目的地描述符。字符串调用直到运行时才确定目的地；若调用方需要具体结果类型，建议同时传入由生成器提供的结果契约，匹配成功后先校验契约，再打开页面。

## 六、KSP 自动注册的实施顺序

1. **模块内收集。** 通过 `SymbolProcessorProvider` 创建处理器，用 `getSymbolsWithAnnotation()` 读取页面声明。校验函数可见性、Compose 注解、参数和结果签名、序列化支持、占位符和模块内重复路径。每个页面生成绑定，每个模块生成一份公开的模块表。单页面绑定可作为 isolating 输出，收集所有页面的模块表作为 aggregating 输出，关联对应源文件。[KSP 增量处理](https://kotlinlang.org/docs/ksp-incremental.html)
2. **显式安装模块。** 由 app 引用各模块生成的表。新增页面自动进入模块表，只有新增业务模块时才需要补一处引用。安装阶段检查跨模块重复路径，报告冲突双方的来源。
3. **按需增加全自动聚合。** 各模块按构建 variant 发布索引，包含模块表限定名、路径模板和来源。app 的 Gradle 任务消费匹配 variant 的索引，校验冲突并生成直接引用各模块表的 AppRoutes，将其接入对应编译任务。这样可以把跨模块冲突提前到构建期，也无需假设 app 的 KSP 能遍历依赖模块的源函数。
4. **确定匹配优先级。** 将 `/cameras/{id}` 与 `/cameras/{name}` 视为等价模板并报错。对 `/cameras/new` 与 `/cameras/{id}` 可以约定固定路径段优先，并在 URI 入口和调试工具中共用同一规则。
5. **核对 R8 入口。** 生成代码直接引用页面、拦截器工厂和具体 serializer。路由分发本身通常无需整包保留。若增加按类名反射、运行时发现或多态序列化，按实际入口评估库的 consumer rules。

## 七、面向调用方的链式接口

chenenyu/Router 的调用步骤是创建请求、添加参数、执行跳转。原库使用 `Router.build(path)`、`with(key, value)` 和 `go(context)`，也支持 requestCode 和状态回调。本项目沿用链式结构，将入口命名为 `page`，用 Kotlin 接收者 lambda 配置参数，由绑定当前窗口的 Router 实例提供宿主。以下 `Router` 表示该实例；组件从宿主取得实例，在点击事件所属的协程中执行终结调用。[chenenyu/Router 基本用法](https://github.com/chenenyu/Router#基本用法)

```kotlin
// 内部业务调用。CameraRoutes.Preset 携带参数和结果类型。
val status = Router.page(CameraRoutes.Preset).withParam {
    cameraId = selectedCameraId
    channel = selectedChannel
}.go()

// 动态字符串调用。显式类型让编辑器能补全 lambda 内的字段。
val outcome = Router.page(CameraPaths.Preset).withParam<PresetParam> {
    cameraId = selectedCameraId
}.goForResult(PresetResultContract)

// 已经带齐参数的外部 URI。
val deepLinkStatus = Router.page(incomingUriString).go()
```

**普通字符串无法让 Kotlin 推导页面专属的 PARAM。** 即使传入字符串字面量，KSP 生成的运行时路由表也无法改变 Kotlin 的调用点类型推导。要精确写成 `.withParam { cameraId = … }`，推荐第一种写法；要保留纯字符串和强类型接收者，使用第二种写法。即使当前只有一个页面，也应保留该区分，避免添加第二个页面时出现重载歧义。

| 接口契约 | 行为 |
| --- | --- |
| `page(key: RouteKey<P, R>): TypedRequest<P, R>` | key 声明稳定路径、参数配置器类型及结果契约；调用方只依赖契约模块 |
| `TypedRequest<P, R>.withParam(block: P.() -> Unit)` | 返回配置后的同型请求；多次配置按声明顺序执行 |
| `page(path: String): PathRequest` | 接受注册模板或具体 URI；模板调用可在 DSL 中补齐占位字段 |
| `PathRequest.withParam<P>(block: P.() -> Unit)` | 返回配置后的 PathRequest；用 inline reified 薄封装记录 P 的类型与配置操作，匹配后核对配置器类型才执行 block |
| `suspend go(): RouteStatus` | 等待拦截与入栈提交，返回 Opened 或具体失败原因；不等待用户关闭页面 |
| `suspend goForResult(): RouteOutcome<R>` | 类型化请求从 key 取得结果契约；字符串请求采用带 `ResultContract<R>` 参数的重载，在入栈前校验 |

**参数构造规则。** `P` 是可写的配置器，如 `PresetParam`；页面实际接收不可变的 `@Serializable PresetArgs`。首版在契约模块手写配置器和 key，业务模块 KSP 负责页面绑定，避免调用方为了访问 UI 模块生成的类型而反向依赖 UI。配置器记录各字段是否已设置；生成绑定先读取具体 URI 中提供的字段，再依次应用 DSL 设置。查询参数允许显式覆盖，具体路径段中的身份字段若与 DSL 冲突则返回 InvalidArgs。注册模板仅提供字段名。最后检查必填项，一次性构造 Args；缺省字段与 Args 构造器共用契约模块的默认值。无论哪种入口，每次执行都创建新配置器。

## 八、据此生成代码的实施流程

首版按方案 A 和显式模块安装实施。方案 B、C 保留为替代设计。建议逐步生成下列交付物，每步均可通过源码、调用点和依赖关系进行静态核对。

| 顺序 | 交付物 | 实施要求和验收点 |
| --- | --- | --- |
| 1 | 契约与注解 | 在公共 API 中定义 RouteKey、ResultContract、状态与结果类型。在业务 contract 定义 PresetArgs、PresetParam、PresetResult、PresetResultContract 和 CameraRoutes.Preset。页面注解增加必填的 key 类型引用，例如 `key = PresetKey::class`；PresetKey 为实现 RouteKey 的 object，CameraRoutes.Preset 引用同一对象。路径常量由注解和 key 共享。 |
| 2 | 请求构建器 | 实现第七节两种 page 重载，将配置操作存入新的请求对象；构建请求不触发导航。终结时才解析模板或 URI、核对 P 和结果契约、应用 DSL 并构造 Args。显式区分未知路径、参数不合法、契约不匹配、宿主不可用、拦截拒绝。 |
| 3 | 处理器与生成物 | 实现并注册 KSP 的 SymbolProcessorProvider，业务 UI 模块通过 ksp 配置引用处理器。校验 key 对应的 Args、配置器和结果类型与页面声明一致；为此让 RouteKey 的契约同时暴露 Args 类型标记或 serializer。生成页面绑定、URI 字段转换与模块表，直接调用页面函数。在编译诊断中指出有问题的声明和字段。 |
| 4 | 初始化与导航宿主 | app 安装模块表并检查冲突，在窗口内创建 Router 并绑定 NavHost；向页面提供同一窗口的实例。所有入口走相同拦截链，在主线程提交导航。首版 Sheet 使用独立导航条目并关联宿主；用户关闭操作统一完成该条目。 |
| 5 | 结果与生命周期 | 在提交前记录调用条目和请求 ID；提交失败时清理登记。实现完成、取消、重定向、调用方离栈和进程恢复；恢复走待消费结果入口。重复关闭只完成一次，协程取消继续传播。 |
| 6 | 接入与静态验收 | 对照第七节三个调用逐一追踪到同一绑定；核对错误配置器不会执行 lambda、必填缺失不会入栈、同路径两个实例的结果分别交付。核对全屏、Dialog、Sheet 的注册分支、返回路径、动画策略、脱敏日志和 R8 直接引用。遵守仓库规则，编译与运行由开发者手动进行。 |

后续若要求新增业务模块后连 app 安装代码也自动更新，再实施第六节的 Gradle 聚合。上述公共调用接口可继续沿用。

## 参考与核对范围

页面声明和按路由发起请求的交互形式参考 [chenenyu/Router](https://github.com/chenenyu/Router)。用户提供的[注解处理文章](https://xwenchen.github.io/post/A85ED138561142DBBFA335CE35A4289B.html)本次未能读取，处理器设计依据 KSP 官方文档。本文为架构设计，项目侧仅核对了文件清单，尚未验证依赖版本或运行兼容性。
