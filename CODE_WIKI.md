# T3A 项目代码 Wiki (V1.0)

> 基于 Spring Boot 3.x + Sa-Token + MyBatis-Plus 的企业级 RBAC 权限管理系统

---

## 目录

1. [项目概述](#1-项目概述)
2. [技术栈与依赖](#2-技术栈与依赖)
3. [项目架构设计](#3-项目架构设计)
4. [模块详细说明](#4-模块详细说明)
5. [核心机制原理](#5-核心机制原理)
6. [关键类与函数速查](#6-关键类与函数速查)
7. [数据库设计](#7-数据库设计)
8. [配置文件详解](#8-配置文件详解)
9. [项目运行与部署](#9-项目运行与部署)
10. [开发规范与最佳实践](#10-开发规范与最佳实践)

---

## 1. 项目概述

### 1.1 项目定位

T3A 是一个 **Template for Authentication, Authorization, and Audit**（认证、授权、审计模板），作为企业级后端系统的基础脚手架。它提供了一套开箱即用的权限管理方案，开发者可以基于此快速构建业务系统。

### 1.2 核心能力

| 能力模块 | 功能说明 |
|---------|---------|
| **认证 (Authentication)** | 双 Token 机制（Access Token + Refresh Token），JWT 签名，支持"记住我" |
| **授权 (Authorization)** | 基于 Sa-Token 的 RBAC 权限模型，角色+权限码双重校验 |
| **审计 (Audit)** | 声明式注解 + AOP 切面，自动记录操作日志与安全审计日志 |
| **用户管理** | 用户 CRUD、Excel 导入/导出、流式分页处理防 OOM |
| **字典管理** | 通用字典数据，一次性全量加载，前端高效渲染 |
| **缓存体系** | JetCache 二级缓存（Caffeine 本地 + Redis 远程），防击穿保护 |
| **安全加密** | RSA+AES 混合加密登录请求、BCrypt 密码存储、Druid 密码加密 |
| **验证码** | 滑块/点选图形验证码（AJ-Captcha），Redis 存储校验 |

### 1.3 版本信息

| 项目 | 版本 |
|------|------|
| Java | 17 |
| Spring Boot | 3.5.14 |
| MyBatis-Plus | 3.5.16 |
| Sa-Token | 1.45.0 |
| Druid | 1.2.23 |

---

## 2. 技术栈与依赖

### 2.1 核心依赖一览

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.5.14</version>
</parent>
```

| 分类 | 依赖 | 版本 | 用途 |
|------|------|------|------|
| **Web框架** | spring-boot-starter-web | 3.5.14 | REST API 基础 |
| **认证框架** | sa-token-spring-boot3-starter | 1.45.0 | 权限认证核心 |
| **ORM** | mybatis-plus-spring-boot3-starter | 3.5.16 | 数据持久化 |
| **数据源** | druid-spring-boot-3-starter | 1.2.23 | 数据库连接池+监控 |
| **缓存** | jetcache-starter-redis-lettuce | 2.7.8 | 二级缓存框架 |
| **缓存** | caffeine | 3.2.2 | 本地缓存 |
| **KV存储** | spring-boot-starter-data-redis | 3.5.14 | Redis 客户端 |
| **文档存储** | spring-boot-starter-data-mongodb | 3.5.14 | MongoDB 支持 |
| **工具库** | hutool-all | 5.8.43 | 通用工具集 |
| **Excel** | easyexcel | 3.3.2 | Excel 读写 |
| **API文档** | knife4j-openapi3-jakarta-spring-boot-starter | 4.6.0 | 接口文档 UI |
| **验证码** | captcha-spring-boot-starter | 1.4.0 | 图形验证码 |
| **安全** | spring-boot-starter-security | 3.5.14 | BCrypt 密码加密 |
| **邮件** | spring-boot-starter-mail | 3.5.14 | 邮件发送 |
| **模板** | spring-boot-starter-thymeleaf | 3.5.14 | 邮件模板 |
| **数据库迁移** | flyway-core / flyway-mysql | 12.5.0 | 版本化 SQL 迁移 |
| **数据库文档** | screw-core | 1.0.5 | 生成 DB 结构文档 |

### 2.2 依赖架构图

```
┌────────────────────────────────────────────────────────────┐
│                    Spring Boot 3.x (Core)                  │
└────────────────────────────────────────────────────────────┘
                              │
              ┌───────────────┼───────────────┐
              ▼               ▼               ▼
        ┌──────────┐    ┌──────────┐    ┌──────────┐
        │ Sa-Token │    │MyBatis-Plus│  │  Druid   │
        │ (认证授权)│    │ (ORM)      │  │ (连接池) │
        └──────────┘    └──────────┘    └──────────┘
              │               │               │
              ▼               ▼               ▼
        ┌──────────┐    ┌──────────┐    ┌──────────┐
        │  Redis   │    │  MySQL   │    │  Flyway  │
        │ (JetCache)│    │ (8.0+)   │    │ (DDL迁移)│
        └──────────┘    └──────────┘    └──────────┘
              │
        ┌──────────┐
        │ Caffeine │ (本地一级缓存)
        └──────────┘
```

---

## 3. 项目架构设计

### 3.1 目录结构

```
/workspace
├── pom.xml                                            # Maven 配置
├── src/main/java/com/zoujiangping/t3a
│   ├── SpringbootT3aApplication.java                  # 启动类（@EnableCaching, @EnableMethodCache）
│   ├── auth/                                          # 认证模块（Authentication + Authorization + Audit）
│   │   ├── annotation/                                # 自定义审计/权限注解
│   │   │   ├── Audit.java                             # 审计注解（纯日志）
│   │   │   ├── Perm.java                              # 权限注解（权限码+审计）
│   │   │   └── Role.java                              # 角色注解（角色码+审计）
│   │   ├── aspect/                                    # AOP 切面
│   │   │   ├── SysAuditLogAspect.java                 # 审计日志切面（环绕通知）
│   │   │   └── SysAuditLogPointcuts.java              # 切点定义
│   │   ├── controller/                                # HTTP 入口
│   │   │   ├── AuthController.java                    # 登录/登出/刷新Token
│   │   │   └── AuthCaptchaController.java             # 验证码获取/校验
│   │   ├── domain/                                    # 实体模型
│   │   │   ├── SysAuditLog.java                       # 审计日志实体
│   │   │   └── SysLoginLog.java                       # 登录日志实体
│   │   ├── mapper/                                    # MyBatis-Plus Mapper
│   │   ├── service/                                   # 业务服务
│   │   │   ├── impl/
│   │   │   │   ├── AuthServiceImpl.java               # 认证核心逻辑
│   │   │   │   ├── CaptchaRedisServiceImpl.java       # 验证码 Redis 存储
│   │   │   │   └── SysAuditLogServiceImpl.java        # 审计日志 CRUD
│   │   │   └── AuditLogAsyncService.java              # 异步日志写入服务
│   │   └── spi/                                       # SPI 扩展接口（核心解耦机制）
│   │       ├── IAuthSysUser.java                      # 用户模型契约
│   │       └── IAuthSysUserService.java               # 用户服务契约
│   │
│   ├── common/                                        # 公共模块（跨模块复用）
│   │   ├── annotation/
│   │   │   └── Log.java                               # 操作日志注解
│   │   ├── aspect/
│   │   │   ├── SysLogAspect.java                      # 日志切面（基础）
│   │   │   └── SysOperLogAspect.java                  # 操作日志切面（业务）
│   │   ├── base/                                      # 基类
│   │   │   ├── BaseEntity.java                        # 所有 PO 的父类（审计字段）
│   │   │   ├── LogBaseEntity.java                     # 日志类基类（含IP/UA等）
│   │   │   └── TreeNode.java                          # 树形结构接口
│   │   ├── config/                                    # 配置类
│   │   │   ├── properties/
│   │   │   │   ├── EmailProperties.java               # 邮件配置属性
│   │   │   │   └── SaTokenWhiteListProperties.java    # 白名单路径配置
│   │   │   ├── threadpool/
│   │   │   │   ├── AuditLogThreadPoolConfig.java      # 审计日志线程池
│   │   │   │   └── OperLogThreadPoolConfig.java       # 操作日志线程池
│   │   │   ├── DruidConfig.java                       # Druid 数据源配置
│   │   │   ├── JacksonConfig.java                     # JSON 序列化配置
│   │   │   ├── Knife4jConfig.java                     # API 文档配置
│   │   │   ├── MongoDbConfig.java                     # MongoDB 配置（去 _class）
│   │   │   ├── MyBatisPlusConfig.java                 # MP 分页+自动填充
│   │   │   ├── RedisConfig.java                       # Redis + 二级缓存
│   │   │   ├── SaTokenConfig.java                     # Sa-Token 拦截器+JWT
│   │   │   ├── ScrewDocConfig.java                    # Screw 文档生成配置
│   │   │   ├── SecurityConfig.java                    # Spring Security（BCrypt+CSRF关闭）
│   │   │   └── WebMvcConfig.java                      # Web MVC 配置
│   │   ├── constant/
│   │   │   ├── BizConstant.java                       # 业务常量
│   │   │   ├── BizStatus.java                         # 操作状态枚举
│   │   │   ├── BizType.java                           # 业务类型枚举
│   │   │   ├── BrowserType.java                       # 浏览器类型枚举
│   │   │   ├── CryptoConstant.java                    # 加密常量（密钥等）
│   │   │   └── OSType.java                            # 操作系统类型枚举
│   │   ├── convertor/
│   │   │   └── EnabledStatusConverter.java            # 状态转换器
│   │   ├── event/                                     # Spring 事件
│   │   │   ├── SysUserRegisteredEvent.java            # 用户注册事件
│   │   │   └── SysUserUpdatedEvent.java               # 用户更新事件
│   │   ├── exception/
│   │   │   ├── BizException.java                      # 业务异常
│   │   │   ├── GlobalException.java                   # 全局异常处理器
│   │   │   ├── SecurityException.java                 # 安全异常
│   │   │   └── UtilException.java                     # 工具类异常
│   │   ├── listener/
│   │   │   ├── GenericExcelImportListener.java        # Excel 导入监听器（流式）
│   │   │   └── SysUserCacheListener.java              # 用户缓存同步监听器
│   │   ├── rest/
│   │   │   ├── ApiCode.java                           # 响应状态码枚举
│   │   │   └── ApiResponse.java                       # 统一响应封装
│   │   ├── serializer/
│   │   │   └── PasswordSerializer.java                # 密码序列化器（JSON 脱敏）
│   │   └── util/                                      # 工具类集合
│   │       ├── AuthUtil.java                          # 认证信息提取
│   │       ├── BizLogUtil.java                        # 业务日志辅助
│   │       ├── DecryptUtil.java                       # RSA+AES 解密
│   │       ├── EmailSenderUtil.java                   # 邮件发送
│   │       ├── ExcelUtil.java                         # Excel 读写（泛型工具类）
│   │       ├── JsonUtil.java                          # JSON 工具
│   │       ├── MemcachedUtil.java                     # Memcached 客户端
│   │       ├── MongoDbUtil.java                       # MongoDB 操作
│   │       ├── OperLogUtil.java                       # 操作日志工具
│   │       ├── RedisUtil.java                         # Redis 静态工具类
│   │       ├── SensitiveUtil.java                     # 敏感数据脱敏
│   │       ├── TreeUtil.java                          # 树结构构建
│   │       └── WebUtil.java                           # Web 请求辅助（取 IP/UA 等）
│   │
│   └── system/                                        # 业务模块（用户管理+字典）
│       ├── controller/
│       │   ├── ScrewDocController.java                # 数据库文档生成接口
│       │   ├── SysDictDataController.java             # 字典数据接口
│       │   ├── SysUserController.java                 # 用户管理接口
│       │   └── TestController.java                    # 功能测试接口
│       ├── domain/
│       │   ├── dto/
│       │   │   ├── EncryptedLoginQuery.java           # 加密登录请求 DTO
│       │   │   ├── LoginUserDTO.java                  # 登录响应 DTO（含双 Token）
│       │   │   ├── SortDTO.java                       # 排序 DTO
│       │   │   ├── SysUserExportExcelDTO.java         # 导出用户 DTO
│       │   │   └── SysUserImportExcelDTO.java         # 导入用户 DTO
│       │   ├── po/
│       │   │   ├── SysDictData.java                   # 字典数据 PO
│       │   │   ├── SysDictType.java                   # 字典类型 PO
│       │   │   ├── SysOperLog.java                    # 操作日志 PO
│       │   │   └── SysUser.java                       # 用户 PO（实现 IAuthSysUser SPI）
│       │   ├── vo/
│       │   │   └── MenuTreeVO.java                    # 菜单树 VO
│       │   └── SysUserQuery.java                      # 用户查询条件 DTO
│       ├── mapper/
│       │   ├── ISysDictDataMapper.java
│       │   ├── ISysOperLogMapper.java
│       │   └── ISysUserMapper.java                    # 含自定义多表关联查询
│       ├── repository/
│       │   └── ISysUserRepository.java                # 预留仓储接口
│       └── service/
│           ├── impl/
│           │   ├── AuthSysUserServiceImpl.java        # SPI 实现（用户加载）
│           │   ├── ScrewDocServiceImpl.java           # DB 文档生成服务
│           │   ├── SysDictDataServiceImpl.java        # 字典业务
│           │   ├── SysOperLogServiceImpl.java         # 操作日志 CRUD
│           │   └── SysUserServiceImpl.java             # 用户核心业务（含二级缓存）
│           └── OperLogAsyncService.java               # 操作日志异步写入

└── src/main/resources/
    ├── application.yml                                # 主配置文件
    ├── log4j2-dev.xml                                 # Log4j2 日志配置
    ├── sql/flyway/migration/                          # Flyway 迁移脚本
    │   ├── V1__create_sys_user.sql                    # 创建用户表
    │   ├── V2__add_columns_sys_user.sql               # 用户表加字段
    │   ├── V3__create_role_perms.sql                  # 角色权限表
    │   ├── V4__create_system_dicts.sql                # 字典表
    │   └── V5__create_audit_oper_log.sql              # 审计/操作日志表
    ├── com/zoujiangping/t3a/system/mapper/
    │   └── ISysUserMapper.xml                         # 自定义 SQL（多表关联）
    ├── images/                                        # 验证码素材
    │   ├── jigsaw/                                    # 滑块底图
    │   └── pic-click/                                 # 点选图片
    └── templates/emails/
        └── templateEmail.html                         # 邮件模板
```

### 3.2 核心架构模式

#### 3.2.1 SPI（服务提供者接口）解耦设计

```
     认证模块 (auth)                        业务模块 (system)
┌─────────────────────┐           ┌─────────────────────────┐
│  IAuthSysUser       │◄── SPI ───┤  SysUser implements      │
│  (接口契约)         │           │  IAuthSysUser (实现类)    │
│                     │           │                         │
│  IAuthSysUserService│◄── SPI ───┤  AuthSysUserServiceImpl  │
│  (接口契约)         │           │  implements              │
│                     │           │  IAuthSysUserService     │
└─────────────────────┘           └─────────────────────────┘
           ▲                                    ▲
           │                                    │
           └────────────── Spring 容器注入 ─────┘
```

**设计意图**：`auth` 模块不依赖 `system` 模块的具体实现类。通过 `IAuthSysUser` 和 `IAuthSysUserService` 两个 SPI 接口，实现认证逻辑与业务用户模型的解耦。新增业务模块时，只需实现这两个接口即可复用认证体系。

#### 3.2.2 分层架构

| 层级 | 说明 | 核心文件 |
|------|------|---------|
| **Controller 层** | HTTP 入口，参数校验，响应封装 | `*Controller.java` |
| **Service 层** | 业务逻辑，事务管理，缓存控制 | `*ServiceImpl.java` |
| **Mapper 层** | 数据访问，ORM 映射 | `ISys*Mapper.java` + XML |
| **Domain 层** | 数据模型（PO/DTO/VO） | `SysUser.java`, `LoginUserDTO.java` |
| **切面层** | 横切关注点（日志/审计/权限） | `SysAuditLogAspect.java`, `SysOperLogAspect.java` |
| **公共层** | 跨模块复用（工具/配置/异常） | `common/` 下所有类 |

#### 3.2.3 事件驱动架构

使用 Spring `ApplicationEvent` + `TransactionalEventListener` 实现业务与缓存的解耦：

```
用户注册/更新 → 发布事件 → 监听器（事务提交后）→ 缓存操作
                  │
                  ├─ SysUserRegisteredEvent → @CachePut 写入缓存
                  └─ SysUserUpdatedEvent → @CacheEvict 清除缓存
```

**关键收益**：避免"数据库回滚但缓存已写入"的一致性问题。

---

## 4. 模块详细说明

### 4.1 Auth 模块（认证/授权/审计）

#### 4.1.1 登录流程（`AuthServiceImpl.login()`）

```
客户端请求 POST /auth/login
        │
        ▼
   [EncryptedLoginQuery]
   ├── data: AES加密的业务JSON
   └── key: RSA加密的AES密钥
        │
        ▼
  1. 获取客户端IP/UA/地理位置（WebUtil）
  2. RSA 解密 AES 密钥（DecryptUtil）
  3. AES 解密真实数据 → {username, password, captchaKey, captchaValue, rememberMe}
  4. 验证码校验（AJ-Captcha + Redis）
  5. 从 SPI(AuthSysUserServiceImpl) 加载用户 → SysUser
  6. BCrypt 密码比对（Spring Security PasswordEncoder）
  7. 登录成功日志（SysLoginLog → 异步线程池）
  8. Sa-Token 写入 Session（roles/permissions/menus）
  9. 生成 Access Token（Sa-Token + JWT Mixin）
 10. 生成 Refresh Token（自签名 RSA-JWT）
 11. Refresh Token ↔ userId 双向映射写入 Redis
 12. 组装 LoginUserDTO 返回
        │
        ▼
{accessToken, refreshToken, userId, username, roles[], permissions[], menus[]}
```

#### 4.1.2 双 Token 机制

| Token 类型 | 生成器 | 存储 | 有效期 | 用途 |
|-----------|--------|------|--------|------|
| **Access Token** | Sa-Token (JWT Mixin) | Redis（Sa-Token管理） | 30分钟 | 每次请求 Header 携带 |
| **Refresh Token** | RSA 私钥自签名 | Redis（双向映射） | 记住我则更长 | 仅在 Access Token 过期时调用 `/auth/refresh` |

**Refresh Token 双向映射设计**：
```
key=refresh_token:{refreshToken} → {userId, expireTime}   # 正向：用Token查用户
key=refresh_token_reverse:{userId} → {refreshToken}        # 反向：用用户查Token（登出时用）
```

#### 4.1.3 权限注解体系

三个注解分层设计，统一由 `SysAuditLogAspect` 拦截：

| 注解 | 作用域 | 鉴权 | 审计 | 典型场景 |
|------|--------|------|------|---------|
| `@Audit` | 方法/类 | ❌ | ✅ | 无权限要求但需要记录的操作 |
| `@Perm(value="user:add", oper="新增用户")` | 方法 | ✅（权限码） | ✅ | 需权限码的业务操作 |
| `@Role(value="ADMIN", oper="管理员操作")` | 方法 | ✅（角色） | ✅ | 需特定角色的操作 |

**`@Perm` 实现原理**：它是 `@SaCheckPermission` 的组合注解（meta-annotation），通过 `@AliasFor` 将属性映射到原生注解。`SaTokenConfig.rewrite()` 让 Sa-Token 识别合并后的元注解。

#### 4.1.4 审计日志切面（`SysAuditLogAspect`）

核心流程：
1. **环绕通知拦截** → 解析目标方法上的 `@Audit`/`@Perm`/`@Role`
2. **上下文采集** → IP(WebUtil.getClientIP)、UA、地理位置、URL、HTTP方法、traceId(UUID)、当前用户
3. **业务类型推断** → 注解优先 → HTTP方法兜底（POST→INSERT, PUT→UPDATE, DELETE→DELETE, GET→QUERY）
4. **操作描述生成** → 注解 `oper` 属性 → 权限码/角色码 → 兜底 `类名#方法名`
5. **参数脱敏** → `SensitiveUtil.maskAll` 全量 JSON 脱敏
6. **调用目标方法** → 捕获异常但不吞掉（重新向上抛出）
7. **记录结果** → 响应 code、成功/失败标识、异常信息
8. **异步落库** → `AuditLogAsyncService` 提交到专用线程池

**条件装配**：`@ConditionalOnProperty(prefix="auth.audit", name="enabled", havingValue="true", matchIfMissing=true)`，默认可用，配置关闭则不生效。

---

### 4.2 Common 模块（公共基础设施）

#### 4.2.1 统一响应格式（`ApiResponse` + `ApiCode`）

```json
{
    "code": "200",
    "msg": "操作成功",
    "data": { ... },
    "timestamp": 1718000000000
}
```

**设计要点**：
- `ApiResponse` 私有构造器 + 静态工厂方法，强制规范使用
- `ApiCode` 是 **枚举**（非字符串常量），关联 HTTP 状态码，支持消息格式化 `{0}`/`{1}`
- 动态消息限制 200 字符，防止敏感信息泄露

#### 4.2.2 全局异常处理（`GlobalException`）

```
@RestControllerAdvice 统一拦截
       │
       ├─ BizException → 使用 ApiCode 对应信息响应
       ├─ ValidationException/ConstraintViolationException → 参数校验失败
       ├─ NotLoginException/NotRoleException/NotPermissionException → Sa-Token异常
       └─ 其他所有 Throwable → 兜底返回 INTERNAL_ERROR(500)，不暴露堆栈
```

#### 4.2.3 实体继承体系

```
BaseEntity（所有数据库表共用字段）
├── createBy / createTime（INSERT 自动填充）
├── updateBy / updateTime（UPDATE 自动填充）
└── remark
    ▲
    │
LogBaseEntity（日志表专用，继承 BaseEntity）
├── moduleTitle / operDesc / bizType
├── requestUrl / requestMethod / methodName
├── requestIp / ipLocation / userAgent
├── browser / osType
├── userId / username
├── requestParams / responseResult
├── isSuccess / statusCode / errorMsg
├── costTime / traceId
    ▲
    │
├── SysAuditLog（安全审计日志表）
├── SysOperLog（业务操作日志表）
└── SysLoginLog（登录日志表）
```

**自动填充**：`MyBatisPlusConfig.metaObjectHandler()` 实现 `insertFill`/`updateFill`，注入当前用户名作为 createBy/updateBy。

#### 4.2.4 二级缓存配置（`RedisConfig` + `SaTokenConfig`）

```
JetCache 二级缓存架构

     应用节点 1                应用节点 2
┌──────────────────┐      ┌──────────────────┐
│ Caffeine (本地)   │      │ Caffeine (本地)   │  ← 一级缓存，内存级，极快
│ @Cached(expire=60s)│     │ @Cached(expire=60s)│  但是各节点独立
└────────┬─────────┘      └────────┬─────────┘
         │                         │
         └────────────┬────────────┘
                      ▼
              Redis (分布式) ← 二级缓存，跨节点共享
              @Cached(expire=3600s, cacheType=BOTH)
                      │
                      ▼
                  MySQL 数据库
```

**缓存穿透保护**：`@CachePenetrationProtect` 注解，同一 key 并发请求时只有一个线程去查 DB，其余等待。

#### 4.2.5 Redis 工具类（`RedisUtil`）

特点：
- **静态方法调用**：通过 `@Autowired` setter 注入静态 `RedisTemplate`，业务代码无需注入
- **泛型安全**：`getObject()` 智能处理 Jackson 反序列化的 `LinkedHashMap`
- **全类型支持**：String / Hash / List / Set / ZSet 五种数据结构
- **异常转换**：统一转为 `BizException`，前端友好

#### 4.2.6 Excel 工具类（`ExcelUtil<T>`）

泛型工具类，主要能力：

| 方法 | 适用场景 | 特点 |
|------|---------|------|
| `exportExcel()` | 小数据量导出 | 一次性写入 |
| `exportExcelWithPage()` | 大数据量导出 | 分页流式写入 `PageDataProvider` 回调，防 OOM |
| `exportExcelWithErrors()` | 导入失败反馈 | 含 `errorMsg` 字段的结果表 |
| `importTemplateExcel()` | 模板下载 | 空表头 / 带示例数据 |
| `importExcel()` | 小数据量导入 | 同步读取，直接返回 List |
| `importExcelAsync()` | 大数据量导入 | 配合 `ReadListener` 流式分批入库 |

#### 4.2.7 RSA+AES 混合加密工具（`DecryptUtil`）

```
前端加密流程：                             后端解密流程：
1. 随机生成 AES Key (32字节)               1. RSA私钥解密 AES Key (DecryptUtil)
2. 随机生成 IV (16字节)                    2. Base64 解码 IV
3. AES-CBC-PKCS7 加密业务JSON              3. 校验 IV 长度 !=16 抛异常
4. RSA 公钥加密 AES Key                    4. AES-CBC-PKCS5 解密业务数据
5. Base64 编码后发送                       5. 返回 UTF-8 明文
```

**密钥管理**：RSA 密钥对在 `CryptoConstant` 中定义（生产环境建议通过环境变量注入）。

---

### 4.3 System 模块（业务核心）

#### 4.3.1 用户核心服务（`SysUserServiceImpl`）

**缓存策略**（JetCache 注解式二级缓存）：

| 方法 | 缓存注解 | 说明 |
|------|---------|------|
| `selectSysUserById(id)` | `@Cached(name="sysUser:", key="#id", cacheType=BOTH)` | 读缓存，双级缓存 |
| `register(user)` | `@CachePut(name="sysUser:", key="#user.id")` | 注册后写入缓存 |
| `updateSysUserById(user)` | `@CacheUpdate(name="sysUser:", key="#user.id")` | 更新后刷新缓存 |
| `deleteSysUserById(id)` | `@CacheInvalidate(name="sysUser:", key="#id")` | 删除后清缓存 |

**流式导入导出**：
- 导出：`getExportUserListPage()` 实现 `PageDataProvider` 接口，每次拉 1000 条
- 导入：`batchImportUsers()` + `GenericExcelImportListener` 监听器，每满 100 条批量插入

#### 4.3.2 用户管理接口（`SysUserController`）

| 端点 | 方法 | 权限 | 说明 |
|------|------|------|------|
| `/user/list/page` | POST | `system:user:query` | 分页查询用户 |
| `/user/{id}` | GET | `system:user:query` | 查询单个用户 |
| `/user/register` | POST | `system:user:add` | 新增用户 |
| `/user/update` | PUT | `system:user:edit` | 更新用户 |
| `/user/{id}` | DELETE | `system:user:remove` | 删除用户 |
| `/user/batch` | DELETE | `system:user:remove` | 批量删除 |
| `/user/export` | GET | `system:user:export` | 导出用户（流式） |
| `/user/export2` | GET | `system:user:export` | 导出用户（分页） |
| `/user/import` | POST | `system:user:import` | 导入用户（流式） |
| `/user/import2` | POST | `system:user:import` | 导入用户（批量） |
| `/user/template` | GET | - | 下载导入模板 |

#### 4.3.3 数据库文档生成（`ScrewDocController` + `ScrewDocServiceImpl`）

- **接口**：`GET /screw/doc`
- **流程**：从 YAML 读取配置 → Druid ConfigTools 解密密码 → 构建 Screw 引擎（Freemarker 模板+HTML输出）→ 生成到 `doc/db/` 目录 → 校验文件存在性并返回路径
- **表名单**：默认 `sys_user` + 配置中的额外表

---

## 5. 核心机制原理

### 5.1 Sa-Token + JWT 混合模式

`SaTokenConfig.stpLogic()` 注册 `StpLogicJwtForMixin`：

- **JWT Payload 承载用户信息**（username/roles 等）→ 无需额外查库
- **Session 状态由 Redis 管理** → 支持主动失效
- **优势**：无需每请求查库 + 支持服务端主动踢人下线

### 5.2 Spring Security 的角色定位

`SecurityConfig` 中 Spring Security **仅提供两个基础设施**：

1. **`PasswordEncoder` Bean**：BCryptPasswordEncoder，强度 10（`CryptoConstant`）
2. **`FilterChain` 放行所有请求**：关闭 CSRF，Session 设为 STATELESS

**真正的权限校验完全交给 Sa-Token**（Sa-Token 拦截器 + 注解）。这样做避免了 Spring Security 复杂配置，同时保留了密码加密的工业级实现。

### 5.3 Sa-Token 拦截器链

`SaTokenConfig.addInterceptors()` 注册拦截器：

```
请求 → Sa-Token 登录拦截器 → 检查 Token → 放行/返回 401
                │
                ▼
        白名单路径 (SaTokenWhiteListProperties)
        ├── /auth/login, /auth/refresh
        ├── /captcha2/**
        ├── /dict/list, /user/register
        ├── /actuator/**, /druid-admin/**, /screw/doc
        └── /test/**
```

### 5.4 线程池异步日志

**两套独立线程池**：

| 线程池 | 配置类 | 核心/最大线程 | 队列容量 | 用途 |
|--------|--------|--------------|---------|------|
| `audit-log-thread-pool` | `AuditLogThreadPoolConfig` | 2 / 4 | 500 | 安全审计日志（不能丢，队列小） |
| `oper-log-thread-pool` | `OperLogThreadPoolConfig` | 2 / 4 | 1000 | 业务操作日志（量大，可丢弃） |

**提交方式**：`AuditLogAsyncService.save()` → `@Async("audit-log-thread-pool")` → 提交到线程池 → 独立线程写入 MySQL

### 5.5 Flyway 版本化数据库迁移

- **位置**：`classpath:sql/flyway/migration`
- **命名规范**：`V{版本号}__{描述}.sql`（注意是双下划线）
- **执行顺序**：按版本号从小到大
- **关键配置**：`baseline-on-migrate: true`（首次在已有库启用），`validate-on-migrate: true`（校验已执行脚本未被篡改）

---

## 6. 关键类与函数速查

### 6.1 认证模块核心类

| 类 | 核心方法 | 说明 |
|----|---------|------|
| `AuthController` | `login(), logout(), refresh()` | HTTP 入口 |
| `AuthServiceImpl` | `login(), refreshToken(), logout(), processLoginSuccess(), setupUserSessionData(), generateRefreshToken(), storeRefreshTokenInRedis()` | 认证核心业务 |
| `DecryptUtil` | `decrypt(privateKey, encAesKey, iv, encData), generateTraceId()` | RSA+AES 解密 |
| `IAuthSysUser` | `getId(), getUsername(), getPassword(), getIsEnabled(), getRoles(), getPermissions(), getMenus()` | 用户 SPI 接口 |
| `IAuthSysUserService` | `loadSysUserByUsername(), loadSysUserById()` | 用户服务 SPI 接口 |
| `SysAuditLogAspect` | `doAudit(), buildAuditLog(), resolveBizType(), buildOperDesc(), maskParams(), saveAuditLog()` | 审计日志切面 |
| `@Audit` / `@Perm` / `@Role` | 属性: `oper(), bizType()` | 声明式注解 |

### 6.2 公共模块核心类

| 类 | 核心方法 | 说明 |
|----|---------|------|
| `ApiResponse` | `success(), success(data), error(ApiCode)` | 统一响应 |
| `ApiCode` | `formatMessage(), getFullMessage()` | 状态码枚举 |
| `BizException` | `BizException(ApiCode)` | 业务异常 |
| `GlobalException` | `handleBusiness(), handleValidation(), handleNotLoginException(), handleSystem()` | 全局异常处理器 |
| `BaseEntity` | 字段: createBy/createTime/updateBy/updateTime/remark | 所有 PO 父类 |
| `MyBatisPlusConfig` | `mybatisPlusInterceptor()`(分页), `metaObjectHandler()`(自动填充) | MP 配置 |
| `SaTokenConfig` | `stpLogic()`(JWT混合), `addInterceptors()`(拦截器), `stpInterface()`(角色权限) | Sa-Token 核心配置 |
| `SecurityConfig` | `passwordEncoder()`, `filterChain()` | BCrypt + 放行策略 |
| `RedisUtil` | `get/set/delete/hGet/hSet/lPush/rPush/...` | 静态 Redis 工具 |
| `ExcelUtil` | `exportExcel(), exportExcelWithPage(), importExcelAsync(), PageDataProvider` | 泛型 Excel 工具 |
| `AuthUtil` | `getCurrentUsername(), getCurrentRoles(), getCurrentPermissions(), getCurrentPermissionKeys()` | 权限信息提取 |
| `SysUserCacheListener` | `onSysUserRegistered(), handleUserUpdated()` | 事件驱动缓存同步 |
| `ScrewDocServiceImpl` | `generateDoc()` | 数据库文档生成 |

### 6.3 业务模块核心类

| 类 | 核心方法 | 说明 |
|----|---------|------|
| `SysUser` | 实现 `IAuthSysUser` | 用户 PO，含 roles/permissions/menus 非持久字段 |
| `SysUserServiceImpl` | `register(), updateSysUserById(), selectSysUserById(), selectSysUserListPage(), getExportUserListPage(), batchImportUsers()` | 用户核心业务 |
| `AuthSysUserServiceImpl` | `loadSysUserByUsername(), loadSysUserById(), populateUserInfo()` | SPI 实现：加载用户+权限信息 |
| `ISysUserMapper` | `batchInsert(), selectRoleCodesByUserId(), selectPermsByUserId(), selectMenuTreeByUserId()` | 自定义多表关联查询 |
| `SysUserController` | 标准 CRUD + import/export | 用户管理接口 |
| `SysDictDataController` | `getAllDicts()` | 全量字典（Map 结构） |

---

## 7. 数据库设计

### 7.1 核心数据表

| 表名 | 用途 | 关键索引 |
|------|------|---------|
| `sys_user` | 用户信息 | `idx_username`(唯一), `idx_email` |
| `sys_role` | 角色定义 | `idx_role_code`(唯一) |
| `sys_permission` | 权限码定义 | `idx_perm_code`(唯一) |
| `sys_user_role` | 用户-角色中间表 | `uk_user_role`(user_id+role_id 联合唯一) |
| `sys_role_permission` | 角色-权限中间表 | `uk_role_perm` |
| `sys_dict_type` | 字典类型 | `idx_dict_type`(唯一) |
| `sys_dict_data` | 字典数据项 | `idx_dict_type` |
| `sys_audit_log` | 安全审计日志 | `idx_trace_id`, `idx_user_id`, `idx_request_time` |
| `sys_oper_log` | 业务操作日志 | `idx_module`, `idx_user_id`, `idx_request_time` |
| `sys_login_log` | 登录/登出日志 | `idx_user_id`, `idx_login_time`, `idx_status` |

> 详细字段结构请访问 `/screw/doc` 接口生成的 HTML 文档，或查看 `src/main/resources/sql/flyway/migration/` 下的迁移脚本。

### 7.2 用户-角色-权限 ER 关系

```
     sys_user             sys_user_role            sys_role
   ┌───────────┐       ┌─────────────┐       ┌──────────────┐
   │ id (PK)   │◄──────┤ user_id(FK) │       │ id (PK)      │
   │ username  │       │ role_id(FK) ├──────►│ role_code    │
   │ password  │       └─────────────┘       │ role_name    │
   │ email    │                               └──────┬───────┘
   │ isEnabled │                                      │
   └───────────┘                                      │
                                                      │
             sys_role_permission                      │
          ┌────────────────────┐                      │
          │ role_id (FK)       │                      │
          │ permission_id (FK) │                      │
          └──────────┬─────────┘                      │
                     │                                │
                     ▼                                │
           sys_permission                             │
        ┌────────────────────┐                        │
        │ id (PK)            │                        │
        │ perm_code          │                        │
        │ perm_name          │                        │
        │ menu_path          │                        │
        └────────────────────┘                        │
                                                      │
             sys_menu_tree (VO，非持久表)             │
                     ┌─────────────────┐              │
                     │ 树形菜单结构      │◄─────────────┘
                     │ (权限带路径)      │
                     └─────────────────┘
```

---

## 8. 配置文件详解

### 8.1 application.yml 核心配置分区

#### 8.1.1 服务基础配置

```yaml
server:
  port: 8082
  servlet:
    context-path: /api          # 所有接口以 /api 开头
```

#### 8.1.2 数据源与连接池

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3307/springbootjpa?useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: 123456            # 生产环境: 用 Druid ConfigTools 加密后注入环境变量
    driver-class-name: com.mysql.cj.jdbc.Driver
    type: com.alibaba.druid.pool.DruidDataSource
    druid:
      publicKey: 'MFwwDQ...'    # Druid 密码解密公钥（可选）
      initial-size: 5           # 初始化连接数
      min-idle: 5               # 最小空闲
      max-active: 20            # 最大活跃
      max-wait: 60000           # 获取连接超时(ms)
      validation-query: SELECT 1 FROM DUAL
      filter:
        stat:                   # SQL 监控
          enabled: true
          log-slow-sql: true
          slow-sql-millis: 1000
        wall:                   # SQL 防火墙
          config.multi-statement-allow: true
      stat-view-servlet:        # Druid 监控台 /druid-admin
        enabled: true
        login-username: admin
        login-password: 123456
      aop-patterns: com.zoujiangping.t3a.system.service.*
```

#### 8.1.3 Redis 配置

```yaml
spring:
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      database: 0
      timeout: 10s
      lettuce.pool:
        max-active: 8
        max-idle: 8
        min-idle: 0
```

#### 8.1.4 MongoDB 配置

```yaml
spring:
  data:
    mongodb:
      host: 127.0.0.1
      port: 27017
      database: t3a
      username: admin
      password: 123456
      authentication-database: admin
      auto-index-creation: false  # 索引手动创建
```

#### 8.1.5 Flyway 数据库迁移

```yaml
spring:
  flyway:
    enabled: true
    locations: classpath:sql/flyway/migration
    baseline-on-migrate: true     # 首次在已有数据库启用时必须为 true
    validate-on-migrate: true     # 校验已执行脚本未被篡改
    encoding: UTF-8
    sql-migration-prefix: V
```

#### 8.1.6 Sa-Token 安全配置

```yaml
sa-token:
  token-name: Authorization       # Header 字段名
  token-prefix: "Bearer"          # Token 前缀
  timeout: 1800                   # Access Token 有效期(秒) = 30分钟
  active-timeout: 120             # 活跃超时
  is-concurrent: true             # 允许同账号多端登录
  is-share: false                 # 每端独立 token
  token-style: uuid
  jwt-enable: true                # 启用 JWT 混合模式
  jwt-secret-key: "..."           # JWT 签名密钥（生产环境必须修改）
  jwt-issuer: "T3A-API"
  jwt-timeout: 1800
  login-limit: true               # 登录重试限制
  login-limit-count: 5
  login-limit-timeout: 1800
  is-redis: true                  # Sa-Token 使用 Redis
  redis-key-prefix: "sa-token:"   # 隔离前缀
```

#### 8.1.7 JetCache 二级缓存

```yaml
jetcache:
  statIntervalMinutes: 15         # 统计命中率报表周期
  areaInCacheName: false
  local:                          # 本地缓存(Caffeine)
    default:
      type: caffeine
      keyConvertor: fastjson2
      expireAfterWriteInMillis: 600000
      limit: 1000
  remote:                         # 远程缓存(Redis)
    default:
      type: redis.lettuce
      keyConvertor: fastjson2
      valueEncoder: java
      valueDecoder: java
      uri: redis://127.0.0.1:6379/1
      expireAfterWriteInMillis: 3600000
      keyPrefix: "jetcache:"
```

#### 8.1.8 图形验证码

```yaml
aj:
  captcha:
    type: blockPuzzle             # 滑块模式；可改为 clickWord（点选）
    cache-type: redis             # 验证码答案存 Redis
    cache-key-prefix: "CAPTCHA:"
    jigsaw: classpath:images/jigsaw   # 滑块底图目录
    pic-click: classpath:images/pic-click
    slip-offset: 5                # 滑动允许误差(像素)
    aes-status: true              # 启用 AES 加密验证码答案
    secret-key: "zxcvbnmasdfghjkl"
    expire-seconds: 300           # 验证码有效期
    req-frequency-limit-enable: false  # 频率限制（建议生产开启）
```

#### 8.1.9 安全白名单（放行路径）

```yaml
security:
  exclude-paths:
    - /auth/login
    - /auth/refresh
    - /captcha2/**
    - /dict/list
    - /user/register
    - /actuator/**
    - /druid-admin/**
    - /screw/doc
    - /test/**
```

#### 8.1.10 邮件配置

```yaml
spring:
  email:
    host: smtp.qq.com
    username: x8023z@vip.qq.com
    authcode: "..."                # 客户端授权码（非密码）
    protocol: smtp
    mail.smtp.port: 465
    mail.smtp.ssl.enable: true
    from: x8023z@vip.qq.com
    asynchronous: true             # 异步发送
```

---

## 9. 项目运行与部署

### 9.1 环境要求

| 依赖 | 要求版本 |
|------|---------|
| JDK | 17+ |
| Maven | 3.8+ |
| MySQL | 8.0+ |
| Redis | 6.0+ |
| MongoDB | 4.0+（可选，未使用可关闭） |

### 9.2 本地启动步骤

1. **克隆项目**：`git clone <仓库地址>`

2. **启动基础服务**（建议 Docker）：

```bash
# MySQL
docker run -d --name mysql-t3a -p 3307:3306 \
    -e MYSQL_ROOT_PASSWORD=123456 \
    -e MYSQL_DATABASE=springbootjpa \
    mysql:8.0

# Redis
docker run -d --name redis-t3a -p 6379:6379 redis:7

# MongoDB（可选）
docker run -d --name mongo-t3a -p 27017:27017 \
    -e MONGO_INITDB_ROOT_USERNAME=admin \
    -e MONGO_INITDB_ROOT_PASSWORD=123456 \
    mongo:6
```

3. **修改配置**：编辑 `src/main/resources/application.yml`，确认数据库连接信息

4. **编译运行**：

```bash
cd /workspace
mvn clean compile        # 编译，同时触发 Screw 生成 DB 文档(如果配置了 execution)
mvn spring-boot:run      # 启动
```

5. **访问地址**：

| 服务 | 地址 | 说明 |
|------|------|------|
| API 根路径 | http://localhost:8082/api | 接口前缀 |
| Knife4j 文档 | http://localhost:8082/api/doc.html | API 调试界面（Basic Auth: admin/123456） |
| Swagger UI | http://localhost:8082/api/swagger-ui.html | 原生文档 |
| Druid 监控 | http://localhost:8082/api/druid-admin | 数据库监控（admin/123456） |
| Actuator | http://localhost:8082/api/actuator/health | 健康检查 |
| Screw 文档 | http://localhost:8082/api/screw/doc | 数据库结构文档 |

### 9.3 生产部署

#### 9.3.1 关键修改项

| 配置项 | 生产建议 |
|--------|---------|
| `spring.datasource.password` | 通过环境变量 `SPRING_DATASOURCE_PASSWORD` 注入 |
| `sa-token.jwt-secret-key` | 修改为企业级随机密钥，通过 `SA_TOKEN_JWT_SECRET_KEY` 注入 |
| `aj.captcha.secret-key` | 修改为 16 位随机字符串 |
| `security.exclude-paths` | 移除 `/test/**`，关闭测试接口 |
| `knife4j.production` | 设为 `true`（隐藏调试 UI） |
| `aj.captcha.req-frequency-limit-enable` | `true`（开启限流） |
| `flyway.clean-disabled` | `true`（禁止清理表） |
| Druid 控制台账号密码 | 修改为非默认值 |

#### 9.3.2 Jar 包部署

```bash
mvn clean package -DskipTests
java -jar target/springboot-t3a-0.0.1-SNAPSHOT.jar \
    --spring.profiles.active=prod \
    --spring.datasource.password=${DB_PWD} \
    --sa-token.jwt-secret-key=${JWT_KEY}
```

---

## 10. 开发规范与最佳实践

### 10.1 新增业务模块的推荐步骤

1. **创建模块包**：`com.zoujiangping.t3a.{模块名}`
2. **创建 PO**：继承 `BaseEntity`，加 `@TableName` 注解
3. **创建 Mapper**：继承 `BaseMapper<PO>`
4. **创建 Service 接口 + Impl**：继承 `ServiceImpl<Mapper, PO>`
5. **创建 Controller**：返回 `ApiResponse<T>`，方法加 `@Perm` 注解
6. **实现 SPI（如需接入认证）**：让你的用户类实现 `IAuthSysUser`

### 10.2 权限注解使用规范

```java
// 推荐：一个注解完成权限校验+审计
@Perm(value = "order:create", oper = "创建订单", bizType = BizType.INSERT)
@PostMapping("/create")
public ApiResponse<Order> createOrder(@RequestBody OrderDTO dto) { ... }

// 仅审计不鉴权（如公开查询）
@Audit(oper = "查询公开统计数据")
@GetMapping("/public/stats")
public ApiResponse<Stats> getStats() { ... }

// 角色级校验
@Role(value = "SUPER_ADMIN", oper = "超级管理员操作")
@DeleteMapping("/system/{id}")
public ApiResponse<Void> systemDelete(@PathVariable Long id) { ... }
```

### 10.3 缓存使用规范

1. **读操作**：`@Cached(name="模块名:", key="#参数", cacheType=CacheType.BOTH)`
2. **写操作**：`@CachePut(name="模块名:", key="#实体.id")`
3. **更新操作**：`@CacheUpdate(name="模块名:", key="#实体.id")`
4. **删除操作**：`@CacheInvalidate(name="模块名:", key="#id")`
5. **大对象**：仅使用 Redis（cacheType=REMOTE），不进本地缓存

### 10.4 异常处理规范

```java
// 业务层：抛出 BizException（携带 ApiCode）
if (user == null) {
    throw new BizException(ApiCode.USER_NOT_FOUND);
}

// 工具类：抛出 UtilException（不对外暴露）
if (file == null) {
    throw new UtilException("文件不能为空");
}

// Controller 层：**绝对不** try-catch，让 GlobalException 统一处理
```

### 10.5 API 响应规范

```java
// 成功
return ApiResponse.success(data);       // 带数据
return ApiResponse.success();            // 无数据

// 失败（通过 ApiCode 枚举，禁止硬编码字符串）
return ApiResponse.error(ApiCode.USER_NOT_FOUND);

// 带动态消息
throw new BizException(ApiCode.formatWith("参数 {0} 无效", paramName));
```

### 10.6 代码风格约定

| 项目 | 约定 |
|------|------|
| 包名 | 全小写，`com.zoujiangping.t3a.{模块}.{分层}` |
| 类名 | UpperCamelCase，如 `SysUserController` |
| 方法/变量名 | lowerCamelCase，如 `selectUserById` |
| 常量 | UPPER_SNAKE_CASE，如 `MAX_FILE_SIZE` |
| 注解顺序 | `@RequestMapping` → `@Perm`/`@Audit` → `@Transactional` → `@Cached` |
| 数据库字段 | snake_case，如 `create_time`, `is_enabled` |
| 日志 | SLF4J，敏感信息必须脱敏 |
| 参数校验 | Jakarta Validation（`@NotNull`, `@Size` 等） |

### 10.7 安全开发要点

1. **密码**：永远使用 BCrypt（通过 `PasswordEncoder`），禁止明文/弱加密
2. **登录请求**：前端必须使用 RSA+AES 混合加密
3. **日志脱敏**：使用 `SensitiveUtil` 或 `@JsonSerialize(using=PasswordSerializer.class)`
4. **SQL 注入**：必须使用 MyBatis-Plus API，禁止手写 `${}` 拼接
5. **XSS**：验证码答案、用户输入特殊字符做转义处理
6. **密钥管理**：所有密钥/密码通过环境变量注入，禁止写入 Git

---

## 附录：API 核心接口清单

### 认证接口

| 方法 | 路径 | 鉴权 | 说明 |
|------|------|------|------|
| POST | `/auth/login` | ❌ | 用户登录（加密请求） |
| POST | `/auth/logout` | ✅ | 登出 |
| POST | `/auth/refresh` | ❌ | 用 Refresh Token 换新 Token |
| GET | `/captcha2/get` | ❌ | 获取验证码（滑块/点选） |
| POST | `/captcha2/check` | ❌ | 校验验证码 |

### 用户管理接口

| 方法 | 路径 | 权限码 | 说明 |
|------|------|--------|------|
| POST | `/user/list/page` | `system:user:query` | 分页查询 |
| GET | `/user/{id}` | `system:user:query` | 单个查询 |
| POST | `/user/register` | `system:user:add` | 新增用户 |
| PUT | `/user/update` | `system:user:edit` | 更新用户 |
| DELETE | `/user/{id}` | `system:user:remove` | 删除用户 |
| DELETE | `/user/batch` | `system:user:remove` | 批量删除 |
| GET | `/user/export` | `system:user:export` | 导出 Excel |
| POST | `/user/import` | `system:user:import` | 导入 Excel |

### 字典与文档接口

| 方法 | 路径 | 鉴权 | 说明 |
|------|------|------|------|
| GET | `/dict/list` | ❌ | 全量字典数据 |
| GET | `/screw/doc` | ❌ | 生成数据库文档 |

---

*本 Wiki 基于项目代码自动生成，如代码有更新请同步更新此文档。*
