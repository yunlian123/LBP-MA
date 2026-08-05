# LBP-MA 管理系统

> 基于 RuoYi 框架定制的后台管理系统，集成 AI 大模型对话（流式）与文生图能力。

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.14-brightgreen)
![Shiro](https://img.shields.io/badge/Apache%20Shiro-2.2.0-blue)
![MyBatis](https://img.shields.io/badge/MyBatis-3.0.5-green)
![LangChain4j](https://img.shields.io/badge/LangChain4j-0.36.2-purple)
![License](https://img.shields.io/badge/License-RuoYi-lightgrey)

---

## 目录

- [项目简介](#项目简介)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [功能模块](#功能模块)
- [快速开始](#快速开始)
- [AI 能力说明](#ai-能力说明)
- [数据库设计](#数据库设计)
- [配置说明](#配置说明)
- [开发指南](#开发指南)
- [作者](#作者)
- [许可证](#许可证)

---

## 项目简介

LBP-MA 是一套基于经典 RuoYi 后台管理框架构建的企业级后台管理系统，在保留完整的 RBAC 权限管理、系统监控、代码生成等基础能力的同时，深度集成了 AI 大模型应用模块：

- **AI 智能对话** — 支持 SSE 流式输出，实现打字机效果的实时对话
- **AI 文生图** — 基于通义万相（DashScope）的文本生成图像功能

项目采用 **LangChain4j** 作为 AI 统一接入层，仅需修改一行配置即可在通义千问、DeepSeek、OpenAI、本地 Ollama 之间无缝切换，业务代码零改动。

---

## 技术栈

### 后端核心

| 组件 | 版本 | 说明 |
|------|------|------|
| Java | 17 | 开发语言 |
| Spring Boot | 3.5.14 | 核心框架 |
| Apache Shiro | 2.2.0 | RBAC 权限控制（Jakarta EE 适配版） |
| MyBatis | 3.0.5 | ORM 持久层框架 |
| Thymeleaf | — | 服务端模板引擎 |
| Druid | 1.2.28 | 数据库连接池（含监控面板） |
| PageHelper | 2.1.1 | MyBatis 分页插件 |

### AI 集成

| 组件 | 版本 | 说明 |
|------|------|------|
| LangChain4j | 0.36.2 | AI 统一接入框架 |
| langchain4j-open-ai | 0.36.2 | OpenAI / DashScope / DeepSeek 适配 |
| langchain4j-dashscope | 0.36.2 | 阿里云通义千问/万相适配 |

### 工具与基础设施

| 组件 | 版本 | 说明 |
|------|------|------|
| MySQL | 8.0+ | 关系型数据库 |
| FastJSON | 1.2.83 | JSON 解析 |
| Oshi | 7.3.0 | 系统硬件信息采集 |
| SpringDoc | 2.8.17 | OpenAPI 3 文档自动生成 |
| POI | 4.1.2 | Excel 导入导出 |
| Velocity | 2.3 | 代码生成模板引擎 |
| Kaptcha | 2.3.3 | 验证码 |
| Quartz | — | 定时任务调度 |

---

## 项目结构

```
LBP-MA/
├── lbp-admin/              # Web 入口模块
│   ├── controller/         # 控制器层
│   │   ├── system/         # 系统管理（用户/角色/菜单/部门/字典/日志等）
│   │   ├── monitor/        # 系统监控（在线用户/定时任务/Druid/服务器）
│   │   └── common/         # 通用接口（文件上传下载）
│   ├── resources/
│   │   ├── templates/      # Thymeleaf 前端模板（62 个页面）
│   │   ├── static/         # 静态资源（CSS/JS/图片）
│   │   ├── application.yml # 主配置文件（含 AI 模型配置）
│   │   └── application-druid.yml  # 数据源配置
│   └── pom.xml
│
├── lbp-framework/          # 核心框架模块
│   ├── config/             # 核心配置（Shiro/Druid/MyBatis/资源/验证码等）
│   ├── shiro/              # Shiro 扩展（Realm/Session/Filter/RememberMe）
│   ├── aspectj/            # AOP 切面（日志/数据权限/数据源切换）
│   ├── interceptor/        # 拦截器（防重复提交）
│   ├── manager/            # 异步任务管理
│   └── web/                # 全局异常处理/服务器信息/缓存服务
│
├── lbp-system/             # 系统管理模块
│   ├── domain/             # 系统实体类（User/Role/Menu/Dept/Post/Dict/Notice 等）
│   ├── mapper/             # MyBatis Mapper 接口
│   ├── service/            # 业务逻辑层（接口 + 实现）
│   └── resources/mapper/   # MyBatis XML 映射文件
│
├── lbp-quartz/             # 定时任务模块
│   ├── controller/         # 任务管理/日志控制器
│   ├── domain/             # SysJob/SysJobLog 实体
│   ├── mapper/             # 数据访问层
│   ├── service/            # 业务逻辑层
│   └── util/               # Quartz 工具类（任务执行/调度/Cron解析）
│
├── lbp-common/             # 通用工具模块
│   ├── annotation/         # 自定义注解（@Log/@DataScope/@DataSource/@Excel/@RepeatSubmit 等）
│   ├── core/               # 核心基类（BaseController/BaseEntity/AjaxResult）
│   ├── exception/          # 异常体系（业务异常/文件异常/用户异常）
│   ├── utils/              # 工具类集合（日期/文件/HTTP/安全/UUID/反射/分页等）
│   └── xss/               # XSS 防护过滤器
│
├── lbp-ai/                 # AI 应用模块 ⭐
│   ├── config/             # AI 模型配置（AiModelConfig 工厂 + AiModelProperties）
│   ├── controller/         # AiChatController（对话）/ AiImageController（文生图）
│   ├── domain/             # AiConversation/AiMessage/AiImageTask 实体
│   ├── mapper/             # 数据访问层
│   ├── service/            # 业务逻辑层（LangChain4j 流式对话 + DashScope 文生图）
│   └── resources/templates/ai/  # AI 前端页面（chat.html/image.html）
│
├── sql/                    # 数据库初始化脚本
│   ├── ry_20260319.sql     # RuoYi 基础表结构 + 初始数据
│   ├── quartz.sql          # 定时任务表结构
│   ├── ai_tables.sql       # AI 对话表结构 + 菜单注册
│   └── ai_image_tables.sql # AI 文生图表结构
│
└── docs/                   # 项目文档
```

---

## 功能模块

### 一、系统管理

| 功能 | 说明 |
|------|------|
| 用户管理 | 用户增删改查、角色分配、密码重置、头像上传 |
| 角色管理 | 角色定义、菜单权限分配、数据权限控制 |
| 菜单管理 | 三级菜单结构（目录 M / 菜单 C / 按钮 F），动态配置 |
| 部门管理 | 树形组织架构管理 |
| 岗位管理 | 岗位信息维护 |
| 字典管理 | 数据字典集中维护，前端下拉框动态加载 |
| 参数设置 | 系统参数配置管理 |
| 通知公告 | 通知发布与已读状态追踪 |

### 二、系统监控

| 功能 | 说明 |
|------|------|
| 在线用户 | 实时会话管理、强制踢人下线 |
| 操作日志 | 基于 `@Log` 注解的操作审计，支持查看/导出 |
| 登录日志 | 用户登录行为记录（IP/浏览器/操作系统） |
| 数据监控 | Druid 连接池运行状态、慢 SQL 监控 |
| 服务监控 | 基于 OSHI 的 CPU/内存/JVM/磁盘信息采集 |
| 缓存监控 | EhCache 缓存状态查看 |

### 三、系统工具

| 功能 | 说明 |
|------|------|
| 代码生成 | 基于 Velocity 的 CRUD 代码自动生成（Controller/Service/Mapper/HTML） |
| 系统接口 | 基于 SpringDoc 的 OpenAPI 3 文档自动生成 |

### 四、定时任务

| 功能 | 说明 |
|------|------|
| 任务管理 | 基于 Quartz 的定时任务创建/暂停/恢复/删除 |
| 任务日志 | 任务执行记录与异常日志 |
| Cron 表达式 | 支持标准 Cron 表达式配置 |

### 五、AI 应用 ⭐

| 功能 | 说明 |
|------|------|
| AI 智能对话 | SSE 流式输出、多轮上下文、会话管理、自动命名、Token 统计 |
| AI 文生图 | 通义万相文本生成图像、任务状态追踪、历史记录管理 |
| 模型配置 | AI 模型信息维护（名称/编码/供应商/API/参数） |

---

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+

### 1. 克隆项目

```bash
git clone https://github.com/yunlian123/LBP-MA.git
cd LBP-MA
```

### 2. 初始化数据库

```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE ry DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"

# 按顺序导入 SQL 脚本
mysql -u root -p ry < sql/ry_20260319.sql
mysql -u root -p ry < sql/quartz.sql
mysql -u root -p ry < sql/ai_tables.sql
mysql -u root -p ry < sql/ai_image_tables.sql
```

### 3. 修改配置

编辑 `lbp-admin/src/main/resources/application-druid.yml`：

```yaml
spring:
  datasource:
    druid:
      master:
        url: jdbc:mysql://localhost:3306/ry?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8
        username: root
        password: 你的密码
```

### 4. 编译运行

```bash
# Maven 编译
mvn clean package -DskipTests

# 启动应用
java -jar lbp-admin/target/lbp-admin.jar
```

或直接运行 IDE 中的 `lbp-admin/src/main/java/com/ruoyi/RuoYiApplication.java`。

### 5. 访问系统

| 地址 | 说明 |
|------|------|
| http://localhost:8080 | 系统后台 |
| http://localhost:8080/druid | Druid 监控面板 |
| http://localhost:8080/swagger-ui.html | API 文档 |

**默认账号：** `admin` / `admin123`

---

## AI 能力说明

### 多模型切换

通过 LangChain4j 统一接入，仅需修改 `application.yml` 中的 `ai.model` 配置即可切换模型：

```yaml
ai:
  model:
    provider: deepseek          # 可选: dashscope | openai | deepseek
    api-key: sk-your-api-key
    model-name: deepseek-v4-pro
    max-tokens: 2048
    temperature: 0.7
    max-history-messages: 20
    system-prompt: 你是一个专业、友好的 AI 助手，请用中文回答问题。
```

| 提供商 | provider 值 | 模型示例 | 接口方式 |
|--------|-------------|----------|----------|
| 通义千问 | `dashscope` | qwen-turbo / qwen-plus / qwen-max | OpenAI 兼容接口 |
| DeepSeek | `deepseek` | deepseek-v4-flash / deepseek-v4-pro | OpenAI 兼容接口 |
| OpenAI | `openai` | gpt-4o-mini / gpt-4o | OpenAI 官方接口 |
| Ollama | `ollama` | qwen2.5 / llama3.2 | 本地部署，免费运行 |

### 流式对话（SSE）

AI 对话采用 **Server-Sent Events（SSE）** 实现流式输出：

1. 前端通过 `EventSource` 建立连接
2. 后端异步调用 LangChain4j 流式 API
3. AI 每生成一个 token 实时推送给前端
4. 实现打字机效果，用户体验流畅

### 文生图

基于通义万相（DashScope）API 实现文本生成图像：

- 支持自定义提示词、图片尺寸
- 任务状态管理（PENDING → RUNNING → COMPLETED/FAILED）
- 生成历史记录持久化存储

---

## 数据库设计

### 基础表（RuoYi）

| 表名 | 说明 |
|------|------|
| sys_user | 用户信息表 |
| sys_role | 角色信息表 |
| sys_menu | 菜单权限表 |
| sys_dept | 部门表 |
| sys_post | 岗位信息表 |
| sys_user_role | 用户-角色关联表 |
| sys_role_menu | 角色-菜单关联表 |
| sys_role_dept | 角色-部门关联表 |
| sys_user_post | 用户-岗位关联表 |
| sys_dict_type | 字典类型表 |
| sys_dict_data | 字典数据表 |
| sys_config | 参数配置表 |
| sys_notice | 通知公告表 |
| sys_notice_read | 通知已读记录表 |
| sys_oper_log | 操作日志表 |
| sys_logininfor | 登录日志表 |
| sys_user_online | 在线用户表 |
| sys_job | 定时任务表 |
| sys_job_log | 定时任务日志表 |

### AI 扩展表

| 表名 | 说明 |
|------|------|
| ai_model | AI 模型配置表 |
| ai_conversation | AI 对话会话表 |
| ai_message | AI 对话消息表 |
| ai_image_task | AI 图像生成任务表 |

---

## 配置说明

### 主配置文件

`lbp-admin/src/main/resources/application.yml` 包含：

- 服务端口与 Tomcat 配置
- MyBatis 与分页插件配置
- Shiro 安全框架配置（Session/Cookie/RememberMe/验证码）
- SpringDoc API 文档配置
- XSS/CSRF 防护配置
- **AI 模型配置**（provider/api-key/model-name 等）

### 数据源配置

`lbp-admin/src/main/resources/application-druid.yml` 包含：

- 主从数据源配置（默认只启用主库）
- Druid 连接池参数
- 慢 SQL 监控配置
- Druid 监控面板账号密码

---

## 开发指南

### 权限模型

项目采用 **RBAC（基于角色的访问控制）** 模型：

- 权限粒度细化到按钮级别（`模块:功能:操作`，如 `system:user:add`）
- 基于 Apache Shiro 的 `@RequiresPermissions` 注解控制接口访问
- 支持数据权限（DataScope），按部门/个人维度过滤数据
- 菜单可见性由 `sys_menu` 表控制

### 新增业务模块

1. 创建 Maven 子模块，继承根 `pom.xml`
2. 在根 `pom.xml` 的 `<modules>` 和 `<dependencyManagement>` 中注册
3. 在 `lbp-admin/pom.xml` 中添加依赖
4. 按 Domain → Mapper → Service → Controller 分层开发
5. 编写 SQL 建表脚本并注册菜单权限

### 自定义注解

| 注解 | 说明 |
|------|------|
| `@Log` | 操作日志记录，标注在 Controller 方法上 |
| `@DataScope` | 数据权限过滤，基于 AOP 切面实现 |
| `@DataSource` | 多数据源切换，基于 AOP 切面实现 |
| `@Excel` | Excel 导入导出字段映射 |
| `@RepeatSubmit` | 防重复提交，基于拦截器实现 |
| `@Anonymous` | 匿名访问标记，跳过 Shiro 鉴权 |
| `@Sensitive` | 数据脱敏序列化 |

---

## 作者

**王路（Wang Lu）**

- GitHub: [yunlian123](https://github.com/yunlian123)
- 项目仓库: [LBP-MA](https://github.com/yunlian123/LBP-MA)

---

## 许可证

本项目基于 [RuoYi](https://gitee.com/y_project/RuoYi) 框架开发，遵循 RuoYi 许可证。
