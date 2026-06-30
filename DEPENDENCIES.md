# data-manager 根 POM 依赖说明

本文档按功能块对 `pom.xml` 中的依赖进行说明，便于后续维护、升级和排查冲突。

> 版本号统一放在 `<properties>` 中管理，子模块通过 `${revision}` 继承父 POM，具体依赖版本由根 POM 的 `<dependencyManagement>` 锁定。

---

## 1. 仓库配置

| 元素 | 配置 | 作用 |
|---|---|---|
| `<repositories>` | `ali-public` | 阿里云 Maven 公共仓库，用于解析项目依赖 |
| `<pluginRepositories>` | `ali-plugin` | 阿里云 Maven 插件仓库，用于解析构建插件 |

---

## 2. 版本属性（`<properties>`）

| 属性 | 当前值 | 说明 |
|---|---|---|
| `revision` | `1.0.0-SNAPSHOT` | Maven CI Friendly 版本号，唯一项目版本入口 |
| `java.version` | `17` | 编译和运行 JDK 版本 |
| `springboot.version` | `4.1.0` | Spring Boot 版本，决定 Spring Framework/Security/Data 等全家桶版本 |
| `springcloud.version` | `2025.1.2` | Spring Cloud 版本，与 Spring Boot 4.x 配套 |
| `springdoc.version` | `3.0.3` | SpringDoc OpenAPI 版本 |
| `springsession.version` | `4.1.0` | Spring Session 版本 |
| 其他 | 见 pom.xml | 第三方库版本号，统一在根 POM 管理 |

---

## 3. BOM 导入（`<dependencyManagement>` 第一块）

通过 `import` 作用域导入 BOM，统一锁定 Spring 生态相关传递依赖版本。

| 依赖 | 类型 | 作用 |
|---|---|---|
| `org.springframework.cloud:spring-cloud-dependencies` | BOM | Spring Cloud 版本火车，管理 Gateway、OpenFeign、LoadBalancer、Netflix、Config 等组件版本 |
| `org.springframework.boot:spring-boot-dependencies` | BOM | Spring Boot 版本火车，管理 Spring Framework、Spring Security、Spring Data、Hibernate、Tomcat、Jackson、Reactor 等核心依赖版本 |
| `org.springdoc:springdoc-openapi` | BOM | SpringDoc OpenAPI 版本火车，管理 Swagger/OpenAPI 相关依赖版本 |

---

## 4. Spring Session

| 依赖 | 作用 |
|---|---|
| `org.springframework.session:spring-session-data-redis` | 基于 Redis 实现分布式 Session 共享，供 Gateway 和多个服务统一登录状态使用 |

---

## 5. SpringDoc OpenAPI

| 依赖 | 作用 |
|---|---|
| `org.springdoc:springdoc-openapi-starter-common` | SpringDoc 公共模块，提供 OpenAPI 核心注解和工具类 |
| `org.springdoc:springdoc-openapi-starter-webmvc-ui` | SpringDoc WebMVC UI 模块，自动生成 Swagger UI 页面和 `/v3/api-docs` 端点 |

---

## 6. Apache Commons 工具库

| 依赖 | 作用 |
|---|---|
| `commons-io:commons-io` | IO 工具类，用于文件、流、字节数组等常见 IO 操作 |
| `org.apache.commons:commons-lang3` | Java 基础工具类，提供 StringUtils、DateUtils、ReflectionToStringBuilder 等 |
| `org.apache.commons:commons-collections4` | 集合工具类，扩展 Java 标准集合框架 |
| `org.apache.commons:commons-math3` | 数学/统计工具类，用于数值计算 |
| `org.apache.commons:commons-csv` | CSV 文件读写工具 |
| `org.apache.commons:commons-compress` | 压缩/解压工具，支持 zip、tar、gzip 等格式 |

---

## 7. 数据库与连接池

| 依赖 | 作用 |
|---|---|
| `com.alibaba:druid` | 阿里 Druid 数据库连接池，提供监控、SQL 防注入、WallFilter 等功能 |
| `com.github.ulisesbocchio:jasypt-spring-boot-starter` | Spring Boot 配置文件加密 starter，用于加密数据库密码等敏感配置 |
| `org.redisson:redisson-spring-boot-starter` | Redisson Redis 客户端 starter，提供分布式锁、缓存、队列等高级 Redis 功能 |

---

## 8. 安全与加密

| 依赖 | 作用 |
|---|---|
| `org.bouncycastle:bcprov-jdk18on` | BouncyCastle 加密算法提供包（JCE Provider），用于 RSA、SM2、AES 等算法 |
| `org.bouncycastle:bcpkix-jdk18on` | BouncyCastle PKIX/CMS/OCSP/TSP 扩展包，用于证书、PKCS、CMS 等操作 |

---

## 9. Office 文档与 Excel

| 依赖 | 作用 |
|---|---|
| `org.apache.poi:poi` | Apache POI 核心，用于读写 Microsoft Office 二进制格式（.xls） |
| `org.apache.poi:poi-ooxml` | Apache POI OOXML 模块，用于读写 Office Open XML 格式（.xlsx） |
| `com.alibaba:easyexcel` | 阿里 EasyExcel，基于 POI 封装的高效 Excel 读写库，适合大文件 |

---

## 10. 全文检索与中文分词

| 依赖 | 作用 |
|---|---|
| `org.apache.lucene:lucene-core` | Lucene 全文检索核心库 |
| `org.apache.lucene:lucene-analysis-common` | Lucene 通用分析器（替代旧版 `lucene-analyzers-common`） |
| `org.apache.lucene:lucene-queryparser` | Lucene 查询解析器，支持 QueryParser 语法 |
| `org.apache.lucene:lucene-analysis-smartcn` | Lucene 中文智能分词器（替代旧版 `lucene-analyzers-smartcn`） |
| `org.apache.lucene:lucene-highlighter` | Lucene 高亮组件，用于搜索结果高亮 |
| `org.ansj:ansj_seg` | Ansj 中文分词库，可与 Lucene 配合实现自定义分词 |

---

## 11. JSON 与通用工具

| 依赖 | 作用 |
|---|---|
| `com.google.code.gson:gson` | Google Gson JSON 序列化/反序列化库 |
| `com.google.guava:guava` | Google Guava 工具库，提供缓存、集合、并发、字符串、IO 等工具 |

---

## 12. HTTP 代理

| 依赖 | 作用 |
|---|---|
| `org.mitre.dsmiley.httpproxy:smiley-http-proxy-servlet` | HTTP 代理 Servlet，用于将请求转发到后端服务 |

---

## 13. 全模块公共依赖（`<dependencies>`）

这些依赖被所有子模块继承，无需在每个子模块重复声明。

| 依赖 | 作用 |
|---|---|
| `org.mapstruct:mapstruct` | MapStruct 对象映射运行时库，用于 DTO/Entity/VO 之间转换 |
| `org.mapstruct:mapstruct-processor` | MapStruct 注解处理器，编译期生成映射实现类 |
| `org.projectlombok:lombok` | Lombok，编译期生成 getter/setter/构造器/Builder 等样板代码 |
| `com.github.therapi:therapi-runtime-javadoc-scribe` | Therapi 注解处理器，编译期提取 Javadoc 到运行时可用 |
| `com.github.therapi:therapi-runtime-javadoc` | Therapi 运行时库，运行时读取方法/字段的 Javadoc 注释 |

---

## 14. 构建插件（`<build>`）

### 14.1 插件版本管理（`<pluginManagement>`）

| 插件 | 作用 |
|---|---|
| `org.springframework.boot:spring-boot-maven-plugin` | Spring Boot 打包插件，生成可执行 fat-jar，支持 AOT、分层镜像等 |
| `org.codehaus.mojo:flatten-maven-plugin` | Flatten POM 插件，配合 `${revision}` 生成去变量化的 `.flattened-pom.xml`，用于 install/deploy |

### 14.2 全局生效插件（`<plugins>`）

| 插件 | 作用 |
|---|---|
| `org.apache.maven.plugins:maven-compiler-plugin` | Java 编译插件，配置 JDK 17、编译参数 `-parameters`、注解处理器路径 |
| `org.codehaus.mojo:flatten-maven-plugin` | 实际执行 flatten 目标，处理 CI Friendly 版本 |

### 14.3 注解处理器路径

| 处理器 | 作用 |
|---|---|
| `mapstruct-processor` | 编译期生成 MapStruct Mapper 实现 |
| `lombok` | 编译期处理 Lombok 注解 |
| `lombok-mapstruct-binding` | 解决 Lombok 与 MapStruct 编译顺序冲突 |
| `therapi-runtime-javadoc-scribe` | 编译期提取 Javadoc |
| `spring-boot-configuration-processor` | 编译期生成 `spring-configuration-metadata.json`，提供 IDE 配置提示 |

---

## 15. 设计说明

- **版本集中管理**：所有依赖版本号定义在根 POM `<properties>`，子模块只声明 `groupId:artifactId`，不声明版本。
- **BOM 导入优先**：Spring Boot / Spring Cloud / SpringDoc 通过 BOM 导入，避免手动锁定大量传递依赖。
- **CI Friendly 版本**：使用 `${revision}` + flatten 插件，子模块统一继承根 POM 版本。
- **最小公共依赖**：`lombok`、`mapstruct`、`therapi` 等工具库放在根 POM `<dependencies>`，所有模块共享；业务库放在 `<dependencyManagement>`，由需要使用的模块自行声明。
