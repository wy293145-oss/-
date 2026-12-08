# DiPlay 工具箱（开发预览）

本仓库用于红米手机与长安 Android 9 车机方向的独立工具箱开发。

当前首版仅包含界面、本地 APK 文件选择和 GitHub Actions Debug APK 构建流程。**ADB USB OTG 连接、无线 ADB 认证、APK 推送与安装尚未实现。** 当前构建产物不能用于实际向车机安装应用。

GitHub Actions 成功后，在 Actions 对应运行记录的 Artifacts 下载 debug APK。