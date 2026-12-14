# GiftKeeper v1.2

本地优先的 Android 礼物与纪念日备忘应用。支持联系人画像、系统通讯录导入、每年或一次性纪念日、本地提醒、礼物与手作灵感推荐、送礼问答与推荐，以及个人中心和心愿单。

送礼助手支持直接提问，也可以按联系人查看礼物推荐。常见送礼问题可离线回答。可在用户中心的设置中配置 DeepSeek API 密钥。详细步骤见[送礼问答配置](docs/送礼问答.md)。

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
- `app/src/main/java/com/giftkeeper/domain`：日期、星座、商品分类与送礼推荐
- `app/src/main/java/com/giftkeeper/scheduling`：WorkManager 本地提醒
- `app/src/test`：日期提醒、星座、联系人导入、发现页与送礼推荐单元测试
- `backend/` 提供可选的 OpenAI 问答服务及测试。使用离线问答或 DeepSeek 时，无需启动此服务。
- `docs/` 收录问答配置、商品图片生成提示词与阶段验收记录。

## 可选后端测试

在项目根目录运行以下命令。测试使用模拟响应，无需配置密钥。

```sh
python -m unittest discover -s backend
```

## 测试与设计资料

- [个人中心与联系人导入的阶段验收记录](docs/Personal%20Center%20Optimization%20and%20Contact%20Import%20Testing/README.md)
- [发现页商品图片生成提示词](docs/发现页商品图片生成提示词.md)

应用默认使用 Android 系统中文无衬线字体。如持有等线的应用分发授权，可将字体文件放入 `app/src/main/assets/fonts/dengxian.ttf`。

Gradle Wrapper 随源码提交。IDE 状态、构建缓存、APK 和签名文件由 `.gitignore` 排除。
