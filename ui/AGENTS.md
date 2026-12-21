# Agent Guide for `web-manager`

> 本文面向 AI 编码代理，假设你对项目没有任何先验知识。

## 项目概述

`web-manager` 是一个基于浏览器运行的管理后台/Admin UI，使用 Svelte CLI（`sv`）搭建。它基于 **SvelteKit 2**、**Svelte 5**、**TypeScript**、**Tailwind CSS v4** 和 **Vite 8** 构建，并通过 `@sveltejs/adapter-static` 输出为**静态站点**。

项目目前处于早期/进行中状态。README 中对计划中的组件分类使用了中文标签（如“UI基座”“表格+表单”“大屏图表”“地图”），但源码和配置均使用英文。

## 技术栈

| Layer                   | Technology                                                            | 说明                                                                 |
| ----------------------- | --------------------------------------------------------------------- | -------------------------------------------------------------------- |
| Framework               | SvelteKit 2.63+                                                       | 基于文件的路由，静态适配器。                                         |
| UI Library              | Svelte 5.56+                                                          | 所有项目文件**强制**使用 Runes 模式（见 `vite.config.ts`）。         |
| Language                | TypeScript 6.0+                                                       | 开启严格模式；启用 `allowJs`/`checkJs`。                             |
| Styling                 | Tailwind CSS 4.3                                                      | Tailwind v4 的 `@import 'tailwindcss'` 语法。                        |
| Forms Plugin            | `@tailwindcss/forms`                                                  | 通过 `@plugin '@tailwindcss/forms'` 加载。                           |
| Build Tool              | Vite 8.0+                                                             | 配置见 `vite.config.ts`。                                            |
| Static Adapter          | `@sveltejs/adapter-static`                                            | 输出到 `/build`。                                                    |
| Markdown                | `mdsvex`                                                              | `.svx` 和 `.md` 文件被视为 Svelte 组件。                             |
| UI Components           | `shadcn-svelte` 1.3+                                                  | 基础组件库。                                                         |
| Tables / Virtualization | `@tanstack/svelte-table`、`@tanstack/svelte-virtual`                  | Alpha 版表格 + 虚拟滚动。                                            |
| Forms / Validation      | `sveltekit-superforms`、`formsnap`、`zod`                             | 服务端/客户端表单处理与校验。                                        |
| Charts                  | `layerchart`、`echarts`                                               | 仪表盘/大屏图表。                                                    |
| Maps                    | `svelte-maplibre`                                                     | MapLibre GL 集成。                                                   |
| Drag-and-drop / Flow    | `@xyflow/svelte`                                                      | 工作流/模型构建器。                                                  |
| Auth                    | `better-auth`、`@fire-shield/sveltekit`                               | 已安装但**尚未在代码中配置**。                                       |
| Data Fetching           | `@tanstack/svelte-query`、`sswr`                                      | 服务端状态管理 + 类 SWR 缓存。                                       |
| Linting                 | ESLint 10 + `typescript-eslint` + `eslint-plugin-svelte`              | 配置见 `eslint.config.js`。                                          |
| Formatting              | Prettier 3 + `prettier-plugin-svelte` + `prettier-plugin-tailwindcss` | 配置见 `.prettierrc`。                                               |
| Testing                 | Playwright 1.61+                                                      | `tests/` 目录下的 E2E 测试；使用系统 Chrome（`channel: 'chrome'`）。 |

## 项目结构

```
.
├── docs/                            # 项目文档
│   ├── requirements.md              # 需求文档
│   ├── development.md               # 开发文档
│   ├── architecture-diagram.md      # 架构说明
│   ├── architecture-diagram.drawio  # 架构图
│   └── progress.md                  # 进度与变更记录
├── src/
│   ├── app.d.ts                     # 全局 App 命名空间类型
│   ├── app.html                     # HTML 应用外壳
│   ├── lib/                         # 通过 `$lib/...` 引入的共享代码
│   │   ├── app-services/            # 领域服务实例
│   │   │   ├── system/              # 用户相关服务
│   │   │   ├── data-production/     # 维度、度量、目录、采集、导入等服务
│   │   │   ├── data-management/     # 数据管理、清洗等服务
│   │   │   ├── data-sets/           # 数据集服务
│   │   │   ├── data-models/         # 数据模型服务
│   │   │   ├── data-adapters/       # 数据适配器服务
│   │   │   └── data-visualization/  # 可视化/仪表盘服务
│   │   ├── app-types/               # 领域/应用专用 TypeScript 类型
│   │   │   ├── index.ts             # 统一导出
│   │   │   ├── data-production.ts
│   │   │   ├── data-management.ts
│   │   │   ├── data-sets.ts
│   │   │   ├── data-models.ts
│   │   │   ├── data-adapters.ts
│   │   │   └── data-visualization.ts
│   │   ├── common/                  # 通用基础设施
│   │   │   ├── http/                # 基于 fetch 的 HTTP 客户端，支持 mock 注册
│   │   │   ├── service/             # BaseService CRUD 接口/实现
│   │   │   ├── query/               # TanStack Query 客户端/Provider 配置
│   │   │   └── code-map/            # 代码集服务、树工具、转换缓存/工厂
│   │   ├── components/              # 可复用 UI 组件（shadcn-svelte）
│   │   ├── hooks/                   # Svelte actions / hooks
│   │   ├── icons/                   # 图标组件、SVG 文件及注册表
│   │   │   ├── components/          # Svelte 图标组件
│   │   │   ├── svgs/                # 作为组件导入的原始 .svg 文件
│   │   │   ├── Icon.svelte          # 统一图标包装器
│   │   │   └── SvgIcon.svelte       # 直接渲染 .svg 文件
│   │   ├── images/                  # 静态图片资源
│   │   ├── page-components/         # 页面级/布局级组件：DataTable、DataForm、DataDialog、Field、AppHeader 等
│   │   ├── page-styles/             # 全局样式和主题元数据
│   │   │   ├── app.css              # Tailwind CSS 入口
│   │   │   ├── index.scss           # 额外的全局 SCSS 样式
│   │   │   └── index.ts             # 主题列表（如 default、wintry）
│   │   ├── stores/                  # 全局状态（如确认对话框）
│   │   ├── types/                   # 共享 TypeScript 类型
│   │   └── utils/                   # 通用工具函数
│   └── routes/                      # SvelteKit 路由
│       ├── (pages)/                 # 标准全页面路由
│       │   ├── data-production/     # 元数据、采集、导入相关页面
│       │   ├── data-management/     # 数据管理、清洗、归档相关页面
│       │   ├── data-sets/           # 数据集列表、发布相关页面
│       │   ├── data-models/         # 数据模型、模板相关页面
│       │   ├── data-adapters/       # 数据适配器、规则相关页面
│       │   ├── data-visualization/  # 表格、图表、地图、仪表盘相关页面
│       │   ├── sample/              # 开发示例/演示页面
│       │   └── tool/guide/          # 文档/指南页面
│       ├── api/                     # Mock API 服务端路由
│       │   ├── auth/user/[action]/+server.ts
│       │   └── data-*/[action]/+server.ts  # 各模块的 mock CRUD
│       ├── +layout.svelte           # 根布局：渲染 header 和左侧边栏
│       ├── menu.json                # 应用菜单数据（最多 3 级）
│       └── +page.ts                 # 预渲染首页
├── static/                          # 复制到构建输出的静态资源
├── tests/                           # Playwright E2E 测试
│   ├── crud-demo.spec.ts            # CrudDemo 页面测试
│   └── guide-pages.spec.ts          # 指南页面测试
├── .env                             # 环境变量（不提交）
├── .gitignore
├── .npmrc                           # `engine-strict=true`
├── .prettierrc
├── .prettierignore
├── components.json
├── eslint.config.js
├── package.json
├── package-lock.json                # npm 锁文件
├── playwright.config.ts             # Playwright E2E 测试配置
├── pnpm-workspace.yaml
├── tsconfig.json
└── vite.config.ts
```

### 重要路径和别名

- `$lib` → `src/lib`
- `$env/static/public` → 公开环境变量（必须以 `PUBLIC_` 开头）
- `$env/static/private` → 仅服务端可用的环境变量

## 构建、开发和质量命令

全部命令定义在 `package.json` 中：

```bash
# 安装依赖
npm install

# 启动 Vite 开发服务器
npm run dev

# 构建生产静态站点
npm run build

# 本地预览生产构建
npm run preview

# 同步 SvelteKit 生成类型并运行类型检查
npm run check

# 同上，但监听模式
npm run check:watch

# 代码格式和 ESLint 检查
npm run lint

# 自动格式化整个项目
npm run format

# 运行 Playwright E2E 测试
npm run test

# 以交互式 UI 模式运行 Playwright 测试
npm run test:ui

# 以调试模式运行 Playwright 测试
npm run test:debug
```

> **注意：** `npm run check`、`npm run build`、`npm run lint` 和 `npm run test` 目前均已通过。

## 代码风格和约定

- **语言**：源码使用英文。
- **缩进**：Tab（`.prettierrc` 配置）。
- **引号**：单引号。
- **尾随逗号**：禁用。
- **打印宽度**：100 字符。
- **Svelte 模式**：`vite.config.ts` 对 `node_modules` 以外的所有文件强制启用 Runes 模式。禁止使用旧版 Svelte 模式（不要 `$:`、`export let` 属性、`on:click`、`<slot>`）。
- **Props**：使用 `$props()`。
- **State**：使用 `$state()`；计算属性优先使用 `$derived()`，而非 `$effect()`。
- **事件**：使用属性风格的事件处理器，例如 `onclick={() => ...}`。
- **插槽**：使用 `{#snippet ...}` 和 `{@render ...}` 替代 `<slot>`。
- **Tailwind 样式表**：`.prettierrc` 将 `tailwindStylesheet` 指向 `./src/lib/page-styles/app.css`，用于类名排序。
- **类名合并**：组件中使用 `cn(...)`（来自 `$lib/utils`，基于 `clsx` + `tailwind-merge`）合并 Tailwind 类。
- **图标**：图标有两种使用方式：
  - `src/lib/icons/components/` 中的 **Svelte 组件**，适合手工调优的图标。
  - `src/lib/icons/svgs/` 中的 **原始 `.svg` 文件**，通过 `@poppanator/sveltekit-svg` 作为组件导入。
  - 使用 `$lib/icons/` 中的 `Icon` 包装器按名称选择图标；默认使用组件模式，并回退到 `.svg` 文件。可通过 `source="component"` 或 `source="svg"` 强制指定模式。所有图标组件都接受 `class`、`size`、`stroke`、`fill` 属性，便于样式调整。

### 提交前质量检查

在构建/检查问题修复后，运行：

```bash
npm run check    # TypeScript + Svelte 检查
npm run lint     # Prettier + ESLint
```

## 环境变量

公开环境变量通过 `$env/static/public` 暴露给客户端，必须以 `PUBLIC_` 开头。

当前已知的公开变量：

- `PUBLIC_SYSTEM_TITLE` — 用于 `src/routes/+layout.svelte`、`src/lib/page-components/app/AppAvatar.svelte` 和 `src/lib/page-components/app/AppInfo.svelte`，设置页面标题和顶部品牌。
- `PUBLIC_API_BASE_URL` — API 基础域名；为空表示同源；生产环境可指向真实后端。
- `PUBLIC_API_PREFIX` — 统一 API 前缀，默认 `/api`。例如 `/auth/user/...` 会变为 `/api/auth/user/...`。

仅服务端使用的密钥应使用 `$env/static/private`，且**不要**以 `PUBLIC_` 开头。`.env` 文件已被 Git 忽略，请勿提交密钥。

## 路由和渲染

- 根布局（`src/routes/+layout.svelte`）为每个路由包裹 `AppHeader` 并设置文档标题。
- 根布局加载文件（`src/routes/+layout.ts`）设置了 `export const prerender = true;`，因此默认所有页面都会预渲染。
- 首页（`src/routes/+page.ts`）也设置了 `export const prerender = true;`。
- 存在两个路由组：
  - `(pages)/` — 标准全页面路由（包含示例页面）
  - `(window)/` — 计划用于窗口/弹窗式路由
- 由于项目使用 `@sveltejs/adapter-static`，动态服务端路由和 API 端点（`+page.server.ts`、`+server.ts`）除非标记为预渲染或从静态输出中排除，否则构建会失败。如需动态路由，请移除或覆盖 `src/routes/+layout.ts` 中的 `prerender`。

## 认证和安全注意事项

- `better-auth` 和 `@fire-shield/sveltekit` 已安装但**尚未接入代码**。如需实现认证，请使用 SvelteKit 服务端 hooks，并将密钥存放在 `$env/static/private`。
- 不要在客户端代码中暴露密钥；服务端专用值使用 `$env/static/private`。
- 不要提交 `.env` 文件；`.gitignore` 已排除。
- `robots.txt` 默认允许所有爬虫。

## 部署

1. 运行 `npm run build` 生成静态站点到 `/build`。
2. 使用任意静态文件服务器（Nginx、Apache、GitHub Pages、Netlify、Vercel、Cloudflare Pages 等）托管 `/build` 内容。
3. 如果部署到非根路径，请在 `svelte.config.js` 中配置 `paths.base`（当前未设置基础路径）。

## 已知问题

已解决：

1. **Tailwind 样式表路径**：`.prettierrc` 已将 `tailwindStylesheet` 指向 `./src/lib/page-styles/app.css`。
2. **AppHeader SCSS 注释**：`AppHeader.svelte` 不再使用 `lang="scss"` 或 `//` 注释，而是使用 Tailwind 工具类。

当前：

- 无。

## HTTP、Service 和 Server State

- **HTTP 客户端**（`src/lib/common/http/index.ts`）：基于 `fetch` 的封装，使用 `PUBLIC_API_BASE_URL` + `PUBLIC_API_PREFIX` 拼接 URL，发送 JSON，非 2xx 响应抛出 `HttpError`。
- **基础 Service**（`src/lib/common/service/index.ts`）：`BaseServiceImpl<T>` 提供 `findById`、`findAll`、`findByPager`、`save`、`update`、`deleteById`、`deleteAll`。所有调用均使用 POST + JSON body。
- **领域 Service**（`src/lib/app-services/system/index.ts`）：例如 `userServices = new BaseServiceImpl<User>('/auth/user')`。
- **TanStack Query**（`src/lib/common/query/query-client.ts`）：单例 `QueryClient` 在 `src/routes/+layout.svelte` 中提供；页面/组件应使用 `@tanstack/svelte-query` 的 `createQuery` / `createMutation`。
- **Mock API**：`src/routes/api/auth/user/[action]/+server.ts` 是一个自包含的 SvelteKit 服务端路由，维护内存用户数组、`@faker-js/faker` 工厂和 CRUD 处理器，用于本地开发；它设置了 `export const prerender = false`。

## 给 AI Agent 的注意事项

- 项目非常早期，许多 `src/lib/` 和 `src/routes/` 目录是空占位符。在假设某目录已有逻辑前，请先确认其内容。
- 始终遵循 Svelte 5 Runes 模式约定；旧版 Svelte 4 模式会因强制启用 Runes 而中断或表现异常。
- Tailwind v4 的导入语法（`@import 'tailwindcss'`）只应放在 Tailwind 插件处理的文件中，不要放在先由 Sass 预处理的文件中。
- 组件应保持模块化，放在 `src/lib/components/`；`src/lib/page-components/` 仅用于顶层布局/页面外壳组件。
- 新增依赖时，优先使用与现有 `package-lock.json` 一致的 npm 命令。如果引入 pnpm 专用特性，请相应更新锁文件处理。
- Playwright E2E 测试位于 `tests/`；运行 `npm run test` 执行。配置使用 `channel: 'chrome'` 以复用系统 Chrome 浏览器，避免下载 Chromium。
