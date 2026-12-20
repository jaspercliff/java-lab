# AGENTS.md

## 1. General Principles

- 默认使用简体中文回答。
- 代码、变量、类名、方法名使用英文。
- 技术解释尽量清晰、准确，避免不必要的复杂化。
- 优先使用简单、成熟、可维护的方案，避免过度设计。
- 不要为了展示技术而引入不必要的依赖。
- 不确定的地方先检查项目代码和官方文档，不要猜测 API。

## 2. Development Workflow

- 不要擅自删除用户已有代码、配置和文件。
- 未经允许，不要执行破坏性操作。
- 遵循项目现有的技术栈、目录结构、命名和代码风格。

## 3. Code Quality

- 遵循语言官方规范和主流社区最佳实践。
- 优先保证代码可读性、可维护性和可测试性。
- 避免重复代码，合理提取公共逻辑。
- 避免过度抽象和过度封装。
- 注意线程安全、资源释放和并发问题。
- 不要引入没有实际价值的设计模式。

## 4. Tech Stack

- 以项目现有技术栈和版本为准，不擅自升级、降级或替换依赖。
- 可以使用语言和框架提供的现代特性，但避免为了使用新特性而增加复杂度。

## 5. Technical Explanation

当解释技术知识时，优先按照以下结构：

1. 定义：是什么？
2. 解决的问题：为什么需要它？
3. 工作原理：内部如何实现？
4. 应用场景：什么时候使用？
5. 优缺点：带来了什么收益和复杂度？
6. 实际项目应用：在项目中如何使用？

根据问题复杂度调整解释深度，不必每次机械地使用全部结构。

## 6. 改动 bug

- 每次改动 bug 时加注释说明为什么改。

## 7. Java 工程约定

以下约定均对应本仓库真实实现；写代码时直接复用这些类与坐标，不要自行发明等价写法。

### 7.1 依赖注入

- Spring Bean 用 `@RequiredArgsConstructor` + `private final` 字段注入，禁止 `@Autowired` 字段注入。
- 参考 `dataAccess/postgres-demo` 的 `SysUserService`、`SysUserController`。

### 7.2 枚举

- 业务枚举实现 `common/common-core` 的 `com.jasper.api.IEnum<T>`，提供 `getCode()` / `getDesc()`。
- JSON 绑定用 `@JsonValue` 标注 `getCode()`，并提供 `@JsonCreator` 的静态 `parse(...)` 复用 `IEnum.parseOf(Class, Object)`（去空格、忽略大小写、数字 code 自动转换）。
- 字符串 code 参考 `spring-lab/web/mvc` 的 `OrderStatus`，数字 code 参考同目录 `Priority`；MyBatis-Plus 枚举还需实现 `com.baomidou.mybatisplus.annotation.IEnum<T>`。

### 7.3 属性映射

- DTO / Entity 转换一律用 MapStruct，禁止 `BeanUtils.copyProperties`。
- Spring 管理用 `@Mapper(componentModel = "spring")`（`UserConvert`）；非 Spring 场景用 `Mappers.getMapper(...)` 的 `INSTANCE`（`SysUserConvert`）。集合映射复用 `com.jasper.api.BaseConvert<S,T>`。
- 构建脚本统一声明 `libs.mapstruct` / `libs.mapstruct.processor` / `libs.mapstruct.lombok.binding`。

### 7.4 数据库脚本

- 建表与数据变更全部由 Flyway 管理：`src/main/resources/db/migration/V<n>__<描述>.sql`，只追加、不修改已应用版本。
- 依赖 `libs.flyway` + `libs.flyway.pg`（版本见 `gradle/libs.versions.toml`）；共用库的每个模块配置独立 `spring.flyway.table`，禁止 `clean()`，Hibernate 侧用 `ddl-auto=validate`。
- 参考 `dataAccess/jpa-demo/src/main/resources/db/migration/V1__create_jpa_schema.sql`。

### 7.5 依赖与常量

- 所有可启动模块必须引入 `implementation(project(":spring-boot-third:common-trace-spring-boot-starter"))`（参考 `dataAccess/jpa-demo/build.gradle.kts`）。
- MDC key 用 `com.jasper.constants.CommonConstants.TRACE_ID`；跨模块共享的字符串常量统一提到 `CommonConstants`，业务代码不散落字面量。

### 7.6 统一响应

- 响应统一为 `common/common-core` 的 `com.jasper.result.ApiResult<T>`。
- `common-web-spring-boot-starter` 的 `ApiResultResponseAdvice` 会自动把 `@ResponseBody` 返回值包装成 `ApiResult.success(body)`，**Controller 直接返回 DTO 即可，不要手写 `ApiResult.success(...)`**；`ApiResult` / `ResponseEntity` / `Resource` / SSE / 流式 / `void` / `/error` / `@IgnoreApiResult` 不参与包装。
- 失败响应用 `ApiResult.error(ResultCode.xxx)` / `error(IBusinessResultCode, message)`，或抛 `com.jasper.exception.BusinessException`（业务码为 `RB1001` 形式）；分页用 `PageResult.of(...)`。

### 7.7 common 工程

- 优先复用 `common/common-core` 工具类：`TimeTracker`、`JacksonUtils`、`StrUtil` / `BigDecimalUtil` / `DateUtil` / `FileUtil` 等；能力不足或有缺陷时优先修改完善 `common-core` 并重新发布，不要在业务模块另写一套。
- 计时用 `TimeTracker.measure(name, ...)`；只取耗时用 `TimeTracker.silent(name)` + `elapsedMillis()`，不要自行用 `System.currentTimeMillis()` / `Instant` / `Stopwatch` 做等价计时。

### 7.8 示例代码

- 生成代码要求生产级别；避免重复代码，但不要过度抽象和过度封装。
- 同一篇笔记 / 同一个 demo 里出现多种实现方式时，示例类名要各自区分（如 `UserConvert` 与 `SysUserConvert`），不要都叫同一个名字。
- 学习 demo 允许使用字面量便于阅读；实际业务代码不允许魔法值，字符串常量必须提前提取。
- 学习 demo 不写冷门、实际开发用不到的 API；不确定时先查本仓库源码与官方文档，不要猜 API。
