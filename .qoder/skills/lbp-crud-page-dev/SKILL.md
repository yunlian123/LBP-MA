---
name: lbp-crud-page-dev
description: Generate complete CRUD pages for LBP-MA project including SQL DDL, Domain/Mapper/Service/Controller backend layers, and list/add/edit frontend templates. Covers permission strings (module:feature:view|list|add|edit|remove), sys_menu registration, dictionary integration, and module归属. Use when user asks to create a new management page, CRUD module, 新增功能模块, 增删改查页面, or 管理页面.
---

# LBP-MA 标准 CRUD 页面开发

## 前置信息收集

开发前需向用户确认（或从需求中提取）：

| 信息项 | 说明 | 示例 |
|--------|------|------|
| **模块归属** | 属于 lbp-system / lbp-ai / 新建 lbp-* 模块 | `lbp-system` |
| **功能名称** | 中文名称，用于菜单和日志 | `岗位管理` |
| **功能标识** | 英文，用于路径和权限 | `post` |
| **表名** | 数据库表名 | `sys_post` |
| **主键字段** | 主键列名和 Java 属性 | `post_id` / `postId` |
| **字段列表** | 每个字段的中文名、类型、是否必填、校验规则 | 见下文 |
| **上级菜单** | 菜单树中的父级菜单 ID | `1`（系统管理） |
| **菜单排序** | 同级菜单中的显示顺序 | `5` |
| **字典使用** | 是否有下拉/单选字段使用数据字典 | `sys_normal_disable` |

## 开发流程 Checklist

```
Task Progress:
- [ ] Step 1: 编写 SQL DDL 建表语句
- [ ] Step 2: 创建 Domain 实体类
- [ ] Step 3: 创建 Mapper 接口 + XML
- [ ] Step 4: 创建 Service 接口 + 实现类
- [ ] Step 5: 创建 Controller
- [ ] Step 6: 创建前端列表页面
- [ ] Step 7: 创建前端新增页面
- [ ] Step 8: 创建前端编辑页面
- [ ] Step 9: 注册 sys_menu 菜单
- [ ] Step 10: 编译验证
```

## Step 1: SQL DDL

路径：`sql/{feature}_tables.sql`

```sql
CREATE TABLE IF NOT EXISTS {table_name} (
    {pk_column}    bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
    -- 业务字段
    column_name    varchar(100) DEFAULT '' COMMENT '字段中文名',
    -- 审计字段（所有表统一包含）
    create_by      varchar(64)  DEFAULT '' COMMENT '创建者',
    create_time    datetime     DEFAULT NULL COMMENT '创建时间',
    update_by      varchar(64)  DEFAULT '' COMMENT '更新者',
    update_time    datetime     DEFAULT NULL COMMENT '更新时间',
    remark         varchar(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY ({pk_column})
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表中文描述';
```

执行：`mysql -u root -p'密码' ry < sql/{feature}_tables.sql`

## Step 2: Domain 实体类

路径：`{module}/domain/{FeatureName}.java`

- 继承 `BaseEntity`（自动获得 createBy/createTime/updateBy/updateTime/remark）
- 使用 `@Excel` 注解标注导出列
- Getter 上使用 `@NotBlank` / `@Size` 等校验注解
- 重写 `toString()` 使用 `ToStringBuilder`

```java
package com.ruoyi.system.domain;

import jakarta.validation.constraints.*;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.Excel.ColumnType;
import com.ruoyi.common.core.domain.BaseEntity;

public class {FeatureName} extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @Excel(name = "{字段中文名}", cellType = ColumnType.NUMERIC)
    private {Type} {pkProperty};

    // 每个业务字段：@Excel 注解 + Getter(校验注解) + Setter

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("{pkProperty}", get{PkProperty}())
            // ... 所有字段
            .toString();
    }
}
```

## Step 3: Mapper 接口 + XML

### 3.1 Mapper 接口

路径：`{module}/mapper/{FeatureName}Mapper.java`

必须包含的方法：

| 方法 | 说明 |
|------|------|
| `select{Feature}List({Feature} {feature})` | 条件查询列表 |
| `select{Feature}ById({Type} id)` | 按主键查询 |
| `insert{Feature}({Feature} {feature})` | 新增 |
| `update{Feature}({Feature} {feature})` | 修改 |
| `delete{Feature}ByIds({Type}[] ids)` | 批量删除 |
| `check{Field}Unique({Type} value)` | 唯一性校验（按需） |

### 3.2 Mapper XML

路径：`{module}/resources/mapper/system/{FeatureName}Mapper.xml`

关键模式：
- `<resultMap>` 下划线→驼峰映射
- `<sql id="select{Feature}Vo">` 提取公共 SELECT 片段
- 条件查询使用 `<where>` + `<if test="...">`
- INSERT 使用 `useGeneratedKeys="true" keyProperty="{pkProperty}"`
- UPDATE 使用 `<set>` + `<if>` 动态更新非空字段
- DELETE 使用 `<foreach collection="array" item="id">`

## Step 4: Service 接口 + 实现类

### 4.1 Service 接口

路径：`{module}/service/I{FeatureName}Service.java`

方法与 Mapper 对应，但：
- `delete{Feature}ByIds` 参数为 `String ids`（逗号分隔）
- 校验方法返回 `boolean`（如 `check{Feature}NameUnique`）
- 可添加业务校验方法（如 `countUser{Feature}ById`）

### 4.2 Service 实现类

路径：`{module}/service/impl/{FeatureName}ServiceImpl.java`

- `@Service` 注解
- 注入 Mapper
- 唯一性校验方法：调用 Mapper 的 `checkXxxUnique`，判断返回是否为 null

## Step 5: Controller

路径：`lbp-admin/.../web/controller/system/{FeatureName}Controller.java`

### 路由结构

| 方法 | 路径 | 权限标识 | 说明 |
|------|------|----------|------|
| GET | `/{module}/{feature}` | `{module}:{feature}:view` | 列表页路由 |
| POST | `/{module}/{feature}/list` | `{module}:{feature}:list` | 分页查询 |
| GET | `/{module}/{feature}/add` | `{module}:{feature}:add` | 新增页路由 |
| POST | `/{module}/{feature}/add` | `{module}:{feature}:add` | 执行新增 |
| GET | `/{module}/{feature}/edit/{id}` | `{module}:{feature}:edit` | 编辑页路由 |
| POST | `/{module}/{feature}/edit` | `{module}:{feature}:edit` | 执行修改 |
| POST | `/{module}/{feature}/remove` | `{module}:{feature}:remove` | 删除 |
| POST | `/{module}/{feature}/export` | `{module}:{feature}:export` | 导出 |

### 权限标识规则

格式：`{module}:{feature}:{action}`

| action | 说明 |
|--------|------|
| `view` | 查看页面 |
| `list` | 查询数据 |
| `add` | 新增 |
| `edit` | 修改 |
| `remove` | 删除 |
| `export` | 导出 |

**注意**：若依框架已全局配置 Shiro 权限，Controller 必须添加 `@RequiresPermissions` 注解。

### 代码模板

```java
@Controller
@RequestMapping("/{module}/{feature}")
public class {FeatureName}Controller extends BaseController
{
    private String prefix = "{module}/{feature}";

    @Autowired
    private I{FeatureName}Service {feature}Service;

    @RequiresPermissions("{module}:{feature}:view")
    @GetMapping()
    public String {feature}() { return prefix + "/{feature}"; }

    @RequiresPermissions("{module}:{feature}:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list({FeatureName} {feature})
    {
        startPage();
        return getDataTable({feature}Service.select{Feature}List({feature}));
    }

    @RequiresPermissions("{module}:{feature}:add")
    @GetMapping("/add")
    public String add() { return prefix + "/add"; }

    @RequiresPermissions("{module}:{feature}:add")
    @Log(title = "{功能中文名}", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(@Validated {FeatureName} {feature})
    {
        if (!{feature}Service.check{Field}Unique({feature}))
            return error("新增失败，{字段}已存在");
        {feature}.setCreateBy(getLoginName());
        return toAjax({feature}Service.insert{Feature}({feature}));
    }

    @RequiresPermissions("{module}:{feature}:edit")
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable("{pk}") {Type} id, ModelMap mmap)
    {
        mmap.put("{feature}", {feature}Service.select{Feature}ById(id));
        return prefix + "/edit";
    }

    @RequiresPermissions("{module}:{feature}:edit")
    @Log(title = "{功能中文名}", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(@Validated {FeatureName} {feature})
    {
        if (!{feature}Service.check{Field}Unique({feature}))
            return error("修改失败，{字段}已存在");
        {feature}.setUpdateBy(getLoginName());
        return toAjax({feature}Service.update{Feature}({feature}));
    }

    @RequiresPermissions("{module}:{feature}:remove")
    @Log(title = "{功能中文名}", businessType = BusinessType.DELETE)
    @PostMapping("/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax({feature}Service.delete{Feature}ByIds(ids));
    }
}
```

## Step 6-8: 前端页面

目录：`lbp-admin/src/main/resources/templates/{module}/{feature}/`

### 6.1 列表页 `{feature}.html`

关键结构：
- `<th:block th:include="include :: header('xxx列表')" />`
- 搜索表单 `<form id="{feature}-form">` + `.select-list`
- 工具栏按钮（新增/修改/删除/导出）+ `shiro:hasPermission` 控制显隐
- `<table id="bootstrap-table"></table>` + JS 配置

JS 配置模板：
```javascript
var editFlag = [[${@permission.hasPermi('{module}:{feature}:edit')}]];
var removeFlag = [[${@permission.hasPermi('{module}:{feature}:remove')}]];
var prefix = ctx + "{module}/{feature}";

var options = {
    url: prefix + "/list",
    createUrl: prefix + "/add",
    updateUrl: prefix + "/edit/{id}",
    removeUrl: prefix + "/remove",
    exportUrl: prefix + "/export",
    modalName: "{功能中文名}",
    columns: [
        { checkbox: true },
        { field: '{pkProperty}', title: '主键' },
        // ... 其他列
        {
            title: '操作', align: 'center',
            formatter: function(value, row, index) {
                var actions = [];
                actions.push('<a class="btn btn-success btn-xs ' + editFlag + '" onclick="$.operate.edit(\'' + row.{pkProperty} + '\')"><i class="fa fa-edit"></i>编辑</a> ');
                actions.push('<a class="btn btn-danger btn-xs ' + removeFlag + '" onclick="$.operate.remove(\'' + row.{pkProperty} + '\')"><i class="fa fa-remove"></i>删除</a>');
                return actions.join('');
            }
        }
    ]
};
$.table.init(options);
```

### 7.1 新增页 `add.html`

```html
<!DOCTYPE html>
<html lang="zh" xmlns:th="http://www.thymeleaf.org">
<head>
    <th:block th:include="include :: header('新增{功能中文名}')" />
</head>
<body class="white-bg">
    <div class="wrapper wrapper-content animated fadeInRight ibox-content">
        <form class="form-horizontal m" id="form-{feature}-add">
            <!-- 每个字段一个 .form-group -->
            <div class="form-group">
                <label class="col-sm-3 control-label is-required">字段名：</label>
                <div class="col-sm-8">
                    <input class="form-control" type="text" name="{property}" required>
                </div>
            </div>
            <!-- 字典字段 -->
            <div class="form-group">
                <label class="col-sm-3 control-label">状态：</label>
                <div class="col-sm-8">
                    <div class="radio-box" th:each="dict : ${@dict.getType('dict_type')}">
                        <input type="radio" th:id="${dict.dictCode}" name="status"
                               th:value="${dict.dictValue}" th:checked="${dict.default}">
                        <label th:for="${dict.dictCode}" th:text="${dict.dictLabel}"></label>
                    </div>
                </div>
            </div>
        </form>
    </div>
    <th:block th:include="include :: footer" />
    <script type="text/javascript">
        var prefix = ctx + "{module}/{feature}";
        $("#form-{feature}-add").validate({
            focusCleanup: true
        });
        function submitHandler() {
            if ($.validate.form()) {
                $.operate.save(prefix + "/add", $('#form-{feature}-add').serialize());
            }
        }
    </script>
</body>
</html>
```

### 8.1 编辑页 `edit.html`

与 add.html 几乎相同，区别：
- form id 为 `form-{feature}-edit`
- header 为 `编辑{功能中文名}`
- 字段值使用 `th:value="${{feature}.{property}}"` 绑定
- 提交地址 `prefix + "/edit"`

## Step 9: 注册菜单

```sql
-- 一级菜单（功能入口）
INSERT INTO sys_menu VALUES(
    {menu_id}, '{功能中文名}', {parent_id}, {sort}, '/{module}/{feature}',
    'C', '0', '1', '{module}:{feature}:view', 'fa fa-{icon}',
    'admin', sysdate(), '', null, '{功能中文名}菜单'
);

-- 按钮权限（parent_id 设为上面插入的 menu_id）
INSERT INTO sys_menu VALUES({menu_id}+1, '{功能中文名}查询',  {menu_id}, 1, '#', 'F', '0', '1', '{module}:{feature}:list',   '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES({menu_id}+2, '{功能中文名}新增',  {menu_id}, 2, '#', 'F', '0', '1', '{module}:{feature}:add',    '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES({menu_id}+3, '{功能中文名}修改',  {menu_id}, 3, '#', 'F', '0', '1', '{module}:{feature}:edit',   '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES({menu_id}+4, '{功能中文名}删除',  {menu_id}, 4, '#', 'F', '0', '1', '{module}:{feature}:remove', '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES({menu_id}+5, '{功能中文名}导出',  {menu_id}, 5, '#', 'F', '0', '1', '{module}:{feature}:export', '#', 'admin', sysdate(), '', null, '');
```

菜单类型：`C` = 菜单，`F` = 按钮（权限标识）

## Step 10: 编译验证

```bash
mvn compile
```

## 命名对照速查

| 位置 | 模板变量 | 示例（岗位管理） |
|------|---------|-----------------|
| 模块标识 | `{module}` | `system` |
| 功能标识 | `{feature}` | `post` |
| 类名前缀 | `{FeatureName}` | `SysPost` |
| 变量名 | `{feature}` | `post` |
| 表名 | `{table_name}` | `sys_post` |
| 主键列 | `{pk_column}` | `post_id` |
| 主键属性 | `{pkProperty}` | `postId` |
| 权限前缀 | `{module}:{feature}:` | `system:post:` |

## 参考文件

以 SysPost（岗位管理）为完整示例：
- SQL: `sql/ry_*.sql` 中 sys_post 建表语句
- Domain: `lbp-system/.../domain/SysPost.java`
- Mapper: `lbp-system/.../mapper/SysPostMapper.java`
- XML: `lbp-system/.../resources/mapper/system/SysPostMapper.xml`
- Service: `lbp-system/.../service/ISysPostService.java` + `impl/SysPostServiceImpl.java`
- Controller: `lbp-admin/.../web/controller/system/SysPostController.java`
- 列表页: `lbp-admin/.../templates/system/post/post.html`
- 新增页: `lbp-admin/.../templates/system/post/add.html`
- 编辑页: `lbp-admin/.../templates/system/post/edit.html`
