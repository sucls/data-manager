# 开发手册

本文档面向参与本项目开发的工程师，说明环境准备、日常开发流程、代码规范以及常用模块的使用方式。

## 环境准备

### 依赖要求

- Node.js 22+
- npm 10+

### 安装依赖

```bash
npm install
```

### 启动开发服务器

```bash
npm run dev
```

默认监听 `http://localhost:5173`。

## 常用命令

| 命令              | 作用                         |
| ----------------- | ---------------------------- |
| `npm run dev`     | 启动 Vite 开发服务器         |
| `npm run build`   | 构建生产静态站点             |
| `npm run preview` | 预览生产构建                 |
| `npm run check`   | Svelte + TypeScript 类型检查 |
| `npm run lint`    | Prettier + ESLint 检查       |
| `npm run format`  | 自动格式化                   |
| `npm run test`    | 运行 Playwright E2E 测试     |
| `npm run test:ui` | Playwright 交互式 UI 模式    |

## 项目结构约定

```
src/
├── lib/
│   ├── app-services/     # 领域服务实例，如 userServices
│   ├── app-types/        # 应用/领域类型
│   ├── common/
│   │   ├── http/         # fetch 封装、HttpError
│   │   ├── service/      # BaseService 接口与实现
│   │   └── query/        # TanStack Query 客户端
│   ├── components/       # 通用 UI 组件
│   ├── icons/            # 图标组件与 SVG
│   ├── page-components/  # 页面级组件
│   └── types/            # 通用 TypeScript 类型
└── routes/               # SvelteKit 路由
```

## 代码规范

- **语言**：源码使用英文，注释和文档使用中文。
- **缩进**：Tab（Prettier 已配置）。
- **引号**：单引号。
- **Svelte 5**：强制 Runes 模式，禁止旧语法：
  - 不使用 `$:`
  - 不使用 `export let` 声明 props
  - 不使用 `on:click`，改用 `onclick`
  - 不使用 `<slot>`，改用 `{#snippet}` / `{@render}`
- **Tailwind**：使用 Tailwind CSS v4 语法，类名合并使用 `cn(...)`。

## HTTP 请求

统一使用 `src/lib/common/http` 中的方法：

```ts
import { get, post, put, patch, del } from '$lib/common/http';

const list = await post('/auth/user/findByPager', {
	data: { pageIndex: 1, pageSize: 10, conditions: {}, orders: {} }
});
```

URL 会自动拼接 `PUBLIC_API_BASE_URL` + `PUBLIC_API_PREFIX`。

## 服务层

通过 `BaseServiceImpl` 快速创建领域服务：

```ts
import { BaseServiceImpl } from '$lib/common/service';
import type { User } from '$lib/app-types';

export const userServices = new BaseServiceImpl<User>('/auth/user');
```

提供的方法包括 `findById`、`findAll`、`findByPager`、`save`、`update`、`deleteById`、`deleteAll`。

## 服务端状态

使用 `@tanstack/svelte-query` 管理服务端状态：

```ts
import { createQuery, createMutation } from '@tanstack/svelte-query';

const query = createQuery({
	queryKey: ['users', pageIndex, pageSize],
	queryFn: () => userServices.findByPager({ pageIndex, pageSize }, {}, {})
});
```

变更操作成功后，使用 `queryClient.invalidateQueries` 刷新列表。

## 测试

Playwright E2E 测试位于 `tests/`：

```bash
npm run test
```

测试使用系统已安装的 Chrome，无需下载 Chromium 二进制文件。

## 构建与部署

```bash
npm run build
```

输出到 `/build`，可部署到任意静态文件服务器。如需部署到非根路径，请在 `svelte.config.js` 中配置 `paths.base`。

## 常见问题

### 开发服务器启动后页面空白

检查浏览器控制台是否有 Vite HMR 连接错误，尝试刷新页面或重启 `npm run dev`。

### 类型检查报错

运行 `npm run check` 定位问题，常见原因是使用了旧版 Svelte 语法或类型推断失败。

### Playwright 测试找不到浏览器

确保系统已安装 Google Chrome。配置中通过 `channel: 'chrome'` 复用系统 Chrome，不依赖下载的 Chromium。

<style lang="scss">
	h1 {
		font-size: 2rem;
		font-weight: 700;
		margin-bottom: 0.75rem;
		color: #0f172a;

		:global(.dark) & {
			color: #f8fafc;
		}
	}

	h2 {
		font-size: 1.25rem;
		font-weight: 600;
		margin-top: 2rem;
		margin-bottom: 0.75rem;
		padding-bottom: 0.25rem;
		border-bottom: 1px solid #e2e8f0;
		color: #1e293b;

		:global(.dark) & {
			color: #e2e8f0;
			border-color: #334155;
		}
	}

	p {
		color: #475569;
		line-height: 1.6;
		margin-bottom: 1rem;

		:global(.dark) & {
			color: #94a3b8;
		}
	}

	table {
		width: 100%;
		border-collapse: collapse;
		margin-bottom: 1.5rem;
		font-size: 0.875rem;
		border: 1px solid #e2e8f0;
		border-radius: 0.5rem;
		overflow: hidden;

		:global(.dark) & {
			border-color: #334155;
		}
	}

	th,
	td {
		padding: 0.75rem 1rem;
		text-align: left;
		border-bottom: 1px solid #e2e8f0;

		:global(.dark) & {
			border-color: #334155;
		}
	}

	th {
		background-color: #f8fafc;
		font-weight: 600;
		color: #334155;

		:global(.dark) & {
			background-color: #1e293b;
			color: #e2e8f0;
		}
	}

	tr:last-child td {
		border-bottom: none;
	}

	tr {
		transition: background-color 150ms ease;
	}

	tr:hover {
		background-color: #f1f5f9;

		:global(.dark) & {
			background-color: #1e293b;
		}
	}

	pre {
		background-color: #f8fafc;
		border: 1px solid #e2e8f0;
		border-radius: 0.5rem;
		padding: 1rem;
		margin-bottom: 1.5rem;
		overflow-x: auto;

		:global(.dark) & {
			background-color: #1e293b;
			border-color: #334155;
		}
	}

	code {
		font-family: 'Fira Mono', ui-monospace, monospace;
		font-size: 0.875rem;
		color: #0f172a;

		:global(.dark) & {
			color: #f8fafc;
		}
	}

	:global(pre code) {
		background-color: transparent;
		padding: 0;
	}
</style>
