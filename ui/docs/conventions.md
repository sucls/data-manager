# 开发规范总结

## HTTP 请求

所有 API 调用必须通过 `$lib/common/http` 的 `post()`/`get()` 等函数，或继承 `BaseServiceImpl<T>` 的服务层，禁止直接使用 `fetch()`。

```typescript
// ✅ 正确：使用服务层
import { dimensionServices } from '$lib/app-services/data-production';
const data = await dimensionServices.findByPager(pager, filter);

// ✅ 正确：使用 HTTP client
import { post } from '$lib/common/http';
const data = await post('/data-production/metadata/dimension/findByPager', {
	data: { pager, filter }
});

// ❌ 错误：直接 fetch
const res = await fetch('/api/data-production/metadata/dimension/findByPager', {
	method: 'POST',
	body: JSON.stringify(body),
	headers: { 'Content-Type': 'application/json' }
});
```

## 组件位置

- `src/lib/page-components/` — 页面级可复用组件（DataTable, DataForm, SurveyDesigner 等）
- `src/lib/collection/` — 采集工具核心逻辑（插件式架构，与 UI 无关）
- `src/lib/survey/` — 已移入 `page-components/survey/`

## 类型分层

| 位置              | 内容         | 示例                                                          |
| ----------------- | ------------ | ------------------------------------------------------------- |
| `types/common.ts` | 平台通用类型 | `Pager`, `PageResponse<T>`, `FilterCondition`, `SaveResponse` |
| `app-types/`      | 业务实体类型 | `Dimension`, `Measure`, `DataSet`, `Dashboard`                |

## 状态命名

- 使用**单单词**命名（`reviewing` 而非 `pending_review`）
- 配合中文描述映射：

```typescript
export const DataStatusValues = {
	DRAFT: 'draft',
	REVIEWING: 'reviewing',
	APPROVED: 'approved',
	PUBLISHED: 'published',
	ARCHIVED: 'archived'
} as const;

export type DataStatus = (typeof DataStatusValues)[keyof typeof DataStatusValues];

export const DataStatusLabels: Record<DataStatus, string> = {
	draft: '草稿',
	reviewing: '审查中',
	approved: '已批准',
	published: '已发布',
	archived: '已归档'
};
```

## Svelte 5 Runes 规则

- `export let` → `$props()`
- `$:` → `$derived()` / `$effect()`
- `createEventDispatcher()` → 回调 props（`onsave`, `onpreview`）
- `on:click` → `onclick`，`on:click|stopPropagation` → `onclick={(e) => { e.stopPropagation(); ... }}`
- `<slot>` → `{#snippet}` + `{@render}`

## Svelte 模板限制

- 禁止三元表达式渲染 HTML：`{cond ? <div>...</div> : null}` → 用 `{#if cond} <div>...</div> {/if}`
- `bind:value` 只能绑定**标识符或简单成员表达式**，不能用于可选链或计算属性：
  - ❌ `bind:value={obj?.prop}`
  - ❌ `bind:value={arr[idx]?.prop}`
  - ✅ `bind:value={obj.prop}`
  - 链式访问改用 `value` + `oninput`

## 图标命名

`src/lib/icons/svgs/` 中的 SVG 文件按 camelCase 引用：

| SVG 文件           | 引用名        |
| ------------------ | ------------- |
| `chevron-up.svg`   | `chevronUp`   |
| `chevron-down.svg` | `chevronDown` |
| `file-text.svg`    | `fileText`    |
| `data-chart.svg`   | `dataChart`   |

```svelte
<Icon name="chevronUp" />
<!-- ✅ -->
<Icon name="chevron-up" />
<!-- ❌ 找不到 -->
```

## 采集工具插件

每种采集形式实现 `CollectionTypePlugin` 接口，通过 `collectionTypeManager.register()` 注册：

```typescript
const plugin: CollectionTypePlugin = {
	type: 'questionnaire',
	name: '问卷',
	icon: 'questionnaire',
	defaultModel: { pages: [] },
	designer: SurveyDesigner, // 设计器组件
	renderer: SurveyRenderer // 运行时渲染器
};
collectionTypeManager.register(plugin);
```

## 维度结构

维度（`Dimension`）的枚举值不再使用 `enumValues` 字段，改为通过 `DimensionItem` 实体管理树形子项：

```
维度
├── 维度项（根）
│   ├── 维度项（子）
│   └── 维度项（子）
└── 维度项（根）
```

`DimensionItem` 通过 `parentId` 实现父子关系，`findByDimensionId` 查询某维度下所有项，前端构建树结构。
