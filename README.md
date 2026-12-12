# GiftKeeper

本地优先的 Android 礼物与纪念日备忘应用。支持联系人画像、每年或一次性纪念日、本地提醒、发现页占位内容和心愿单。

## 构建与运行

使用 Android Studio 打开本目录，安装 Android SDK 36。构建已用 JDK 25 验证，应用源码采用 Java 17，最低运行版本为 Android 8.0（API 26）。

Windows

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

macOS / Linux

```sh
sh ./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

在 Android Studio 选择模拟器或真机，运行 `app`。Debug APK 生成在 `app/build/outputs/apk/debug/`。

## 项目结构

- `app/src/main/java/com/giftkeeper/ui`：界面与页面导航
- `app/src/main/java/com/giftkeeper/data`：Room 数据库、版本迁移与本地设置
- `app/src/main/java/com/giftkeeper/domain`：日期、星座与发现内容
- `app/src/main/java/com/giftkeeper/scheduling`：WorkManager 本地提醒
- `app/src/test`：日期、星座与发现搜索单元测试

应用默认使用 Android 系统中文无衬线字体。如持有等线的应用分发授权，可将字体文件放入 `app/src/main/assets/fonts/dengxian.ttf`。

Gradle Wrapper 随源码提交。IDE 状态、构建缓存、APK 和签名文件由 `.gitignore` 排除。
