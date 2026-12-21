---
name: web-manager-dev-assistant
description: Provides project-specific guidance and conventions for the web-manager SvelteKit admin UI codebase. Use whenever the user is working on web-manager, adding or editing pages/components/services, implementing code-map conversions, building DataTable or Field forms, or running the check/lint/test/build pipeline — even if they don't explicitly mention the project name.
---

# web-manager 项目开发助手

## 快速开始

- 技术栈：SvelteKit 2 + Svelte 5（Runes 强制）+ TypeScript 6 + Tailwind CSS v4 + Vite 8 + shadcn-svelte。
- 静态站点：`@sveltejs/adapter-static`，默认 `prerender = true`。
- 包管理：npm，保留 `package-lock.json`。
- 更详细背景见项目根目录 `AGENTS.md`。

## 编码规范

- 所有 `.svelte` / `.svelte.ts` / `.svelte.js` 强制 Runes 模式；禁止 `$:`、`export let`、`on:click`、`<slot>`。
- Props 用 `$props()`；状态用 `$state()`；计算优先 `$derived()` 而非 `$effect()`。
- 事件用属性风格：`onclick={() => ...}`；插槽用 `{#snippet}` / `{@render}`。
- 源码英文；缩进 Tab；单引号；无尾随逗号；print width 100。
- Tailwind 类合并用 `cn(...)`（`$lib/utils`）；图标用 `$lib/icons/Icon.svelte`。

## 目录约定

- `$lib/components/ui/*`：shadcn-svelte 基础组件。
- `$lib/components/*`：可复用业务组件。
- `$lib/page-components/*`：页面级/布局级组件，如 AppHeader、DataTable、DataForm、Field。
- `$lib/common/*`：通用基础设施（http、service、query、code-map）。
- `$lib/app-services/*`：领域服务实例；`$lib/app-types/*`：领域类型。
- `$lib/utils/*`：通用工具函数。
- `src/routes/(pages)/`：标准页面；`src/routes/(window)/`：窗口/弹窗式页面。

## 常用模式

### HTTP / Service

```ts
import { userServices } from '$lib/app-services/system';
const { data } = await userServices.findByPager({ page: 1, rows: 10, sorter: {} });
```

### 代码集（code-map）

```ts
import { getConvert, convertCodeToText } from '$lib/common/code-map';
import { registerCodeMapQuery } from '$lib/common/service';

// 在页面入口注入查询实现
registerCodeMapQuery({
	async query(codemap) {
		return post<CodeMapItem[]>('/base/codemapItem/findCodemapItemTree', {
			data: { codemapCode: codemap }
		});
	}
});

// 在组件里读取
const items = getConvert('status').items;
const text = convertCodeToText(items, 'active');
```

### DataTable

列配置支持 `type`、`codemap`、`formatter`、`cell`：

```ts
const columns: DataTableColumn<User>[] = [
	{ key: 'status', title: '状态', codemap: 'user_status' },
	{ key: 'amount', title: '金额', type: 'number' },
	{ key: 'createdAt', title: '创建时间', type: 'datetime' },
	{ key: 'name', title: '名称', formatter: (v) => String(v).toUpperCase() }
];
```

### Field 表单控件

```svelte
<script lang="ts">
	import { FieldInput, FieldSelect, FieldRadio } from '$lib/page-components/field';
</script>

<FieldInput bind:value={formData.name} placeholder="请输入" />
<FieldSelect bind:value={formData.role} codemap="role" />
<FieldRadio
	bind:value={formData.status}
	options={[
		{ value: 'active', label: '启用' },
		{ value: 'inactive', label: '停用' }
	]}
/>
```

## 工作流检查清单

新增页面/功能时：

1. 确认是否需要新的 code-map；如需，在页面入口注入 `registerCodeMapQuery`。
2. 表格列优先使用 `type` / `codemap` / `formatter` 渲染，避免手写单元格 snippet。
3. 表单控件优先使用 `Field*` 组件，label / 校验由外层 `DataFormField` 负责。
4. 修改后运行：

```bash
npm run check && npm run lint && npm run test && npm run build
```

## 注意事项

- 禁止暴露非 `PUBLIC_` 环境变量到客户端；服务端密钥用 `$env/static/private`。
- 不要新增 `+page.server.ts` / `+server.ts` 动态路由，除非处理 prerender。
- 不要提交 `.env`；`.gitignore` 已排除。
- 优先使用 `SvelteMap` 而非原生 `Map`（ESLint 强制）。
