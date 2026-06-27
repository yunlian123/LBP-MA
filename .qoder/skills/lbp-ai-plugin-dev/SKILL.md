---
name: lbp-ai-plugin-dev
description: Guide for creating new plugin modules in LBP-MA project following lbp-ai patterns. Covers Maven module setup, package structure, Config/Properties/Domain/Mapper/Service/Controller layering, MyBatis XML mapping, database initialization, menu registration, and parent pom module registration. Use when creating new lbp-* modules, AI plugins, or business extensions for LBP-MA.
---

# LBP-MA 插件开发指南

## 项目架构速览

| 层级 | 说明 |
|------|------|
| **父项目** | `pom.xml`，artifactId = `LBP-MA`，groupId = `com.ruoyi`，version = `4.8.3` |
| **子模块前缀** | `lbp-`（如 `lbp-ai`、`lbp-common`、`lbp-system`） |
| **包路径** | `com.ruoyi.system.*`（所有模块统一使用） |
| **Spring Boot** | 3.5.14 + Java 17 |
| **安全框架** | Apache Shiro 2.2.0（jakarta） |
| **持久层** | MyBatis 3.0.5 + Druid + PageHelper |
| **模板引擎** | Thymeleaf |
| **AI 框架** | LangChain4j 0.36.2（仅 AI 模块） |

## 新插件模块创建流程

### Step 1: 创建 Maven 模块目录

```
lbp-{module-name}/
├── pom.xml
└── src/main/
    ├── java/com/ruoyi/system/
    │   ├── config/          # 配置类
    │   ├── controller/      # 控制器
    │   ├── domain/          # 实体类
    │   ├── mapper/          # 数据访问接口
    │   └── service/         # 业务接口 + impl
    └── resources/
        ├── mapper/system/   # MyBatis XML
        └── templates/{module}/  # Thymeleaf 前端页面（按模块划分子目录）
```

### Step 2: 编写 pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <parent>
        <artifactId>LBP-MA</artifactId>
        <groupId>com.ruoyi</groupId>
        <version>4.8.3</version>
    </parent>
    <modelVersion>4.0.0</modelVersion>

    <artifactId>lbp-{module-name}</artifactId>

    <description>{模块描述}</description>

    <dependencies>
        <!-- 通用工具模块（必选） -->
        <dependency>
            <groupId>com.ruoyi</groupId>
            <artifactId>lbp-common</artifactId>
        </dependency>

        <!-- SpringWeb（Controller 必选） -->
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-webmvc</artifactId>
        </dependency>

        <!-- 其他按需添加 -->
    </dependencies>
</project>
```

### Step 3: 注册到父 POM

编辑项目根目录 `pom.xml`：

1. 在 `<dependencyManagement>` 中添加依赖声明：
```xml
<dependency>
    <groupId>com.ruoyi</groupId>
    <artifactId>lbp-{module-name}</artifactId>
    <version>${ruoyi.version}</version>
</dependency>
```

2. 在 `<modules>` 中添加模块：
```xml
<module>lbp-{module-name}</module>
```

### Step 4: 注册到 lbp-admin 依赖

编辑 `lbp-admin/pom.xml`，添加依赖：
```xml
<dependency>
    <groupId>com.ruoyi</groupId>
    <artifactId>lbp-{module-name}</artifactId>
</dependency>
```

### Step 5: 编写各层代码（参考 lbp-ai 标准结构）

**分层规范：**

| 层 | 类名规范 | 注解 |
|----|---------|------|
| Config | `{Feature}Config` | `@Configuration` |
| Properties | `{Feature}Properties` | `@Component` + `@ConfigurationProperties(prefix = "...")` |
| Domain | `{EntityName}` | 继承 `BaseEntity`（获取 createBy/createTime/updateTime） |
| Mapper | `{Feature}Mapper` | 无注解（接口） |
| Service | `I{Feature}Service` + `{Feature}ServiceImpl` | `@Service` |
| Controller | `{Feature}Controller` | `@Controller` + `@RequestMapping("/xxx")` |

**关键约定：**
- Controller 路径前缀格式：`/{module}/{feature}`（如 `/ai/chat`）
- 所有需要权限校验的 Controller 接口用 `@Log` 注解记录操作日志
- Domain 实体中需鉴权的方法在 Service 层先校验 userId 归属
- 返回前端统一使用 `AjaxResult` 包装

### Step 6: 编写 MyBatis XML Mapper

路径：`src/main/resources/mapper/system/{Feature}Mapper.xml`

- namespace 对应 Mapper 接口全限定名
- 使用 `<resultMap>` 映射数据库下划线到 Java 驼峰
- INSERT 使用 `useGeneratedKeys="true" keyProperty="id"` 自动回填主键
- 更新/删除操作 WHERE 条件需包含 `user_id = #{userId}` 防止越权

### Step 7: 数据库初始化

在 `sql/` 目录下创建 `{module}_tables.sql`：
```sql
CREATE TABLE IF NOT EXISTS xxx_table (
    id bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
    -- ... 其他字段
    create_by varchar(64) DEFAULT '' COMMENT '创建者',
    create_time datetime DEFAULT NULL COMMENT '创建时间',
    update_time datetime DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表描述';
```

执行：`mysql -u root -p'密码' ry < sql/{module}_tables.sql`

### Step 8: 注册菜单

向 `sys_menu` 表插入菜单记录：
```sql
INSERT INTO sys_menu VALUES(menu_id, '菜单名称', 父级ID, 排序, '/路由路径', 'C', '0', '1', '', 'fa fa-icon', 'admin', sysdate(), '', null, '备注');
```

菜单 ID 避免与现有冲突（当前最大 5，建议从 1000 起递增）。

### Step 9: 验证

```bash
# 编译新模块
mvn compile -pl lbp-{module-name} -am

# 全量编译
mvn compile
```

## 参考文件

完整示例参考 lbp-ai 模块：
- Config: `lbp-ai/.../config/AiModelConfig.java`
- Properties: `lbp-ai/.../config/AiModelProperties.java`
- Domain: `lbp-ai/.../domain/AiConversation.java`
- Mapper: `lbp-ai/.../mapper/AiChatMapper.java`
- XML: `lbp-ai/.../resources/mapper/system/AiChatMapper.xml`
- Service: `lbp-ai/.../service/IAiChatService.java` + `impl/AiChatServiceImpl.java`
- Controller: `lbp-ai/.../controller/AiChatController.java`
- Frontend: `lbp-ai/.../resources/templates/ai/chat.html`
- POM: `lbp-ai/pom.xml`

## 注意事项

1. **包路径统一**：所有模块的 Java 包均为 `com.ruoyi.system.*`，不要用 `com.ruoyi.lbp.*`
2. **Mapper XML 路径**：MyBatis 扫描路径为 `mapper/system/`，XML 必须放在此目录下
3. **前端模板路径**：Thymeleaf 模板放在 `resources/templates/{module}/` 下，与 Controller 返回的视图路径对应（如返回 `"ai/chat"` 对应 `templates/ai/chat.html`）
4. **pom.xml parent**：必须 `<artifactId>LBP-MA</artifactId>` 且 `version=4.8.3`
5. **Controller 注解**：若依框架已全局配置 Shiro 权限，Controller 无需重复添加 `@RequiresPermissions`
6. **SQL 长命令**：执行 MySQL 命令行时若 SQL 过长，请写入 `.sql` 文件后用 `<` 重定向执行，避免 shell 截断
