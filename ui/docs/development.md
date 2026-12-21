# 数据管理系统 — 开发文档

> 版本：v1.0
> 日期：2026-07-02
> 状态：草稿

---

## 1. 技术架构

### 1.1 技术栈

| 层       | 技术                               | 备注                |
| -------- | ---------------------------------- | ------------------- |
| 框架     | SvelteKit 2 + Svelte 5             | Runes 模式强制      |
| 语言     | TypeScript 6+                      | Strict 模式         |
| 样式     | Tailwind CSS v4 + shadcn-svelte    | Nova 风格           |
| 表格     | @tanstack/svelte-table             | DataTable 底层      |
| 表单验证 | sveltekit-superforms + Zod         |                     |
| 图表     | layerchart + echarts               |                     |
| 地图     | svelte-maplibre                    |                     |
| 拖拽画布 | @xyflow/svelte                     | 表单设计器          |
| 布局     | paneforge                          | 可调整大小面板      |
| 状态管理 | TanStack Query + Svelte 5 Runes    | 服务端 + 客户端状态 |
| 构建     | Vite 8 + adapter-static            | 静态站点输出        |
| Mock API | SvelteKit server routes + faker.js | 开发阶段使用        |

### 1.2 架构模式

- **模块化**：6 大模块独立目录，通过类型定义和服务层交互
- **注册表模式**：采集工具类型和适配器使用插件式注册表
- **服务层**：统一的 BaseServiceImpl CRUD 模式
- **组件复用**：基础 CRUD 复用 DataTable/DataForm/DataDialog，差异点通过 slot/snippet 定制
- **Mock 优先**：先用 SvelteKit server routes + faker.js 模拟数据，后续切换真实 API

---

## 2. 项目目录结构

> 新增/修改的目录和文件以 `[+]` 标记

```
src/
├── app-types/                          # TypeScript 类型定义
│   ├── index.ts                        # 导出所有模块类型
│   ├── data-production.ts    [+]       # 数据生产类型（Dimension, Measure, CollectionInstrument 等）
│   ├── data-management.ts    [+]       # 数据管理类型
│   ├── data-sets.ts          [+]       # 数据集类型
│   ├── data-models.ts        [+]       # 数据模型类型
│   ├── data-adapters.ts      [+]       # 数据适配器类型
│   └── data-visualization.ts [+]       # 数据可视化类型
│
├── app-services/                       # 服务层
│   ├── data-production/      [+]
│   │   ├── index.ts                   # barrel export
│   │   ├── dimensionServices.ts       # 维度 CRUD 服务
│   │   ├── measureServices.ts         # 度量 CRUD 服务
│   │   ├── catalogServices.ts         # 目录 CRUD 服务
│   │   ├── collectionServices.ts      # 采集工具服务
│   │   └── importServices.ts          # 导入服务（含文件上传）
│   ├── data-management/      [+]
│   │   ├── index.ts
│   │   ├── dataServices.ts           # 采集数据服务
│   │   ├── cleaningServices.ts       # 清洗规则/作业服务
│   │   └── archiveServices.ts        # 归档服务
│   ├── data-sets/            [+]
│   │   ├── index.ts
│   │   └── dataSetServices.ts        # 数据集 CRUD + 发布服务
│   ├── data-models/          [+]
│   │   ├── index.ts
│   │   └── dataModelServices.ts      # 数据模型 CRUD + 模板服务
│   ├── data-adapters/        [+]
│   │   ├── index.ts
│   │   └── dataAdapterServices.ts    # 适配器 CRUD + 执行服务
│   └── data-visualization/   [+]
│       ├── index.ts
│       └── dashboardServices.ts      # 大屏 CRUD 服务
│
├── collection/                [+]       # 采集工具核心逻辑（插件式架构）
│   ├── types.ts                        # CollectionTypePlugin 接口
│   ├── manager.svelte.ts               # CollectionTypeManager 注册表
│   ├── built-in.ts                     # 注册内置类型插件
│   ├── Placeholder.svelte              # 开发阶段占位组件
│   └── plugins/
│       ├── form/                       # 表单式采集（x-data-spreadsheet）
│       ├── questionnaire/              # 问卷采集（survey-app 迁移）
│       └── excel/                      # Excel 采集
│
├── adapters/                [+]       # 数据适配器核心逻辑
│   ├── types.ts                       # 适配器相关类型
│   ├── registry.svelte.ts            # 适配器注册表
│   ├── built-in/                     # 内置转换器
│   │   ├── string-to-number.ts
│   │   ├── date-format.ts
│   │   ├── json-to-csv.ts
│   │   └── index.ts
│   └── index.ts
│
├── page-components/                   # 页面级组件
│   ├── collection-designer/   [+]     # 采集设计器 UI
│   │   ├── CollectionDesigner.svelte  # 统一入口，按类型分发
│   │   ├── CollectionToolbar.svelte   # 公共工具栏
│   │   ├── form/                     # 表单设计器子组件
│   │   │   ├── FormDesigner.svelte
│   │   │   ├── FieldPalette.svelte
│   │   │   ├── FormCanvas.svelte
│   │   │   ├── CanvasNode.svelte
│   │   │   ├── PropertyPanel.svelte
│   │   │   └── FormPreview.svelte
│   │   ├── questionnaire/            # 问卷设计器子组件
│   │   │   └── ...
│   │   └── excel-template/           # Excel模板设计器子组件
│   │       └── ...
│   ├── upload/               [+]
│   │   ├── UploadZone.svelte          # 文件拖拽上传
│   │   ├── ParsePreview.svelte       # 解析预览表格
│   │   └── index.ts
│   ├── data-preview/         [+]
│   │   ├── DataPreview.svelte        # 通用数据预览表格
│   │   └── index.ts
│   ├── field-mapper/         [+]
│   │   ├── FieldMapper.svelte        # 列到字段映射
│   │   └── index.ts
│   ├── status-flow/          [+]
│   │   ├── StatusFlow.svelte         # 状态流转可视化
│   │   └── index.ts
│   ├── batch-action/         [+]
│   │   ├── BatchActionBar.svelte     # 批量操作栏
│   │   └── index.ts
│   ├── chart/                [+]
│   │   ├── ChartConfigurator.svelte  # 图表配置器
│   │   ├── ChartPreview.svelte       # 图表预览
│   │   └── index.ts
│   ├── map/                  [+]
│   │   ├── MapConfigurator.svelte    # 地图配置器
│   │   ├── MapPreview.svelte         # 地图预览
│   │   └── index.ts
│   ├── dashboard/            [+]
│   │   ├── DashboardBuilder.svelte   # 大屏设计器
│   │   ├── DashboardToolbar.svelte
│   │   ├── WidgetPalette.svelte
│   │   ├── DashboardCanvas.svelte
│   │   ├── WidgetConfigPanel.svelte
│   │   ├── widgets/
│   │   │   ├── TableWidget.svelte
│   │   │   ├── ChartWidget.svelte
│   │   │   ├── MapWidget.svelte
│   │   │   ├── MetricWidget.svelte
│   │   │   ├── TextWidget.svelte
│   │   │   └── ImageWidget.svelte
│   │   └── index.ts
│   └── expression-editor/    [+]
│       ├── ExpressionEditor.svelte   # 表达式编辑器
│       └── index.ts
│
├── routes/                            # SvelteKit 路由
│   ├── (pages)/
│   │   ├── data-production/   [+]
│   │   │   ├── metadata/             # 元数据管理
│   │   │   │   ├── dimension/+page.svelte
│   │   │   │   ├── measure/+page.svelte
│   │   │   │   └── catalog/+page.svelte
│   │   │   ├── collection/           # 采集工具
│   │   │   │   ├── design/+page.svelte
│   │   │   │   ├── instruments/+page.svelte
│   │   │   │   └── data/+page.svelte
│   │   │   └── import/               # 数据导入
│   │   │       ├── excel/+page.svelte
│   │   │       ├── csv/+page.svelte
│   │   │       └── json/+page.svelte
│   │   ├── data-management/  [+]
│   │   │   ├── list/+page.svelte
│   │   │   ├── cleaning/+page.svelte
│   │   │   └── archive/+page.svelte
│   │   ├── data-sets/        [+]
│   │   │   ├── list/+page.svelte
│   │   │   └── publish/+page.svelte
│   │   ├── data-models/      [+]
│   │   │   ├── list/+page.svelte
│   │   │   └── templates/+page.svelte
│   │   ├── data-adapters/    [+]
│   │   │   ├── list/+page.svelte
│   │   │   └── rules/+page.svelte
│   │   └── data-visualization/ [+]
│   │       ├── table/+page.svelte
│   │       ├── chart/+page.svelte
│   │       ├── map/+page.svelte
│   │       └── dashboard/+page.svelte
│   │
│   └── api/                           # Mock API routes
│       ├── data-production/    [+]
│       │   ├── import/[action]/+server.ts
│       │   ├── collection/[action]/+server.ts
│       │   └── metadata/[action]/+server.ts
│       ├── data-management/    [+]
│       │   └── [action]/+server.ts
│       ├── data-sets/          [+]
│       │   └── [action]/+server.ts
│       ├── data-models/        [+]
│       │   └── [action]/+server.ts
│       ├── data-adapters/      [+]
│       │   └── [action]/+server.ts
│       └── data-visualization/ [+]
│           └── [action]/+server.ts
│
└── menu.json                  [修改]   # 用户新菜单结构
```

---

## 3. 核心类型定义

### 3.1 数据生产 (`src/lib/app-types/data-production.ts`)

```typescript
// ===== 元数据 =====

export interface Dimension {
	id: string;
	name: string;
	code: string;
	description: string;
	dataType: 'string' | 'number' | 'date' | 'boolean';
	catalogId?: string;
	enumValues?: string[];
	sortOrder: number;
	status: 'active' | 'inactive';
	createdAt: string;
}

export interface Measure {
	id: string;
	name: string;
	code: string;
	description: string;
	dataType: 'integer' | 'decimal' | 'percentage' | 'currency';
	unit?: string;
	aggregationMethod: 'sum' | 'avg' | 'count' | 'max' | 'min' | 'none';
	decimalPlaces: number;
	catalogId?: string;
	sortOrder: number;
	status: 'active' | 'inactive';
	createdAt: string;
}

export interface Catalog {
	id: string;
	name: string;
	code: string;
	parentId?: string;
	sortOrder: number;
	description?: string;
}

// ===== 采集工具（参见 src/lib/collection/types.ts） =====

export interface CollectionInstrument {
	id: string;
	title: string;
	description: string;
	instrumentType: string; // 对应 CollectionTypePlugin.type
	model: unknown; // 类型特定的模型定义（JSON Schema）
	dimensions: string[]; // 关联维度ID
	measures: string[]; // 关联度量ID
	status: 'draft' | 'published' | 'closed';
	responseCount: number;
	version: number;
	createdAt: string;
	updatedAt: string;
}

// ===== 表单字段（表单类型的模型元素） =====

export type FormFieldType =
	| 'text'
	| 'textarea'
	| 'number'
	| 'date'
	| 'time'
	| 'select'
	| 'radio'
	| 'checkbox'
	| 'switch'
	| 'file'
	| 'image'
	| 'rating'
	| 'matrix';

export interface FormField {
	id: string;
	type: FormFieldType;
	label: string;
	required: boolean;
	placeholder?: string;
	defaultValue?: unknown;
	options?: { label: string; value: string }[];
	validation?: {
		min?: number;
		max?: number;
		minLength?: number;
		maxLength?: number;
		pattern?: string;
	};
	dimensionId?: string;
	measureId?: string;
	sortOrder: number;
	layout?: { width: 'full' | 'half' | 'third' };
}

// ===== 数据导入 =====

export interface ImportRecord {
	id: string;
	fileName: string;
	fileType: 'excel' | 'csv' | 'json';
	fileSize: number;
	rowCount: number;
	columns: ImportColumn[];
	status: 'pending' | 'parsing' | 'preview' | 'confirmed' | 'imported' | 'failed';
	createdAt: string;
	createdBy: string;
	errorMessage?: string;
}

export interface ImportColumn {
	key: string;
	name: string;
	type: 'string' | 'number' | 'date' | 'boolean';
	sampleValues: unknown[];
	mappedField?: string;
}
```

### 3.2 数据管理 (`src/lib/app-types/data-management.ts`)

```typescript
export type DataStatus = 'draft' | 'pending_review' | 'approved' | 'published' | 'archived';

export interface CollectedData {
	id: string;
	formId: string;
	values: Record<string, unknown>;
	status: DataStatus;
	submittedBy: string;
	submittedAt: string;
	reviewedBy?: string;
	reviewedAt?: string;
	tags?: string[];
}

export interface CleaningRule {
	id: string;
	name: string;
	type: 'dedup' | 'trim' | 'format' | 'convert' | 'validate' | 'replace' | 'fill';
	field: string;
	config: Record<string, unknown>;
	enabled: boolean;
}

export interface CleaningJob {
	id: string;
	name: string;
	rules: string[];
	datasetId?: string;
	status: 'pending' | 'running' | 'completed' | 'failed';
	affectedRows: number;
	createdAt: string;
}
```

### 3.3 数据集 (`src/lib/app-types/data-sets.ts`)

```typescript
export interface DataSet {
	id: string;
	name: string;
	code: string;
	description: string;
	sourceType: 'import' | 'collection' | 'api';
	sourceId?: string;
	columns: DataSetColumn[];
	rowCount: number;
	version: number;
	status: 'draft' | 'published' | 'deprecated';
	tags: string[];
	createdAt: string;
	publishedAt?: string;
}

export interface DataSetColumn {
	key: string;
	name: string;
	type: 'string' | 'number' | 'date' | 'boolean';
	semanticType?: 'dimension' | 'measure';
	refId?: string;
	description?: string;
}

export interface DataSetVersion {
	id: string;
	datasetId: string;
	version: number;
	snapshot: DataSetColumn[];
	rowCount: number;
	changelog: string;
	createdAt: string;
}

export interface DataSetQuery {
	datasetId: string;
	filters?: { field: string; operator: string; value: unknown }[];
	sort?: { field: string; direction: 'asc' | 'desc' }[];
	pageIndex: number;
	pageSize: number;
}
```

### 3.4 数据模型 (`src/lib/app-types/data-models.ts`)

```typescript
export interface DataModel {
	id: string;
	name: string;
	code: string;
	description: string;
	datasetId: string;
	mappings: ModelMapping[];
	computedFields: ComputedField[];
	status: 'draft' | 'active';
	createdAt: string;
}

export interface ModelMapping {
	modelField: string;
	modelLabel: string;
	datasetField: string;
	dataType: string;
	transformExpr?: string;
	aggregation?: 'sum' | 'avg' | 'count' | 'max' | 'min' | 'none';
}

export interface ComputedField {
	name: string;
	label: string;
	expression: string;
	dataType: string;
}

export interface ModelTemplate {
	id: string;
	name: string;
	description: string;
	category: string;
	mappings: ModelMapping[];
	computedFields: ComputedField[];
}
```

### 3.5 数据适配器 (`src/lib/app-types/data-adapters.ts`)

```typescript
export interface DataAdapter {
	id: string;
	name: string;
	code: string;
	description: string;
	type: 'type-converter' | 'format-converter' | 'protocol-adapter';
	sourceType: string;
	targetType: string;
	script?: string;
	rules: ConversionRule[];
	direction: 'inbound' | 'outbound' | 'both';
	status: 'active' | 'inactive';
	createdAt: string;
}

export interface ConversionRule {
	id: string;
	sourceField: string;
	targetField: string;
	defaultValue?: unknown;
	mapping?: Record<string, string>;
	transform?: string;
}

export interface AdapterExecuteRequest {
	adapterId: string;
	data: Record<string, unknown>[];
	options?: Record<string, unknown>;
}

export interface AdapterExecuteResult {
	success: boolean;
	data: Record<string, unknown>[];
	errors?: { row: number; message: string }[];
	metrics: { inputRows: number; outputRows: number; durationMs: number };
}
```

### 3.6 数据可视化 (`src/lib/app-types/data-visualization.ts`)

```typescript
export type VizType = 'table' | 'chart' | 'map' | 'metric' | 'text' | 'image';

export interface Dashboard {
	id: string;
	name: string;
	description: string;
	width: number;
	height: number;
	widgets: DashboardWidget[];
	background?: string;
	status: 'draft' | 'published';
	createdAt: string;
}

export interface DashboardWidget {
	id: string;
	type: VizType;
	title: string;
	x: number;
	y: number;
	width: number;
	height: number;
	datasetId?: string;
	modelId?: string;
	config: ChartConfig | TableConfig | MapConfig | MetricConfig;
}

export interface ChartConfig {
	chartType: 'bar' | 'line' | 'pie' | 'scatter' | 'area' | 'radar' | 'funnel';
	xField: string;
	yField: string[];
	groupField?: string;
	sortBy?: string;
	limit?: number;
	colors?: string[];
	echartsOption?: Record<string, unknown>;
}

export interface TableConfig {
	columns: { field: string; label: string; width?: string }[];
	pageSize: number;
	sortable: boolean;
}

export interface MapConfig {
	longitudeField: string;
	latitudeField: string;
	geoField?: string;
	valueField?: string;
	mapType: 'scatter' | 'heatmap' | 'choropleth' | 'flow';
	zoomLevel?: number;
	center?: [number, number];
}

export interface MetricConfig {
	valueField: string;
	label: string;
	prefix?: string;
	suffix?: string;
	decimalPlaces?: number;
	comparison?: { field: string; label: string };
	trend?: 'up' | 'down' | 'flat';
}
```

---

## 4. API 设计

### 4.1 API 风格

- 统一使用 POST + JSON body
- 路径格式：`/api/{module}/{submodule}/[action]`
- `action` 参数映射到对应的方法：`findById` / `findByPager` / `save` / `update` / `deleteById` / 等
- 错误响应：`{ error: string, status: number }`

### 4.2 端点清单

#### 数据生产 - 元数据

| 端点                                                    | 方法 | 说明     |
| ------------------------------------------------------- | ---- | -------- |
| `POST /api/data-production/metadata/dimension/[action]` | CRUD | 维度管理 |
| `POST /api/data-production/metadata/measure/[action]`   | CRUD | 度量管理 |
| `POST /api/data-production/metadata/catalog/[action]`   | CRUD | 目录管理 |

#### 数据生产 - 采集

| 端点                                                 | 方法                        | 说明         |
| ---------------------------------------------------- | --------------------------- | ------------ |
| `POST /api/data-production/collection/[action]`      | CRUD + submit/publish/close | 采集工具管理 |
| `POST /api/data-production/collection/data/[action]` | findByPager, findById       | 采集数据查询 |

#### 数据生产 - 导入

| 端点                                        | 方法                                               | 说明     |
| ------------------------------------------- | -------------------------------------------------- | -------- |
| `POST /api/data-production/import/[action]` | upload, findById, findByPager, confirm, deleteById | 导入管理 |

#### 其他模块

| 端点                                    | 方法                                     | 说明        |
| --------------------------------------- | ---------------------------------------- | ----------- |
| `POST /api/data-management/[action]`    | findByPager, batchUpdate, clean, archive | 数据管理    |
| `POST /api/data-sets/[action]`          | CRUD + publish, query, versionList       | 数据集      |
| `POST /api/data-models/[action]`        | CRUD + templates, applyTemplate          | 数据模型    |
| `POST /api/data-adapters/[action]`      | CRUD + execute, test                     | 数据适配器  |
| `POST /api/data-visualization/[action]` | CRUD + queryData                         | 可视化/大屏 |

### 4.3 请求/响应格式示例

**请求：**

```json
{
	"pageIndex": 1,
	"pageSize": 20,
	"filter": { "status": "active" },
	"sort": { "sortOrder": "asc" }
}
```

**响应（分页）：**

```json
{
  "total": 100,
  "records": [
    { "id": "1", "name": "维度A", "code": "dim_a", ... }
  ]
}
```

---

## 5. 组件树与复用策略

### 5.1 组件复用矩阵

| 页面场景                     | 复用组件                | 定制方式                   |
| ---------------------------- | ----------------------- | -------------------------- |
| 元数据列表（维度/度量/目录） | DataTable               | column 定义 + toolbar slot |
| 元数据表单（新增/编辑）      | DataForm + DataDialog   | Zod schema + Field 组件    |
| 采集工具列表                 | DataTable + StatusBadge | 状态列 + 操作按钮          |
| 采集数据列表                 | DataTable + StatusFlow  | 状态筛选 + 批量操作        |
| 数据集列表                   | DataTable               | 版本号 + 状态展示          |
| 数据模型列表                 | DataTable               | 关联数据集列               |
| 适配器列表                   | DataTable               | 类型 + 状态列              |
| 数据清洗规则                 | DataTable + DataForm    | 规则类型选择器             |
| 确认操作                     | confirm.open()          | 确认文案 + danger 类型     |
| 提示                         | message.success/error   | 提示文案                   |

### 5.2 复杂组件概述

#### CollectionDesigner（统一采集设计器入口）

```
CollectionDesigner.svelte
├── CollectionToolbar.svelte（保存/发布/预览）
├── {#if instrumentType === 'form'}
│   └── FormDesigner.svelte
│       ├── FieldPalette（拖拽源）
│       ├── FormCanvas（xyflow 画布）
│       └── PropertyPanel（属性编辑）
├── {#if instrumentType === 'questionnaire'}
│   └── QuestionnaireDesigner.svelte
└── {#if instrumentType === 'excel-template'}
    └── ExcelTemplateDesigner.svelte
```

#### DashboardBuilder（大屏设计器）

```
DashboardBuilder.svelte
├── DashboardToolbar
├── WidgetPalette（可拖拽组件类型列表）
├── DashboardCanvas（网格布局，放置 Widget）
│   └── DashboardWidget（容器，包含具体 Widget）
│       ├── TableWidget（内嵌 DataTable）
│       ├── ChartWidget（内嵌 ChartPreview）
│       ├── MapWidget（内嵌 MapPreview）
│       ├── MetricWidget（指标卡片）
│       ├── TextWidget（文本渲染）
│       └── ImageWidget（图片渲染）
└── WidgetConfigPanel（右侧配置面板）
```

---

## 6. 数据流详述

### 6.1 采集工具设计 → 数据采集 → 数据入库

```
用户打开采集设计器
  → 选择采集工具类型（form/questionnaire/excel）
  → CollectionDesigner 加载对应的 Designer 组件
  → 设计完成后保存 CollectionInstrument（含 model 字段）
  → 发布工具（status → 'published'）

用户（采集员）打开已发布的采集工具
  → 根据 instrumentType 加载对应的 Renderer 组件
  → Renderer 解析 model 字段渲染采集页面
  → 用户填写/提交
  → 数据存储为 CollectedData（统一格式）
```

### 6.2 数据集发布 → 可视化消费

```
管理员打开数据集发布页
  → 选择数据源（导入记录/采集数据）
  → 配置列属性并关联维度/度量
  → 预览 → 发布（生成 DataSet + 初始版本）

用户打开可视化页面
  → 选择已发布的数据集
  → 选择展示方式（表格/图表/地图/大屏）
  → 通过 DataSetQuery API 获取数据
  → 传入展示组件渲染
```

### 6.3 注册表初始化流程

```
应用初始化时调用 registerBuiltInCollectionTypes():
  collectionTypeManager.register(CollectionTypePlugin):
    1. 'form'           → x-data-spreadsheet Designer/Renderer
    2. 'questionnaire'  → SurveyJS Designer/Renderer
    3. 'excel'          → Excel Template Designer/Renderer

  adapterRegistry (后续 Phase):
    1. 注册内置 string-to-number 转换器
    2. 注册内置 date-format 转换器
    3. 注册内置 json-to-csv 转换器
```

---

## 7. 开发规范

### 7.1 代码规范

遵循项目现有约定（AGENTS.md / document 页面）：

- **语言**：源码英文，注释中文
- **缩进**：Tab
- **引号**：单引号
- **Svelte 模式**：强制 Runes 模式，不使用 `$:` / `export let` / `<slot>`
- **Props**：使用 `$props()`
- **状态**：使用 `$state()`，计算值优先用 `$derived()` 而非 `$effect()`
- **事件**：属性式事件处理器，如 `onclick={() => ...}`
- **插槽**：使用 `{#snippet ...}` + `{@render ...}`

### 7.2 目录规范

- `src/lib/app-types/` — 纯类型定义，不含逻辑
- `src/lib/app-services/` — 服务层（API 调用），按模块子目录
- `src/lib/collection/` — 采集工具核心逻辑（注册表、类型定义）
- `src/lib/adapters/` — 适配器核心逻辑（注册表、内置转换器）
- `src/lib/page-components/` — 页面级可复用组件
- `src/routes/(pages)/` — 路由页面文件，保持简洁（主要逻辑放在 page-components）
- `src/routes/api/` — Mock API 服务端路由

### 7.3 模块间依赖规则

```
app-types  ← 所有模块依赖（纯类型）
   ↓
collection / adapters  ← 依赖 app-types，不含 UI
   ↓
app-services  ← 依赖 app-types，调用 API
   ↓
page-components  ← 依赖所有下层
   ↓
routes（页面）  ← 组合 page-components
```

- 严禁 page-components 之间循环依赖
- 服务层只依赖 app-types，不依赖 page-components
- 核心逻辑层（collection/adapters）保持 UI 无关

### 7.4 Mock API 开发规范

```typescript
// 模板：src/routes/api/{module}/[action]/+server.ts
export const prerender = false;

const store: Record<string, unknown>[] = []; // 内存存储

export const POST: RequestHandler = async ({ request, params }) => {
  const body = await request.json();
  switch (params.action) {
    case 'findByPager':
      return json({
        total: store.length,
        records: store.slice(...)
      });
    case 'save':
      // ...
    default:
      error(404, 'Unknown action');
  }
};
```

### 7.5 Git 提交规范

- 每个 Phase 完成后提交一次
- 提交信息格式：`feat(data-production): 实现维度/度量 CRUD`
- 提交前运行 `npm run check && npm run lint`

---

## 8. 开发阶段与依赖关系

### 阶段依赖图

```
Phase 1 (基础框架 + 元数据管理)
    |
    v
Phase 2 (采集工具注册表 + 表单设计器)
    |
    v
Phase 3 (数据导入 + 扩展采集类型)
    |
    v
Phase 4 (数据管理)
    |
    v
Phase 5 (数据集)
    |
    +--------+
    |        |
    v        v
Phase 6    Phase 7 前半
(数据模型)  (图表/地图)
    |        |
    v        |
Phase 7     |
(适配器)    |
    |        |
    +--------+
         |
         v
    Phase 7 后半 (大屏设计器)
```

### 关键里程碑

| 里程碑           | Phase | 可验证                            |
| ---------------- | ----- | --------------------------------- |
| 菜单导航可用     | 1     | 浏览各模块空页面                  |
| 元数据 CRUD 完整 | 1     | 维度/度量/目录增删改查            |
| 表单设计器可用   | 2     | 拖拽字段、编辑属性、保存表单      |
| 数据采集可用     | 2     | 发布表单 → 采集员填写 → 数据入库  |
| 文件导入可用     | 3     | 上传 Excel → 预览 → 列映射 → 导入 |
| 数据状态管理可用 | 4     | 状态流转 + 批量操作               |
| 数据集发布可用   | 5     | 选择源 → 配置 → 发布 → 查询       |
| 数据模型可用     | 6     | 字段映射 + 计算字段 + 模板        |
| 适配器可用       | 6     | 内置转换 + 自定义规则 + 测试      |
| 图表/地图可用    | 7     | 数据集选字段 → 渲染图表/地图      |
| 大屏设计器可用   | 7     | 拖拽组件 → 配置 → 全屏预览        |

---

## 9. 现有组件需要增强的部分

| 现有组件    | 增强点                            | 原因                             |
| ----------- | --------------------------------- | -------------------------------- |
| DataDialog  | 支持自定义宽度（`maxWidth` prop） | 表单设计器预览需要大对话框       |
| DataTable   | 支持行拖拽排序                    | 表单设计器字段排序、模型字段映射 |
| DataForm    | 支持分步/向导模式                 | 数据导入分步流程                 |
| HTTP 客户端 | 支持 FormData 上传（multipart）   | 文件导入需要文件上传             |
