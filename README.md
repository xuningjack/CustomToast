# Custom Toast

应用内的自定义 Toast。界面用 Kotlin 和 Jetpack Compose 写成，提示卡片画在当前窗口里，而不是系统 `Toast` 上。

2014 年的界面只是一个按钮。现在的界面在 Android 17 模拟器上跑起来是这样：

| 初始界面 | 长提示 |
| --- | --- |
| ![初始界面](docs/screenshots/main.png) | ![Hello world](docs/screenshots/toast-long.png) |

| 短提示 | 多行 | 深色 |
| --- | --- | --- |
| ![aaaa](docs/screenshots/toast-short.png) | ![多行](docs/screenshots/toast-multiline.png) | ![深色](docs/screenshots/toast-dark.png) |

原来的效果图还在 [image/0.jpg](image/0.jpg)。

## 为什么不能再继承 Toast

旧实现继承 `android.widget.Toast`，调用 `setView()` 换上自定义背景。这在现在的主流设备上不会再画出那张卡片：

- API 30 起 `Toast.setView()` 被废弃。应用在后台时，自定义 Toast 直接不显示。
- 目标版本为 API 31（Android 12）或更高时，前台的自定义 Toast 也会被系统换成标准文字模板。
- 本工程 `targetSdk` 是 37。如果继续走 `setView()`，Android 12 到 17 上只能看到系统样式。

所以 `CustomToast` 只保存要显示的文字，`CustomToastHost` 在 Compose 树的最上层把卡片画出来。样式、时长和线程都由应用自己控制，不依赖系统是否还允许自定义 Toast。

后台自定义 Toast 是平台明确拿掉的能力。这个应用只在自己的窗口里提示。进程退到后台后，卡片跟着窗口一起消失。

## 兼容范围

数字来自 Android Studio 使用的 Play 分布：2026 年 10 月，过去 7 天联系过 Play 商店的设备。

| Android | API | 占比 |
| --- | ---: | ---: |
| 17 | 37 | 0.9% |
| 16 | 36 | 25.4% |
| 15 | 35 | 14.7% |
| 14 | 34 | 15.3% |
| 13 | 33 | 11.8% |
| 12 | 31 | 9.6% |
| 11 | 30 | 10.5% |
| 10 | 29 | 5.7% |
| 9 | 28 | 3.1% |
| 8.1 | 27 | 1.5% |
| 8.0 | 26 | 0.5% |
| 7.1 及更早 | ≤25 | 约 0.9% |

`minSdk` 26 覆盖 API 26 及以上，大约 99.1% 的这些设备。Android 7 及更早每一档都不到 0.5%，不再算主流。`compileSdk` / `targetSdk` 是 37，和当前的 Android 17 对齐，这样边到边、返回手势和深色主题都按现行系统行为处理。

界面没有锁方向。横屏、分屏和大屏时，卡片跟着当前窗口走，并避开状态栏、导航栏、刘海和输入法。在 API 37 模拟器上转成横屏后，正在显示的文字还在。

## 结构

单模块就够。提示没有网络和数据库，拆成 domain/data 模块只会多一层转发。

```text
app/src/main/java/com/example/android_custom_toast/
├── CustomToastApp.kt          Application.onCreate 里调用 CustomToast.init
├── MainActivity.kt            边到边 + Compose 根节点
├── toast/
│   ├── CustomToast.kt         对外 API、计时、主线程切换
│   ├── CustomToastHost.kt     窗口内的卡片
│   └── ToastDuration.kt       2 秒 / 3.5 秒，对应系统 SHORT / LONG
└── ui/
    ├── MainScreen.kt
    └── theme/Theme.kt
```

```mermaid
flowchart TB
    subgraph window [当前 Activity 窗口]
        Screen[MainScreen]
        Host[CustomToastHost]
    end
    App[CustomToastApp] --> Init[CustomToast.init]
    Screen --> Show[CustomToast.show]
    Show --> State[StateFlow]
    State --> Host
    Host --> Card[圆角卡片]
```

`CustomToast` 是进程内单例，上下文只用 `applicationContext`。`show` 可以从任意线程调用，实际更新丢到主线程。新的一条会换掉正在显示的文字并重新计时，和当年复用同一个 Toast 的行为一致。空白文字会被丢掉。点卡片可以提前关掉。

时长和系统 Toast 相同：短 2 秒，长 3.5 秒。卡片最小宽度 200dp，最大宽度是窗口宽度减去 100dp，再限制在 440dp 以内，避免平板上拉成一条横幅。内边距约 10dp，文字居中。浅色是浅灰底深色字，深色反过来。

旧的长按返回了 `false`，所以长按之后点击也会再响一次。现在长按只显示短提示。

## 调用

`CustomToastApp` 已经在 `Application.onCreate` 里完成初始化。界面里把 `CustomToastHost()` 放在内容上面。

```kotlin
CustomToast.show("Hello world!", Toast.LENGTH_LONG)
CustomToast.show("aaaa", ToastDuration.Short)
CustomToast.show(R.string.hello_world, ToastDuration.Long)
```

`Toast.LENGTH_SHORT` 和 `Toast.LENGTH_LONG` 仍然可以传。其他整数值按短提示处理。

## 构建和运行

用 Android Studio 打开工程，或：

```shell
./gradlew :app:installDebug
```

需要 JDK 17、Android SDK 37.2，以及 Gradle 9.7.1（Wrapper 会自己下载）。演示工程在 API 37 的模拟器上完成了安装，点按、短提示、多行、字符串资源、深色模式都看过。长按由 `./gradlew :app:connectedDebugAndroidTest` 在同一台模拟器上跑过。

`gradle.properties` 里的 `-Dhttp.nonProxyHosts=*` 是为了避开一个没有在监听的本机 HTTP 代理。Java 会继承 macOS 的代理设置，代理端口没开时依赖下不下来。如果你必须走代理，删掉这项。
