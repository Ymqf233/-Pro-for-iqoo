# 白龙常亮 Pro

面向 vivo / iQOO Android 设备的全局屏幕常亮工具。

## 第一版计划

- 前台服务持有屏幕 WakeLock，实现跨应用常亮。
- 通知栏停止入口与快捷设置磁贴。
- 定时关闭与开机后恢复（用户启用后）。
- 电池优化设置引导和运行状态提示。

## 注意

常亮会增加耗电并可能造成 OLED 烧屏。系统或厂商省电策略仍可能停止服务，不承诺永久保活。需在目标 vivo 设备上验证 Android 版本兼容性。

## 构建

计划使用 Gradle Wrapper 和 GitHub Actions 自动构建 Debug APK，并上传为 Actions artifact。
