/**
 * ============================================================
 * 数据生产 — 类型定义 & API 契约
 *
 * 数据生产是数据的源头，包含三个子领域：
 *   1. 元数据管理（维度/度量/目录）
 *   2. 采集工具设计（表单/问卷/Excel模板）
 *   3. 数据导入（Excel/CSV/JSON）
 * ============================================================
 */
import type { PageResponse } from '$lib/types/common';

/* ===================================================================
 * 1. 元数据管理
 * =================================================================== */

// ---------- 维度 ----------

export type DimensionDataType = 'string' | 'number' | 'date' | 'boolean';
export type DimensionStatus = 'active' | 'inactive';

/** 维度 */
export interface Dimension {
	id: string;
	name: string;
	code: string;
	description: string;
	dataType: DimensionDataType;
	catalogId?: string;
	sortOrder: number;
	status: DimensionStatus;
	createdAt: string;
	updatedAt?: string;
}

/**
 * 维度项 —— 维度的树形子节点
 * 维度由维度项构成，支持多级树结构。
 * 如维度"企业规模"包含子项"大型/中型/小型/微型"，
 * 其中"大型"下又可细分"大型国企/大型私企"。
 */
export interface DimensionItem {
	id: string;
	dimensionId: string;
	name: string;
	code: string;
	description?: string;
	parentId?: string;
	sortOrder: number;
	status: 'active' | 'inactive';
	createdAt: string;
	children?: DimensionItem[];
}

export interface DimensionItemSaveRequest {
	id?: string;
	dimensionId: string;
	name: string;
	code: string;
	description?: string;
	parentId?: string;
	sortOrder: number;
	status: 'active' | 'inactive';
}

/** 创建/更新维度请求 */
export interface DimensionSaveRequest {
	id?: string;
	name: string;
	code: string;
	description?: string;
	dataType: DimensionDataType;
	catalogId?: string;
	enumValues?: string[];
	sortOrder: number;
	status: DimensionStatus;
}

/** 维度查询参数 */
export interface DimensionQuery {
	name?: string;
	code?: string;
	dataType?: DimensionDataType;
	status?: DimensionStatus;
	catalogId?: string;
}

/** 维度分页响应 */
export type DimensionPageResponse = PageResponse<Dimension>;

// ---------- 度量 ----------

export type MeasureDataType = 'integer' | 'decimal' | 'percentage' | 'currency';
export type AggregationMethod = 'sum' | 'avg' | 'count' | 'max' | 'min' | 'none';

/** 度量 */
export interface Measure {
	id: string;
	name: string;
	code: string;
	description: string;
	dataType: MeasureDataType;
	unit?: string;
	aggregationMethod: AggregationMethod;
	decimalPlaces: number;
	catalogId?: string;
	sortOrder: number;
	status: 'active' | 'inactive';
	createdAt: string;
	updatedAt?: string;
}

/** 创建/更新度量请求 */
export interface MeasureSaveRequest {
	id?: string;
	name: string;
	code: string;
	description?: string;
	dataType: MeasureDataType;
	unit?: string;
	aggregationMethod: AggregationMethod;
	decimalPlaces: number;
	catalogId?: string;
	sortOrder: number;
	status: 'active' | 'inactive';
}

/** 度量查询参数 */
export interface MeasureQuery {
	name?: string;
	code?: string;
	dataType?: MeasureDataType;
	status?: 'active' | 'inactive';
}

// ---------- 目录 ----------

/** 目录（多级树形分类） */
export interface Catalog {
	id: string;
	name: string;
	code: string;
	parentId?: string;
	sortOrder: number;
	description?: string;
	/** 子目录列表（树形查询时使用） */
	children?: Catalog[];
}

/** 创建/更新目录请求 */
export interface CatalogSaveRequest {
	id?: string;
	name: string;
	code: string;
	parentId?: string;
	sortOrder: number;
	description?: string;
}

/* ===================================================================
 * 2. 采集工具
 * =================================================================== */

// ---------- 采集工具 ----------

/**
 * 采集工具状态
 * draft: 设计中  published: 已发布  closed: 已关闭
 */
export type InstrumentStatus = 'draft' | 'published' | 'closed';

/**
 * 采集工具定义（业务实体）
 * 存储用户创建的具体采集工具，关联到采集类型插件
 */
export interface CollectionInstrument {
	id: string;
	title: string;
	description: string;
	/** 引用 CollectionTypePlugin.type */
	instrumentType: string;
	/** 类型特定的模型定义（JSON Schema 格式） */
	model: unknown;
	/** 关联的维度ID列表 */
	dimensions: string[];
	/** 关联的度量ID列表 */
	measures: string[];
	status: InstrumentStatus;
	responseCount: number;
	version: number;
	createdAt: string;
	updatedAt: string;
}

/** 创建/更新采集工具请求 */
export interface InstrumentSaveRequest {
	id?: string;
	title: string;
	description: string;
	instrumentType: string;
	model: unknown;
	dimensions: string[];
	measures: string[];
	status: InstrumentStatus;
}

/** 采集工具发布请求 */
export interface InstrumentPublishRequest {
	id: string;
	createVersion?: boolean;
	changelog?: string;
}

// ---------- 表单字段（表单类型采集工具的模型元素） ----------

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

export interface FieldValidation {
	min?: number;
	max?: number;
	minLength?: number;
	maxLength?: number;
	pattern?: string;
	/** 自定义验证消息 */
	message?: string;
}

export interface FieldOption {
	label: string;
	value: string;
}

export type FieldWidth = 'full' | 'half' | 'third';

/** 表单字段定义 */
export interface FormField {
	id: string;
	type: FormFieldType;
	label: string;
	required: boolean;
	placeholder?: string;
	defaultValue?: unknown;
	options?: FieldOption[];
	validation?: FieldValidation;
	/** 关联的维度/度量 */
	dimensionId?: string;
	measureId?: string;
	sortOrder: number;
	layout?: { width: FieldWidth };
}

// ---------- 采集数据提交 ----------

/** 采集数据提交请求 */
export interface CollectionSubmitRequest {
	instrumentId: string;
	values: Record<string, unknown>;
	/** 提交人标识（匿名提交时可为空） */
	submittedBy?: string;
}

/** 采集数据提交响应 */
export interface CollectionSubmitResponse {
	success: boolean;
	id: string;
	submittedAt: string;
}

/* ===================================================================
 * 3. 数据导入
 * =================================================================== */

export type FileType = 'excel' | 'csv' | 'json';
export type ImportStatus = 'pending' | 'parsing' | 'preview' | 'confirmed' | 'imported' | 'failed';

/** 导入记录 */
export interface ImportRecord {
	id: string;
	fileName: string;
	fileType: FileType;
	fileSize: number;
	rowCount: number;
	columns: ImportColumn[];
	status: ImportStatus;
	createdAt: string;
	createdBy: string;
	errorMessage?: string;
}

/** 导入文件列定义 */
export interface ImportColumn {
	key: string;
	name: string;
	type: 'string' | 'number' | 'date' | 'boolean';
	sampleValues: unknown[];
	/** 映射到的维度/度量字段 */
	mappedField?: string;
}

/** 文件上传请求 */
export interface FileUploadRequest {
	file: File;
	fileType: FileType;
}

/** 列映射确认请求 */
export interface ColumnMappingConfirmRequest {
	importId: string;
	mappings: { columnKey: string; mappedField: string }[];
}
