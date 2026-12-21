# data-manager

> 基于 Spring Cloud 的数据管理平台：后台为 Maven 多模块微服务，前台为位于 [`ui/`](ui/) 的 SvelteKit 管理界面。

## 项目简介

`data-manager` 是一个前后端一体的数据管理平台：

- **后台**（根目录 `assist/`、`modules/`、`services/`、`webs/`）：采用微服务架构的数据管理后台，包含统一身份认证（SSO）、基础业务服务、任务调度服务、消息服务以及基于 Spring Cloud Gateway（WebMVC）的 Web 入口示例。
- **前台**（`ui/`）：基于 SvelteKit 2 + Svelte 5 + Tailwind CSS v4 的管理后台 UI，面向数据生产、数据管理、数据集、数据模型、数据适配器、数据可视化六大业务模块，使用 `@sveltejs/adapter-static` 输出静态站点。

## 目录结构

```text
data-manager/
├── assist/          # 辅助工具库（Excel、索引、行数据处理）
├── modules/         # 业务与公共模块（common、auth、base、security、sso、job、crypto、notification）
├── services/        # 可独立启动的微服务
├── webs/            # Web 入口 / 网关
├── ui/              # 前台管理界面（SvelteKit 2 + Svelte 5 + TypeScript + Tailwind CSS v4）
│   ├── docs/        # 前台需求 / 开发 / 架构 / 规范 / 进度文档
│   ├── src/         # 源码（lib + routes）
│   ├── static/      # 静态资源
│   └── tests/       # Playwright E2E 测试
├── env/             # 本地环境变量（.env，已忽略）
├── pom.xml          # 后台根 POM
├── AGENTS.md        # 后台 AI 编程助手导览
└── ui/AGENTS.md     # 前台 AI 编程助手导览
```

---

# 一、后台（Spring Cloud 微服务）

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

### assist：通用辅助工具

| 模块                    | artifactId              | 说明                                                                            |
| ----------------------- | ----------------------- | ------------------------------------------------------------------------------- |
| `assist/excel`          | `assist-excel`          | 基于 EasyExcel + Apache POI 封装的通用 Excel 导入导出工具，支持大文件读写。     |
| `assist/indexing`       | `assist-indexing`       | 基于 Lucene 9.x + Ansj 中文分词的本地全文检索服务，提供索引构建与文本匹配能力。 |
| `assist/rowdata-common` | `assist-rowdata-common` | 行式数据文件批处理抽象，定义统一的行数据读取/写入接口与模型。                   |
| `assist/rowdata-csv`    | `assist-rowdata-csv`    | CSV 行数据解析实现，基于 Apache Commons CSV。                                   |
| `assist/rowdata-xls`    | `assist-rowdata-xls`    | Excel 行数据解析实现，基于 Apache POI。                                         |

### modules/common：公共基础设施

| 模块                | artifactId          | 说明                                                                                |
| ------------------- | ------------------- | ----------------------------------------------------------------------------------- |
| `common/core`       | `common-core`       | 核心公共类，包含统一消息对象 `Message`、业务异常 `BusException`、常量与序列化工具。 |
| `common/domain`     | `common-domain`     | 领域模型基类，如 `BaseDomain`，供 JPA 实体继承。                                    |
| `common/crud`       | `common-crud`       | CRUD 查询对象、分页模型、仓储接口契约等通用 CRUD 抽象。                             |
| `common/crudImpl`   | `common-crudImpl`   | BaseController、BaseRepository、BaseServiceImpl 的通用 CRUD 实现。                  |
| `common/serializer` | `common-serializer` | 自定义 Jackson 序列化配置，包含 JDK8 / JSR310 日期时间模块扩展。                    |
| `common/jpa`        | `common-jpa`        | JPA 审计、自定义 `@Comment` 列注释扩展等持久层增强。                                |
| `common/proxy`      | `common-proxy`      | 基于 `smiley-http-proxy-servlet` 的 HTTP 代理封装，用于请求转发。                   |
| `common/service`    | `common-service`    | 统一响应包装与全局异常处理等 Web 层公共服务。                                       |

### modules/crypto：加密与安全

| 模块                    | artifactId       | 说明                                                                                        |
| ----------------------- | ---------------- | ------------------------------------------------------------------------------------------- |
| `crypto/crypto-api`     | `crypto-api`     | 加密/签名 SPI 接口定义，如 `EncryptionProcessor`、`SignatureProcessor`。                    |
| `crypto/crypto-core`    | `crypto-core`    | 加密核心配置与通用客户端，依赖 Spring Security Crypto。                                     |
| `crypto/crypto-helper`  | `crypto-helper`  | 基于 BouncyCastle 的 RSA 加解密工具，提供密钥管理、加密服务工厂等。                         |
| `crypto/crypto-jpa`     | `crypto-jpa`     | 字段级 JPA 加密 AOP，通过 `@EncryptField` / `@EncryptDomain` 等注解实现实体字段自动加解密。 |
| `crypto/crypto-support` | `crypto-support` | 加密支持类，提供密码编码器等 Spring Security 相关扩展。                                     |
| `crypto/crypto-web`     | `crypto-web`     | Web 请求签名验证过滤器，如登录签名校验、随机数防重放校验。                                  |

### modules/notification：消息

| 模块                         | artifactId                   | 说明                                                                        |
| ---------------------------- | ---------------------------- | --------------------------------------------------------------------------- |
| `notification/message`       | `notification-message`       | 消息领域接口与 DTO，如 `MessageService`、`MessageQueryService`、`Message`。 |
| `notification/messageImpl`   | `notification-messageImpl`   | WebSocket/STOMP 推送、JPA 持久化、离线补偿、REST 控制器实现。               |
| `notification/messageClient` | `notification-messageClient` | 远程调用实现，业务服务引入后可通过接口向 `server-notification` 发送消息。   |

### services：可启动服务

| 服务                  | 端口 | 说明                               |
| --------------------- | ---- | ---------------------------------- |
| `server-registry`     | 8761 | Eureka 注册中心                    |
| `server-sso`          | 9000 | OAuth2 授权服务器                  |
| `server-base`         | 9001 | 基础业务服务                       |
| `server-job`          | 9002 | 任务调度服务                       |
| `server-notification` | 9003 | 消息服务（WebSocket + 消息持久化） |

### webs：Web 入口

| 模块         | 端口 | 说明                                                                      |
| ------------ | ---- | ------------------------------------------------------------------------- |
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
  brokerURL: "ws://localhost:8080/ws/notification",
  connectHeaders: { Authorization: "Bearer " + token },
  onConnect: () => {
    client.subscribe("/topic/notifications", (msg) =>
      show(JSON.parse(msg.body)),
    );
    client.subscribe("/user/queue/notifications", (msg) =>
      show(JSON.parse(msg.body)),
    );
    fetch("/api/notification/message/unread?roles=admin")
      .then((r) => r.json())
      .then((list) => list.forEach(show));
  },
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

---

# 二、前台 ui/（SvelteKit）

## 技术栈

| 类别           | 技术                                                                 |
| -------------- | -------------------------------------------------------------------- |
| 框架           | SvelteKit 2 + Svelte 5（强制 Runes 模式）                            |
| 语言           | TypeScript（严格模式）                                               |
| 样式           | Tailwind CSS v4 + `@tailwindcss/forms` + Sass                        |
| 构建           | Vite 8 + `@sveltejs/adapter-static`（静态站点，默认输出 `ui/build`） |
| UI 组件        | shadcn-svelte / bits-ui                                              |
| 表格与虚拟滚动 | `@tanstack/svelte-table`、`@tanstack/svelte-virtual`                 |
| 表单与校验     | sveltekit-superforms、formsnap、zod                                  |
| 图表与地图     | ECharts、layerchart、`@antv/l7`、svelte-maplibre                     |
| 流程 / 问卷    | `@xyflow/svelte`、survey-core / survey-js-ui                         |
| 数据请求       | `@tanstack/svelte-query`、sswr                                       |
| 质量工具       | ESLint、Prettier、svelte-check、Playwright                           |

## 快速开始

```bash
cd ui
npm install

npm run dev          # 启动 Vite 开发服务器
npm run build        # 构建生产静态站点（输出到 ui/build）
npm run preview      # 预览生产构建
npm run check        # svelte-kit sync + svelte-check 类型检查
npm run lint         # prettier --check . && eslint .
npm run format       # 自动格式化
npm run test         # 运行 Playwright E2E 测试（复用系统 Chrome）
```

## 环境变量

`.env` 已被忽略，可从 `ui/.env.example` 复制；客户端可见变量必须以 `PUBLIC_` 开头：

| 变量                  | 说明                                               |
| --------------------- | -------------------------------------------------- |
| `PUBLIC_SYSTEM_TITLE` | 系统标题 / 顶部品牌名称                            |
| `PUBLIC_API_BASE_URL` | API 基础域名；为空表示同源，生产环境可指向真实后端 |
| `PUBLIC_API_PREFIX`   | 统一 API 前缀，默认 `/api`                         |

## 目录结构

```text
ui/
├── docs/                          # 前台文档
│   ├── requirements.md            # 需求文档
│   ├── development.md             # 开发文档
│   ├── architecture-diagram.md    # 架构说明
│   ├── architecture-diagram.drawio# 架构图（draw.io）
│   ├── conventions.md             # 开发规范总结
│   └── progress.md                # 进度与变更记录
├── src/
│   ├── lib/
│   │   ├── app-services/          # 领域服务实例（system、data-production、data-management 等）
│   │   ├── app-types/             # 领域类型定义
│   │   ├── common/                # 通用基础设施（http、service、query、code-map、data-struct）
│   │   ├── components/            # 可复用基础组件（shadcn-svelte、tree-view 等）
│   │   ├── page-components/       # 页面级组件（AppHeader、DataTable、DataForm、Field、survey、chart、map、dashboard 等）
│   │   ├── page-styles/           # Tailwind 入口与全局样式
│   │   ├── icons/ images/ hooks/ stores/ types/ utils/
│   ├── routes/
│   │   ├── (pages)/               # 标准页面路由（data-production、data-management、data-sets、data-models、data-adapters、data-visualization、sample、tool 等）
│   │   ├── (window)/              # 窗口 / 弹窗式路由
│   │   ├── api/                   # 本地 Mock API 路由
│   │   ├── menu.json              # 应用菜单数据
│   │   └── +layout.svelte         # 根布局
│   └── app.html / app.d.ts
├── static/                        # 静态资源（data-flow.svg、favicon.svg、robots.txt 等）
├── tests/                         # Playwright E2E 测试
├── .env.example
├── package.json
├── vite.config.ts
└── AGENTS.md                      # 前台 AI 编程助手导览与约定
```

## 文档

- [`ui/AGENTS.md`](ui/AGENTS.md)：前台项目导览、编码规范与约定
- [`ui/docs/requirements.md`](ui/docs/requirements.md)：需求文档
- [`ui/docs/development.md`](ui/docs/development.md)：开发技术文档
- [`ui/docs/architecture-diagram.md`](ui/docs/architecture-diagram.md) / [`architecture-diagram.drawio`](ui/docs/architecture-diagram.drawio)：架构说明与架构图
- [`ui/docs/conventions.md`](ui/docs/conventions.md)：开发规范总结（HTTP / Service / 命名等）
- [`ui/docs/progress.md`](ui/docs/progress.md)：开发进度与更新日志

## 组件依赖参考

```sh
# UI基座
npm install shadcn-svelte
#npm install @skeletonlabs/skeleton

# 表格+表单
#npm install @tanstack/svelte-table @tanstack/svelte-virtual sveltekit-superforms formsnap zod
npm install @tanstack/svelte-table@alpha @tanstack/svelte-virtual sveltekit-superforms formsnap zod

# 树组件
npm install @zag-js/tree-view @zag-js/svelte

# 拖拽建模/问卷设计
npm install @xyflow/svelte

# 大屏图表
npm install layerchart echarts

# 地图（开源MapLibre）
npm install svelte-maplibre

# 认证权限
npm install better-auth @fire-shield/sveltekit

# 接口请求
npm install sswr @tanstack/svelte-query
```

> 说明：后台 `webs/web-simple/pom.xml` 预留了将 `src/main/webapp/build` 复制到 `static` 的资源目录配置；前台默认构建输出为 `ui/build`，如需由 `web-simple` 托管，可将构建产物放到该目录或调整 `vite.config.ts` 中的 adapter 输出路径。

---

# 三、根 POM 依赖说明

本文档按功能块对 `pom.xml` 中的依赖进行说明，便于后续维护、升级和排查冲突。

> 版本号统一放在 `<properties>` 中管理，子模块通过 `${revision}` 继承父 POM，具体依赖版本由根 POM 的 `<dependencyManagement>` 锁定。

## 1. 仓库配置

| 元素                   | 配置         | 作用                                    |
| ---------------------- | ------------ | --------------------------------------- |
| `<repositories>`       | `ali-public` | 阿里云 Maven 公共仓库，用于解析项目依赖 |
| `<pluginRepositories>` | `ali-plugin` | 阿里云 Maven 插件仓库，用于解析构建插件 |

## 2. 版本属性（`<properties>`）

| 属性                    | 当前值           | 说明                                                               |
| ----------------------- | ---------------- | ------------------------------------------------------------------ |
| `revision`              | `1.0.0-SNAPSHOT` | Maven CI Friendly 版本号，唯一项目版本入口                         |
| `java.version`          | `17`             | 编译和运行 JDK 版本                                                |
| `springboot.version`    | `4.1.0`          | Spring Boot 版本，决定 Spring Framework/Security/Data 等全家桶版本 |
| `springcloud.version`   | `2025.1.2`       | Spring Cloud 版本，与 Spring Boot 4.x 配套                         |
| `springdoc.version`     | `3.0.3`          | SpringDoc OpenAPI 版本                                             |
| `springsession.version` | `4.1.0`          | Spring Session 版本                                                |
| 其他                    | 见 pom.xml       | 第三方库版本号，统一在根 POM 管理                                  |

## 3. BOM 导入（`<dependencyManagement>` 第一块）

通过 `import` 作用域导入 BOM，统一锁定 Spring 生态相关传递依赖版本。

| 依赖                                                  | 类型 | 作用                                                                                                                          |
| ----------------------------------------------------- | ---- | ----------------------------------------------------------------------------------------------------------------------------- |
| `org.springframework.cloud:spring-cloud-dependencies` | BOM  | Spring Cloud 版本火车，管理 Gateway、OpenFeign、LoadBalancer、Netflix、Config 等组件版本                                      |
| `org.springframework.boot:spring-boot-dependencies`   | BOM  | Spring Boot 版本火车，管理 Spring Framework、Spring Security、Spring Data、Hibernate、Tomcat、Jackson、Reactor 等核心依赖版本 |
| `org.springdoc:springdoc-openapi`                     | BOM  | SpringDoc OpenAPI 版本火车，管理 Swagger/OpenAPI 相关依赖版本                                                                 |

## 4. Spring Session

| 依赖                                                    | 作用                                                                      |
| ------------------------------------------------------- | ------------------------------------------------------------------------- |
| `org.springframework.session:spring-session-data-redis` | 基于 Redis 实现分布式 Session 共享，供 Gateway 和多个服务统一登录状态使用 |

## 5. SpringDoc OpenAPI

| 依赖                                                | 作用                                                                     |
| --------------------------------------------------- | ------------------------------------------------------------------------ |
| `org.springdoc:springdoc-openapi-starter-common`    | SpringDoc 公共模块，提供 OpenAPI 核心注解和工具类                        |
| `org.springdoc:springdoc-openapi-starter-webmvc-ui` | SpringDoc WebMVC UI 模块，自动生成 Swagger UI 页面和 `/v3/api-docs` 端点 |

## 6. Apache Commons 工具库

| 依赖                                      | 作用                                                                       |
| ----------------------------------------- | -------------------------------------------------------------------------- |
| `commons-io:commons-io`                   | IO 工具类，用于文件、流、字节数组等常见 IO 操作                            |
| `org.apache.commons:commons-lang3`        | Java 基础工具类，提供 StringUtils、DateUtils、ReflectionToStringBuilder 等 |
| `org.apache.commons:commons-collections4` | 集合工具类，扩展 Java 标准集合框架                                         |
| `org.apache.commons:commons-math3`        | 数学/统计工具类，用于数值计算                                              |
| `org.apache.commons:commons-csv`          | CSV 文件读写工具                                                           |
| `org.apache.commons:commons-compress`     | 压缩/解压工具，支持 zip、tar、gzip 等格式                                  |

## 7. 数据库与连接池

| 依赖                                                  | 作用                                                                     |
| ----------------------------------------------------- | ------------------------------------------------------------------------ |
| `com.alibaba:druid`                                   | 阿里 Druid 数据库连接池，提供监控、SQL 防注入、WallFilter 等功能         |
| `com.github.ulisesbocchio:jasypt-spring-boot-starter` | Spring Boot 配置文件加密 starter，用于加密数据库密码等敏感配置           |
| `org.redisson:redisson-spring-boot-starter`           | Redisson Redis 客户端 starter，提供分布式锁、缓存、队列等高级 Redis 功能 |

## 8. 安全与加密

| 依赖                              | 作用                                                                   |
| --------------------------------- | ---------------------------------------------------------------------- |
| `org.bouncycastle:bcprov-jdk18on` | BouncyCastle 加密算法提供包（JCE Provider），用于 RSA、SM2、AES 等算法 |
| `org.bouncycastle:bcpkix-jdk18on` | BouncyCastle PKIX/CMS/OCSP/TSP 扩展包，用于证书、PKCS、CMS 等操作      |

## 9. Office 文档与 Excel

| 依赖                       | 作用                                                          |
| -------------------------- | ------------------------------------------------------------- |
| `org.apache.poi:poi`       | Apache POI 核心，用于读写 Microsoft Office 二进制格式（.xls） |
| `org.apache.poi:poi-ooxml` | Apache POI OOXML 模块，用于读写 Office Open XML 格式（.xlsx） |
| `com.alibaba:easyexcel`    | 阿里 EasyExcel，基于 POI 封装的高效 Excel 读写库，适合大文件  |

## 10. 全文检索与中文分词

| 依赖                                        | 作用                                                         |
| ------------------------------------------- | ------------------------------------------------------------ |
| `org.apache.lucene:lucene-core`             | Lucene 全文检索核心库                                        |
| `org.apache.lucene:lucene-analysis-common`  | Lucene 通用分析器（替代旧版 `lucene-analyzers-common`）      |
| `org.apache.lucene:lucene-queryparser`      | Lucene 查询解析器，支持 QueryParser 语法                     |
| `org.apache.lucene:lucene-analysis-smartcn` | Lucene 中文智能分词器（替代旧版 `lucene-analyzers-smartcn`） |
| `org.apache.lucene:lucene-highlighter`      | Lucene 高亮组件，用于搜索结果高亮                            |
| `org.ansj:ansj_seg`                         | Ansj 中文分词库，可与 Lucene 配合实现自定义分词              |

## 11. JSON 与通用工具

| 依赖                        | 作用                                                         |
| --------------------------- | ------------------------------------------------------------ |
| `com.google.code.gson:gson` | Google Gson JSON 序列化/反序列化库                           |
| `com.google.guava:guava`    | Google Guava 工具库，提供缓存、集合、并发、字符串、IO 等工具 |

## 12. HTTP 代理

| 依赖                                                    | 作用                                        |
| ------------------------------------------------------- | ------------------------------------------- |
| `org.mitre.dsmiley.httpproxy:smiley-http-proxy-servlet` | HTTP 代理 Servlet，用于将请求转发到后端服务 |

## 13. 全模块公共依赖（`<dependencies>`）

这些依赖被所有子模块继承，无需在每个子模块重复声明。

| 依赖                                                | 作用                                                       |
| --------------------------------------------------- | ---------------------------------------------------------- |
| `org.mapstruct:mapstruct`                           | MapStruct 对象映射运行时库，用于 DTO/Entity/VO 之间转换    |
| `org.mapstruct:mapstruct-processor`                 | MapStruct 注解处理器，编译期生成映射实现类                 |
| `org.projectlombok:lombok`                          | Lombok，编译期生成 getter/setter/构造器/Builder 等样板代码 |
| `com.github.therapi:therapi-runtime-javadoc-scribe` | Therapi 注解处理器，编译期提取 Javadoc 到运行时可用        |
| `com.github.therapi:therapi-runtime-javadoc`        | Therapi 运行时库，运行时读取方法/字段的 Javadoc 注释       |

## 14. 构建插件（`<build>`）

### 14.1 插件版本管理（`<pluginManagement>`）

| 插件                                                | 作用                                                                                          |
| --------------------------------------------------- | --------------------------------------------------------------------------------------------- |
| `org.springframework.boot:spring-boot-maven-plugin` | Spring Boot 打包插件，生成可执行 fat-jar，支持 AOT、分层镜像等                                |
| `org.codehaus.mojo:flatten-maven-plugin`            | Flatten POM 插件，配合 `${revision}` 生成去变量化的 `.flattened-pom.xml`，用于 install/deploy |

### 14.2 全局生效插件（`<plugins>`）

| 插件                                             | 作用                                                               |
| ------------------------------------------------ | ------------------------------------------------------------------ |
| `org.apache.maven.plugins:maven-compiler-plugin` | Java 编译插件，配置 JDK 17、编译参数 `-parameters`、注解处理器路径 |
| `org.codehaus.mojo:flatten-maven-plugin`         | 实际执行 flatten 目标，处理 CI Friendly 版本                       |

### 14.3 注解处理器路径

| 处理器                                | 作用                                                               |
| ------------------------------------- | ------------------------------------------------------------------ |
| `mapstruct-processor`                 | 编译期生成 MapStruct Mapper 实现                                   |
| `lombok`                              | 编译期处理 Lombok 注解                                             |
| `lombok-mapstruct-binding`            | 解决 Lombok 与 MapStruct 编译顺序冲突                              |
| `therapi-runtime-javadoc-scribe`      | 编译期提取 Javadoc                                                 |
| `spring-boot-configuration-processor` | 编译期生成 `spring-configuration-metadata.json`，提供 IDE 配置提示 |

## 15. 设计说明

- **版本集中管理**：所有依赖版本号定义在根 POM `<properties>`，子模块只声明 `groupId:artifactId`，不声明版本。
- **BOM 导入优先**：Spring Boot / Spring Cloud / SpringDoc 通过 BOM 导入，避免手动锁定大量传递依赖。
- **CI Friendly 版本**：使用 `${revision}` + flatten 插件，子模块统一继承根 POM 版本。
- **最小公共依赖**：`lombok`、`mapstruct`、`therapi` 等工具库放在根 POM `<dependencies>`，所有模块共享；业务库放在 `<dependencyManagement>`，由需要使用的模块自行声明。

---

# 四、参考链接

## 后台

### 授权服务器

- Spring Authorization Server：https://docs.spring.io/spring-security/reference/servlet/oauth2/authorization-server/getting-started.html

### 权限

- https://javazhiyin.blog.csdn.net/article/details/128156723

### 登录页面

- https://core.mokahr.com/user/login?redirectUrl=%2F

## 前台：数据管理与可视化选型参考

> 数据模型参考：Apache Superset

### 设计器 / 数据生产 / 数据管理 / 数据集 / 数据模型 / 适配器 / 数据可视化

### 数据大屏

- [Jeesite](https://gitee.com/thinkgem/jeesite-vue)
- [GoView](https://gitee.com/MTrun/go-view.git)
- [DataRoom](https://github.com/gcpaas/DataRoom)
- [AJ-Report](https://github.com/anji-plus/report)
- [DataBase](https://github.com/dataease/dataease)
- [OpenDataV](https://github.com/xiaopujun/light-chaser)
- [Light Chaser](https://github.com/AnsGoo/openDataV)

### 数据图表

- [D3.js（底层自定义可视化）](https://d3js.org/)
- [Chart.js（轻量基础图表）](https://www.chartjs.org/)
- [ECharts](https://echarts.apache.org/zh/index.html)
- [Recharts（React首选SVG图表）](https://recharts.org/zh-CN)
- [Plotly.js（科学/多维复杂图表）](https://plotly.com/javascript/)
- [G2（AntV底层图形语法引擎）](https://antv.vision/zh/docs/api/g2)
- [G2Plot（AntV开箱即用图表）](https://antv.vision/zh/docs/api/g2plot)
- [Ant Design Charts（AntV React封装版）](https://charts.ant.design/)
- [VChart（字节VisActor图表库）](https://www.visactor.io/vchart)
- [Plotly.js（科学多维图表）](https://plotly.com/javascript/)
- [Lightweight Charts（TradingView金融轻量图）](https://www.tradingview.com/lightweight-charts/)
- [ApexCharts（高颜值轻量图表）](https://apexcharts.com/)
- [Nivo（React多维可视化）](https://nivo.rocks/)
- [uCharts（跨端小程序/H5通用）](https://www.ucharts.cn/)
- [Frappe Charts（极简轻量图表）](https://frappe.github.io/charts/)

### 数据地图

#### 一、主流2D GIS（对标 Leaflet，轻量/专业二维地图）

- [OpenLayers](https://openlayers.org/)｜持续活跃维护｜专业级2D GIS，兼容WMS/WMTS/矢量瓦片、空间分析、图层管控，政企GIS系统首选
- [MapTalks](https://maptalks.org/)｜国产持续活跃维护｜一套API兼顾2D/3D，海量点位渲染强、中文友好、私有化部署友好
- [Mars2D](http://mars2d.cn/)｜持续维护｜基于Leaflet二次封装，开箱即用GIS工具、封装测量/编辑/专题图，上手简单
- [SuperMap iClient JavaScript](https://help.supermap.com/iPortal/zh/iClient/iClient_for_JavaScript.htm)｜持续维护｜超图官方GIS客户端，兼容Leaflet/OpenLayers/MapLibre，对接超图GIS服务

#### 二、WebGL矢量地图（对标 MapLibre GL JS，矢量瓦片、动态样式、倾斜3D）

- [MapLibre GL JS](https://maplibre.org/)｜社区高强度活跃维护｜Mapbox GL JS开源分叉，完全免费、矢量样式自定义、建筑挤出、地形3D
- [Tangram](https://tangrams.readthedocs.io/)｜低频稳定维护｜WebGL矢量地图引擎，灵活样式配置，轻量化矢量瓦片方案

#### 三、国产WebGL地理可视化（国内大屏/热力/飞线首选）

- [AntV L7](https://l7.antv.vision/)｜阿里持续迭代维护｜海量地理数据可视分析，热力/飞线/蜂窝/迁徙图，可挂载MapLibre/Leaflet底图
- [MapV](https://mapv.baidu.com/)｜低频稳定维护｜百度开源地理图层库，轨迹、聚合、网格热力，适配绝大多数地图底图

#### 四、三维地球GIS（全局3D、地形、数字孪生）

- [CesiumJS](https://cesium.com/learn/cesiumjs-learn/)｜长期活跃维护｜开源三维地球引擎，全球地形、3D Tiles、BIM、时空轨迹、数字孪生场景
- [Mars3D](https://mars3d.cn/)｜持续维护｜Cesium封装框架，简化三维开发、大量示例、快速搭建三维GIS应用
- [Mapray JS](https://github.com/sony/mapray-js)｜索尼开源稳步维护｜高精度写实三维地球、地形光影渲染

#### 五、大数据图层扩展库（搭配底图使用，海量点线面渲染）

- [Deck.gl](https://deck.gl/)｜Uber持续活跃维护｜GPU加速海量地理图层，散点/弧段/网格，兼容MapLibre、Leaflet、OpenLayers底图
- [Kepler.gl](https://kepler.gl/)｜稳步维护｜拖拽式地理分析大屏，基于Deck.gl封装，快速做多维度地理数据分析
