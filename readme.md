# readme 

```zsh 
mv ~/.cache/nvim/jdtls/java-lab ~/.cache/nvim/jdtls/java-lab.bak.$(date +%Y%m%d)
```


```yml

spring:
  config:
    import: classpath:lab-database.properties

  flyway:
    locations: classpath:db/migration
    schemas: your_schema
    default-schema: your_schema
    table: flyway_schema_history_your_module## base 
```


- 整个工程通用类

## build logic

gradle 依赖管理 

## common 

- 单独一个工程 通用模块 其他项目也可以导入
- **完整说明书见 [`common/readme.md`](common/readme.md)**（模块地图、工具类清单、脱敏用法、发布与踩坑）
- `common-core`：`ApiResult.code` 改为 String，系统码为 "400"/"500"，业务码为 "RB1001" 形式
- `IBusinessResultCode extends IEnum<String>`：`getCode()`=业务码、`getDesc()`=默认描述、`getMsg()`=i18n key；
  `IResultCode` 默认 `getI18nKey()` = "SYS" + 数字码。业务码与系统码分开两套枚举
- `BusinessException` 支持系统码枚举、业务码枚举、传统 String code 三种构造，均携带 i18nKey
- `common-security`：脱敏纯逻辑（`@Sensitive` / `SensitiveType` / `SensitiveFieldMatcher`），不依赖 Spring；
  `SensitiveType implements IEnum<String>`；发布坐标 `com.jasper:common-security:1.0.0`
- `TimeTracker` 新增 `silent(name)` 静默计时与 `elapsedMillis()`，供访问日志这类需要自定义日志级别的场景复用

## container 

- docker-compose-support使用的容器

## dataAccess 

- database（公共 PostgreSQL 数据源 + Flyway 迁移入口，统一连接参数和安全配置）
- jdbc（Statement / JDBC Batch 等原生 JDBC 示例，复用公共数据库模块）
- hikari-demo（HikariCP 全知识点：H2 零依赖演示 + JUnit 断言 + PostgreSQL 入口，覆盖配置/复用/事务重置/超时/泄漏检测/JMX）
- mybatis (PostgreSQL，原生 MyBatis 全知识点；复用公共 Flyway 入口 + `afterMigrate.sql` 回调管理脚本)
- mybatis-spring (PostgreSQL，MyBatis-Spring 一级缓存问题：无事务 SqlSession 不复用 / `@Transactional` 命中缓存 / 写操作清缓存 / 事务内缓存旧值脏读 / `localCacheScope=STATEMENT`)
- mybatis-plus-demo (PostgreSQL，MyBatis-Plus 全知识点：注解/CRUD/Wrapper/分页/插件/主键/枚举/TypeHandler/SQL 注入器等)
- postgres-demo (JDBC + Flyway，复用 base 的 public schema 迁移)
- jpa-demo (Spring Data JPA 全知识点：实体映射/Repository/JPQL+Criteria/事务传播/懒加载 N+1/二级缓存+查询缓存/Auditing；独立 `jpa_demo` schema，H2 测试 + PG 端到端，Flyway history `jpa_demo.flyway_schema_history_jpa`)
- sharding

> 数据库约定：所有关系型 demo 统一使用 `dataAccess/database` 管理的 PostgreSQL `java_lab` 库，
> 连接参数与 Flyway 公共配置集中在 `lab-database.properties`；建表 / 种子脚本仍由各模块按
> `db/migration/V*.sql` 版本化管理。多个模块共用 `java_lab` 库时各自使用独立的 schema history 表
> （`spring.flyway.table` / `Flyway.configure().table(...)`），并统一启用
> `baseline-on-migrate: true` + `baseline-version: 0`；共享库禁止 `flyway.clean()`。

## dataStructure 

- 数据结构

## infra-redis 

- jedis-spring-data-redis 
- jedisDemo 使用的testContainer(运行一个 JUnit 测试类 → 自动启动 Redis Docker 容器 → 测试 → 自动停止/清理容器 )


## microservice-lab

- 微服务综合示例（当前工程版本：Boot 3.5.16 / Cloud 2025.0.0 / Alibaba 2025.0.0.0 / RocketMQ 5.5.1）
- 一条下单链路串起 Nacos、Gateway、OpenFeign、Resilience4j、Seata AT、RocketMQ 事务/顺序/延迟/死信消息、
  Redis 缓存与 Redisson 锁、Flyway + MyBatis-Plus、MapStruct、traceId、统一 ApiResult 等
- 模块地图、启动顺序与知识点索引见 [`microservice-lab/README.md`](microservice-lab/README.md)

## spring-boot 

### common-trace-spring-boot-starter

- 全局traceId 

### common-security-spring-boot-starter

- 只是 Spring Boot 自动配置层：装配 `SensitiveFieldMatcher` 并绑定配置；
  纯脱敏逻辑在 common 工程的 `common-security` 模块，本 starter 以 `api` 依赖它
- `jasper.security.enabled=false` 关闭自动配置，用户自定义 matcher Bean 可覆盖
- 默认关键字 `password,pwd,token,secret,accessKey,authorization,credentials,phone,mobile,idCard`，
  用 `jasper.security.sensitive.fields` 覆盖
- 使用：`implementation(project(":spring-boot-third:common-security-spring-boot-starter"))`；
  非 Spring 项目直接用 `com.jasper:common-security:1.0.0`

### common-web-spring-boot-starter

- 错误文案国际化：`WebI18nAutoConfiguration` 注册 MessageSource，basename 默认 `i18n/system`（SYS400、VALIDATION_BODY 等）
  与 `i18n/business`（RB9999=stock not enough），按 Accept-Language 切换；
  可用 `jasper.web.i18n.basenames` / `.encoding` 覆盖，key 不存在时回退默认文案
- ApiResult.code 为字符串：业务异常返回 RB1001 这类业务码，系统异常返回 "400"/"500"
- 校验异常的 `rejectedValue` 经 security starter 脱敏，密码/token 不回显；访问日志复用同一份敏感字段配置
- 全局异常处理，统一返回 common 的 `ApiResult`：业务异常、三类参数校验异常、请求体/参数错误、
  405/404/413/415、下游调用 502/503，兜底 500；500 默认不暴露异常 message（日志始终打完整堆栈）
- 成功响应自动包装 `ApiResult.success`，`@IgnoreApiResult` 可跳过；ResponseEntity/文件/SSE 自动跳过
- 请求访问日志（方法/URI/脱敏参数/状态码/耗时/traceId），耗时复用 common-core 的 `TimeTracker.silent()`（nanoTime），慢请求与 5xx 走 WARN
- Jackson 全局约定：`yyyy-MM-dd HH:mm:ss`、`Asia/Shanghai`、Long/BigInteger 转字符串、忽略 null
- 只装配在 Servlet Web 应用；总开关 `jasper.web.enabled=false`，
  子开关 `jasper.web.response.enabled`、`jasper.web.access-log.enabled`、`jasper.jackson.enabled`；
  自定义 Bean 可覆盖各能力，`jasper.web.expose-exception-message=true` 放开 500 文案
- 使用：`implementation(project(":spring-boot-third:common-web-spring-boot-starter"))`

### common-spring-boot-starter

- 聚合 starter，一次引入 `common-trace`、`common-security`、`common-web` 三个 starter，适合标准 Servlet Web 应用
- 使用：`implementation(project(":spring-boot-third:common-spring-boot-starter"))`

### spring-boot-starter-jdbc-demo 

- jdbcTemplate and jdbcClient

### spring-boot-starter-validation-demo

- Bean Validation 全知识点：jakarta 约束注解、@Valid 级联、分组/组序列、@Validated 方法级校验、
  自定义约束（字段级 + 类级跨字段）、ConstraintValidator 注入 Spring Bean、i18n 错误文案、
  fail-fast、全局异常处理（MethodArgumentNotValidException / ConstraintViolationException 等）

### spring-boot-starter-security-demo

- PostgreSQL 动态 RBAC：独立 `security_demo` schema、Flyway 建表/种子数据、用户-角色-权限多对多关系
- 自定义 `UserDetailsService` 动态加载 `ROLE_*` 与操作权限，BCrypt 密码、表单登录、HTTP Basic、Session 与登出
- `SecurityFilterChain` URL 授权 + `@EnableMethodSecurity` / `@PreAuthorize` 方法级授权，支持角色/权限分配与撤销
- 保留默认 CSRF 防护，14 个真实 PostgreSQL MockMvc 测试覆盖认证、越权、动态授权和会话失效
- 启动命令、账号、接口与生产注意事项见 [模块 README](spring-boot/spring-boot-starter-security-demo/README.md)

### springdoc-demo

- springdoc-openapi 2.10.0 + Swagger UI（对应 Spring Boot 3.5.x；3.x 才对应 Boot 4），页面 `/swagger-ui.html`，描述 `/v3/api-docs` 与 `.yaml`
- 两个 Controller：`KnowledgeController`（实战写法，仅必要注解）+ `OpenApiAdvancedController`（高级注解演示），覆盖 springdoc / OpenAPI 全部注解、扩展点与配置项
- 所有响应统一为 common 工程的 `ApiResult<T>`，并引入 `common-trace-spring-boot-starter` 写入 MDC traceId
- 知识点索引、版本坑与实测结论见模块内 `readme.md`

### springdoc-xh-generator

- 读取 springdoc 的 `/v3/api-docs`，生成 xh 请求脚本（脚本保持简洁：打开即见 `xh` 命令）：
  一个 Controller/tag 一个目录，GET 查询合并到该目录的 `queries.sh`（交互选择或命令行传参），
  其余维护请求一接口一脚本、JSON body 用 `jaq -n` 整块生成。详见该模块 README。

### spring-boot-starter-cache-demo

- Spring Cache 全知识点：`@Cacheable`/`@CachePut`/`@CacheEvict`/`@Caching`/`@CacheConfig`、自定义 KeyGenerator/CacheErrorHandler
- 三种 CacheManager（Simple/Caffeine/Redis）用 `@Primary` + `@Qualifier` 切换；profile：`local`（默认零依赖）/ `redis`
- 缓存穿透（空值 + Guava BloomFilter）、击穿（`sync=true` + 逻辑过期）、雪崩（TTL 随机抖动 + Caffeine L1 / Redis L2 多级缓存）

## spring-lab

### web/servlet · web/mvc · web/webflux

- `web/servlet`：原生 Servlet 三大器（Servlet/Filter/Listener），`@WebServlet` vs `ServletRegistrationBean`、order、DispatcherType、forward/redirect/异步/上传
- `web/mvc`：参数绑定全场景 + `@InitBinder`/枚举(`IEnum`)绑定、`HandlerInterceptor`、自定义参数解析器/返回值处理器、`@RestControllerAdvice` 统一 `ApiResult`
- `web/webflux`：注解式 + `RouterFunction` 函数式端点、`WebFilter` + Reactor Context trace 透传、背压/错误处理/`Retry.backoff`、SSE、WebClient

### dataAccess（Spring 事务）

- 事务三接口 + `TransactionTemplate` 编程式事务、声明式事务全部属性
- 七种传播行为各有独立内外层方法并用测试断言落库结果；四级隔离 + 脏读/不可重复读/幻读 + 回滚规则反例
- DAO 分层（controller → service → repository → JdbcClient），Flyway 独立 history 表 `flyway_schema_history_spring_tx`

## infra-xxl-job

- XXL-JOB 2.5.0 执行器：BEAN 任务四件套、GLUE 示例、分片广播（`XxlJobHelper.getShardIndex/getShardTotal`，2.5.0 已移除 `ShardingUtil`）、Open API 动态任务、阻塞策略/失败重试/路由策略
- 无 admin 也能启动：`/api/xxljob/**` 提供零依赖本地模拟与配置查看

## service-invocation

### grpc

- 原生 gRPC Java：proto 定义（enum/oneof/map/bytes/Timestamp）+ 四种 RPC（一元/服务端流/客户端流/双向流）+ 自定义 `@GrpcService` 与 Server 生命周期
- 客户端/服务端拦截器做 traceId 经 Metadata 透传（复用 common-trace 的 `TraceIdProvider`）；REST 桥接层统一 `ApiResult`，curl 可验证
- protobuf 插件需显式声明 protoc/protoc-gen-grpc-java 的 native classifier（详见模块 README「编译坑」）

### dubbo

- Dubbo 3.3.7：接口/实现分离（`api`/`provider`/`consumer`）、直连（默认）vs Nacos 注册中心 profile、四种负载均衡、超时/重试/failover/failfast、异步调用、`RpcContext` + MDC trace 透传（SPI Filter）

