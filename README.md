# TallyBook

> 基于 Jetpack Compose + Material3 开发的 Android 记账应用（毕设项目）

## 📌 项目简介

TallyBook 是一款支持离线记账、搭配 AI 助手的个人记账 App。
本地使用 Room 持久化账单、AI 聊天会话；支持收支录入、分类管理、多周期统计图表、CSV/Excel 导入导出；AI 模块通过工具调用理解自然语言，自动生成记账记录，可对接后端大模型服务。
登录、邮箱验证流程已在 Web 端完成，App 只承担登录请求与注册发起邮箱验证能力。

**技术栈**

- Kotlin + Jetpack Compose + Material3
- Navigation Compose 导航
- Hilt 依赖注入
- Room 本地数据库 + DataStore 轻量偏好存储
- Retrofit + OkHttp（常规 API、SSE 流式 AI 对话）
- Vico：统计柱状图、饼图可视化
- compose-markdown：AI 聊天 Markdown 渲染
- ExcelKt：Excel 导入导出（评估兼容后接入）

## 📱 功能清单

### 页面模块

- **记账录入**：金额、收支类型、分类、日期、备注，保存至本地
- **分类管理**：自定义收支分类，新增 / 修改 / 删除
- **统计查询**：按当日 / 7 日 / 30 日 / 全部统计收支、占比明细
- **AI 助手**：聊天交互，大模型调用工具自动记账，流式输出回复，本地保存会话历史
- **个人主页**：用户信息展示、头像与用户名修改、首页偏好配置
- **登录 / 注册**：发起注册邮箱验证、登录请求

### 特色能力

- 离线可用：账单、AI 聊天记录本地优先存储
- 可配置底部 Tab：由用户首页偏好决定展示入口
- 账单导入导出：CSV / Excel，附带模板与校验提示
- 金额安全处理：使用整数分或高精度十进制，规避浮点误差
- SSE 流式对话：支持取消、断线、异常状态处理
- 数据库版本迁移策略，保护历史账单数据

## 🗂 项目目录结构

```
com.example.tallybook
├── data
│   ├── local          # Room DAO、实体、DataStore
│   ├── remote         # Retrofit、OkHttp、网络 DTO、SSE
│   └── repository     # 数据仓库，协调本地/远程数据源
├── domain
│   ├── entity         # 纯领域模型，不耦合框架注解
│   └── usecase        # 复用业务用例（跨数据源、复杂规则）
├── ui
│   ├── screen         # 各页面：bill、statistics、ai、profile、login 等
│   ├── components     # 公共 Compose 组件
│   ├── viewmodel      # 页面 ViewModel，状态与事件管理
│   └── theme          # Material3 主题
├── utils              # 通用工具（时间、格式、校验等）
└── MainActivity.kt    # 应用入口 + NavHost 导航装配
```

## ⚙️ 环境要求

- `minSdk: 24`，`targetSdk / compileSdk: 37`
- Gradle: 9.6.0
- Java 工具链：Java 25，应用编译目标 Java 11
- Android Studio 推荐版本：支持 Gradle 9.6 与 Compose 稳定版
- 依赖版本统一管理在 `gradle/libs.versions.toml`

## 🚀 本地运行

1. 克隆项目

```
git clone <your-repo-url>
cd tallybook
```

2. 在 Android Studio 打开项目，等待 Gradle 同步完成
3. 准备模拟器或连接真机（开启 USB 调试）
4. 构建 & 运行

```
# 构建 Debug 包
.\gradlew.bat :app:assembleDebug
# 单元测试
.\gradlew.bat :app:testDebugUnitTest
# Lint 静态检查
.\gradlew.bat :app:lintDebug
```

5. 网络说明
   - 本地后端调试：可以使用 `adb reverse` 把模拟器端口转发到宿主机
   - 后端地址、鉴权密钥不要硬编码提交仓库，使用环境配置
   - 同步、AI 接口契约需要提前确认，未确认部分不做硬编码实现

## 📖 开发规范

1. **分层原则**：Composable 只负责展示；业务逻辑放在 ViewModel / UseCase / Repository；UI 不直接调用 DAO、Retrofit。
2. **模型分离**：Room 实体、网络 DTO、领域实体分开，显式映射，框架注解不侵入领域模型。
3. **金额与时间**：禁止 float/double 累计金额；时间统一处理时区、日期边界。
4. **本地优先**：离线场景保证账单、聊天记录正常查看；网络失败不伪装成功。
5. **测试**：业务逻辑、统计逻辑、数据库逻辑添加单元测试；网络使用 Mock/Fake 隔离外部服务。
6. **导航**：路由集中定义，不散落字符串；区分页面状态与一次性事件，避免重复触发弹窗、导航。

本项目作为毕业设计 Android AI 记账应用，用于学习 Compose、离线架构、LLM 工具调用、本地持久化与移动端网络流式交互。
