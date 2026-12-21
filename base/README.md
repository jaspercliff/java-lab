# base 模块：Flyway 与 RBAC 用户权限 schema

`base` 同时承担公共 POJO、公共数据库配置和公共数据库脚本的职责。约定如下：

| 项目 | 值 |
| --- | --- |
| 配置文件 | `base/src/main/resources/lab-base-database.properties` |
| 脚本目录 | `base/src/main/resources/db/base/migration` |
| 数据库 | PostgreSQL |
| schema | `public` |
| Flyway history 表 | `flyway_schema_history_base` |
| 实体包 | `com.jasper.pojo.entity` |

## 为什么脚本放在 `db/base/migration`

`base` 会被所有模块作为公共依赖引入。如果脚本放在默认的 `classpath:db/migration`，dataAccess 等自带迁移的模块扫描自己的 `db/migration` 时会同时扫到 `base` 的脚本，导致 `V1` 版本号 / checksum 冲突。

因此 `base` 固定使用 `classpath:db/base/migration` + 独立 history 表，所有 RBAC 表建在 `public` schema 下。

> `public.sys_user` 统一由 `base` 迁移创建与维护，`dataAccess/database` 不再重复维护该表的建表脚本。

## 其它模块怎么使用

### 1. 非 dataAccess 的 Spring Boot 模块（模块自己没有任何 SQL）

只需要导入 `base` 的 `lab-base-database.properties`，里面已经包含数据源和 base 的 Flyway 配置：

```yaml
spring:
  config:
    import: classpath:lab-base-database.properties
```

启动时 Flyway 会依次执行 `base/src/main/resources/db/base/migration` 下的 `V1__create_rbac_schema.sql`（建表）和 `V2__seed_rbac_data.sql`（种子数据）。

### 2. 模块自己也有 SQL 迁移脚本

导入 `lab-base-database.properties` 后，在模块自己的 `application.yml` 里覆盖 Flyway 位置和 history 表，只扫描自己的 `db/migration`：

```yaml
spring:
  config:
    import: classpath:lab-base-database.properties
  flyway:
    locations: classpath:db/migration
    schemas: your_module_schema
    default-schema: your_module_schema
    table: flyway_schema_history_your_module
```

如果模块同时还需要 base 的 RBAC 表，可以在启动前单独执行：

```java
public static void main(String[] args) {
    LabDatabase.migrateBase(); // 使用独立 history: flyway_schema_history_base
    SpringApplication.run(MyApplication.class, args);
}
```

**非 Spring 程序（纯 JDBC / MyBatis 示例）**

```java
LabDatabase.migrateBase();
try (Connection connection = LabDatabase.connect()) {
    // 操作 public.sys_user 等表
}
```

### 3. MyBatis-Plus 模块

`base` 下的实体已经带有 `@TableName(value = "sys_user", schema = "public")`，模块直接注入 `BaseMapper<SysUser>` 等即可，无需再写 XML：

```java
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
}
```

注意：

- 实体使用 MyBatis-Plus 注解（`@TableId`、`@TableField`、`@TableLogic`、`@Version`），模块需要引入 `mybatis-plus-boot-starter` 并配置乐观锁 / 逻辑删除（按项目现有配置即可）。
- 若只想使用一部分实体，不用全部引入。

### 4. 原生 JDBC / JdbcClient 模块

表都在 `public` 下，直接写表名即可：

```sql
SELECT id, username, nickname, status
FROM sys_user
WHERE username = :username AND is_deleted = 0;
```

### 5. dataAccess 与 jasperApplication 模块

- dataAccess 各模块只跑自己的 SQL（`db/migration`）和独立 history 表；它们在 `application.yml` 中显式覆盖了 `locations / schemas / table`，不会被 base 的 `lab-base-database.properties` 影响。复用 `public` 公共表的模块（如 `postgres-demo`）直接执行 base 迁移并复用 `flyway_schema_history_base`。
- `jasperApplication` 同样独立管理：不导入 base 的 `lab-base-database.properties`，数据库连接写在 `application-dev.yml` / `application-fat.yml`，自己的迁移脚本放在 `jasperApplication/src/main/resources/db/migration`（schema `jasper_application`、history `flyway_schema_history_jaspe_application`），并拥有 base 全部 19 张 RBAC 表的一套独立副本。

## 表清单

| 分类 | 表 |
| --- | --- |
| 组织架构 | `sys_dept`、`sys_post`、`sys_user_post` |
| 用户 | `sys_user`（账号 / 画像 / 安全 / 登录 / 签到 / 积分 / 偏好） |
| 角色权限 | `sys_role`、`sys_user_role`、`sys_menu`、`sys_role_menu`、`sys_role_dept` |
| 用户扩展 | `sys_user_address`、`sys_user_social`、`sys_user_session`、`sys_login_log`、`sys_oper_log`、`sys_tag`、`sys_user_tag` |
| 签到积分 | `sys_checkin_rule`、`sys_user_checkin`、`sys_user_points_log` |

## 种子数据

`V2__seed_rbac_data.sql` 预置了：

- 部门：总公司 / 技术部 / 运营部
- 岗位：CEO / CTO / 开发工程师 / 运营专员
- 角色：`super_admin`、`system_admin`、`user`、`auditor`
- 菜单/权限：系统管理、签到中心、个人中心及按钮权限（`system:user:add` 等）
- 用户：`admin`、`user`、`auditor`，密码均为 `123456`（BCrypt，仅本地学习使用）
- 签到规则和一条示例签到记录

## 新增迁移脚本

后续变更按 `V3__xxx.sql`、`V4__xxx.sql` 递增追加到 `base/src/main/resources/db/base/migration`，不要修改已应用的 `V1` / `V2`。
