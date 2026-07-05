# data-manager

> 基于 Spring Cloud 的数据管理后台微服务示例项目。

## 项目简介

`data-manager` 是一个采用微服务架构的数据管理后台，包含统一身份认证（SSO）、基础业务服务、任务调度服务以及基于 Spring Cloud Gateway（WebMVC）的 Web 入口示例。

## 技术栈

- **JDK**：Java 17
- **构建工具**：Apache Maven 3.9+
- **核心框架**：Spring Boot 4.1.0 / Spring Cloud 2025.1.2
- **安全**：Spring Security / Spring Authorization Server / OAuth2 / JWT
- **服务治理**：Netflix Eureka / Spring Cloud Gateway（WebMVC）/ Spring Cloud LoadBalancer
- **数据层**：Spring Data JPA / Hibernate / PostgreSQL / Druid
- **缓存与会话**：Redis / Redisson / Spring Session Redis
- **模板引擎**：Thymeleaf
- **工具库**：Lombok / MapStruct / EasyExcel / Apache POI / Apache Lucene / Gson / Guava
- **加密**：BouncyCastle / Jasypt

## 模块结构

```text
data-manager/
├── assist/          # 辅助工具库（Excel、索引、行数据处理）
├── modules/         # 业务与公共模块（common、auth、base、security、sso、job、crypto）
├── services/        # 可独立启动的微服务
└── webs/            # Web 入口 / 网关
```

### assist：通用辅助工具

| 模块 | artifactId | 说明 |
| --- | --- | --- |
| `assist/excel` | `assist-excel` | 基于 EasyExcel + Apache POI 封装的通用 Excel 导入导出工具，支持大文件读写。 |
| `assist/indexing` | `assist-indexing` | 基于 Lucene 9.x + Ansj 中文分词的本地全文检索服务，提供索引构建与文本匹配能力。 |
| `assist/rowdata-common` | `assist-rowdata-common` | 行式数据文件批处理抽象，定义统一的行数据读取/写入接口与模型。 |
| `assist/rowdata-csv` | `assist-rowdata-csv` | CSV 行数据解析实现，基于 Apache Commons CSV。 |
| `assist/rowdata-xls` | `assist-rowdata-xls` | Excel 行数据解析实现，基于 Apache POI。 |

### modules/common：公共基础设施

| 模块 | artifactId | 说明 |
| --- | --- | --- |
| `common/core` | `common-core` | 核心公共类，包含统一消息对象 `Message`、业务异常 `BusException`、常量与序列化工具。 |
| `common/domain` | `common-domain` | 领域模型基类，如 `BaseDomain`，供 JPA 实体继承。 |
| `common/crud` | `common-crud` | CRUD 查询对象、分页模型、仓储接口契约等通用 CRUD 抽象。 |
| `common/crudImpl` | `common-crudImpl` | BaseController、BaseRepository、BaseServiceImpl 的通用 CRUD 实现。 |
| `common/serializer` | `common-serializer` | 自定义 Jackson 序列化配置，包含 JDK8 / JSR310 日期时间模块扩展。 |
| `common/jpa` | `common-jpa` | JPA 审计、自定义 `@Comment` 列注释扩展等持久层增强。 |
| `common/proxy` | `common-proxy` | 基于 `smiley-http-proxy-servlet` 的 HTTP 代理封装，用于请求转发。 |
| `common/service` | `common-service` | 统一响应包装与全局异常处理等 Web 层公共服务。 |

### modules/crypto：加密与安全

| 模块 | artifactId | 说明 |
| --- | --- | --- |
| `crypto/crypto-api` | `crypto-api` | 加密/签名 SPI 接口定义，如 `EncryptionProcessor`、`SignatureProcessor`。 |
| `crypto/crypto-core` | `crypto-core` | 加密核心配置与通用客户端，依赖 Spring Security Crypto。 |
| `crypto/crypto-helper` | `crypto-helper` | 基于 BouncyCastle 的 RSA 加解密工具，提供密钥管理、加密服务工厂等。 |
| `crypto/crypto-jpa` | `crypto-jpa` | 字段级 JPA 加密 AOP，通过 `@EncryptField` / `@EncryptDomain` 等注解实现实体字段自动加解密。 |
| `crypto/crypto-support` | `crypto-support` | 加密支持类，提供密码编码器等 Spring Security 相关扩展。 |
| `crypto/crypto-web` | `crypto-web` | Web 请求签名验证过滤器，如登录签名校验、随机数防重放校验。 |

### modules/notification：消息

| 模块 | artifactId | 说明 |
| --- | --- | --- |
| `notification/message` | `notification-message` | 消息领域接口与 DTO，如 `MessageService`、`MessageQueryService`、`Message`。 |
| `notification/messageImpl` | `notification-messageImpl` | WebSocket/STOMP 推送、JPA 持久化、离线补偿、REST 控制器实现。 |
| `notification/messageClient` | `notification-messageClient` | 远程调用实现，业务服务引入后可通过接口向 `server-notification` 发送消息。 |

### services：可启动服务

| 服务 | 端口 | 说明 |
| --- | --- | --- |
| `server-registry` | 8761 | Eureka 注册中心 |
| `server-sso` | 9000 | OAuth2 授权服务器 |
| `server-base` | 9001 | 基础业务服务 |
| `server-job` | 9002 | 任务调度服务 |
| `server-notification` | 9003 | 消息服务（WebSocket + 消息持久化） |

### webs：Web 入口

| 模块 | 端口 | 说明 |
| --- | --- | --- |
| `web-simple` | 8080 | 基于 Spring Cloud Gateway（WebMVC）+ OAuth2 Client + Thymeleaf 的示例入口 |

## 消息服务使用说明

业务服务发送消息：

```xml
<dependency>
    <groupId>com.cycads.manager</groupId>
    <artifactId>notification-messageClient</artifactId>
    <version>${project.version}</version>
</dependency>
```

```yaml
message:
  client:
    server: server-notification
```

```java
@Autowired
private MessageService messageService;

public void sendToUser(String userId) {
    messageService.send(Message.builder()
            .title("系统通知")
            .content("您有一条新消息")
            .level(MessageLevel.INFO)
            .targets(List.of(MessageTarget.builder()
                    .type(MessageTargetType.USER)
                    .value(userId)
                    .build()))
            .build());
}
```

前端接收消息（SockJS + STOMP）：

```javascript
const client = new StompJs.Client({
  brokerURL: 'ws://localhost:8080/ws/notification',
  connectHeaders: { Authorization: 'Bearer ' + token },
  onConnect: () => {
    client.subscribe('/topic/notifications', msg => show(JSON.parse(msg.body)));
    client.subscribe('/user/queue/notifications', msg => show(JSON.parse(msg.body)));
    fetch('/api/notification/message/unread?roles=admin')
      .then(r => r.json()).then(list => list.forEach(show));
  }
});
client.activate();
```

## 环境准备

至少配置以下环境变量（可放入 `env/.env`，通过 IDE 或 shell 导入）：

```bash
DATASOURCE_URL=jdbc:postgresql://localhost:5432/data_manager
DATASOURCE_USERNAME=postgres
DATASOURCE_PASSWORD=your_password

REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_DATABASE=0
REDIS_PASSWORD=

REAL_SSO_IP=127.0.0.1
REAL_SSO_PORT=9000
REAL_WEB_IP=127.0.0.1
REAL_WEB_PORT=8080
```

## 快速开始

### 1. 编译打包

```bash
# 全量编译并安装到本地仓库
mvn clean install -DskipTests
```

### 2. 启动顺序

建议按以下顺序启动服务：

```bash
# 1. 注册中心
mvn -pl services/server-registry spring-boot:run

# 2. SSO 授权服务
mvn -pl services/server-sso spring-boot:run

# 3. 基础业务服务 / 任务调度服务
mvn -pl services/server-base spring-boot:run
mvn -pl services/server-job spring-boot:run

# 4. Web 入口
mvn -pl webs/web-simple spring-boot:run
```

也可启动消息服务：

```bash
mvn -pl services/server-notification spring-boot:run
```

也可直接运行打包后的 fat-jar：

```bash
java -jar services/server-sso/target/server-sso-1.0.0-SNAPSHOT.jar
```

## 测试

```bash
# 运行全量测试
mvn test

# 运行单个模块测试
mvn -pl modules/common/crudImpl test
```

> 当前项目测试覆盖率较低，大部分模块尚未补充单元测试。

## 注意事项

1. `env/.env` 与真实密码配置已被 `.gitignore` 忽略，**请勿**将敏感信息提交到仓库。
2. 根 POM 使用 `${revision}` CI Friendly 版本，配合 `flatten-maven-plugin` 生成 `.flattened-pom.xml`，该文件无需提交。
3. 开发时注意 `application-dev.yml` 中通过 `${DATASOURCE_PASSWORD}` 等环境变量注入敏感配置。

## 相关文档

- [`AGENTS.md`](AGENTS.md)：面向 AI 编程助手的项目导览与开发约定
- [`DEPENDENCIES.md`](DEPENDENCIES.md)：根 POM 依赖详细说明
