/**
 * ============================================================
 * 数据集 — 类型定义 & API 契约
 *
 * 数据集是数据资产化的核心，将加工后的数据发布为标准数据集，
 * 供可视化和建模使用。支持版本管理。
 * ============================================================
 */
import type { PageResponse, FilterCondition } from '$lib/types/common';

/* ===================================================================
 * 1. 数据集定义
 * =================================================================== */

export type DataSetSourceType = 'import' | 'collection' | 'api';
export type DataSetStatus = 'draft' | 'published' | 'deprecated';

export type ColumnDataType = 'string' | 'number' | 'date' | 'boolean';
export type ColumnSemanticType = 'dimension' | 'measure';

/** 数据集列定义 */
export interface DataSetColumn {
	key: string;
	name: string;
	type: ColumnDataType;
	/** 语义类型：维度/度量 */
	semanticType?: ColumnSemanticType;
	/** 引用的维度/度量ID */
	refId?: string;
	description?: string;
	/** 默认排序 */
	sortOrder?: number;
}

/** 数据集 */
export interface DataSet {
	id: string;
	name: string;
	code: string;
	description: string;
	sourceType: DataSetSourceType;
	/** 来源ID（导入记录ID/采集工具ID） */
	sourceId?: string;
	columns: DataSetColumn[];
	rowCount: number;
	version: number;
	status: DataSetStatus;
	tags: string[];
	createdAt: string;
	publishedAt?: string;
	updatedAt?: string;
}

/** 创建数据集请求 */
export interface DataSetCreateRequest {
	name: string;
	code: string;
	description?: string;
	sourceType: DataSetSourceType;
	sourceId: string;
	columns: Omit<DataSetColumn, 'key'>[];
}

/** 数据集查询参数 */
export interface DataSetQuery {
	name?: string;
	code?: string;
	status?: DataSetStatus;
	sourceType?: DataSetSourceType;
	tag?: string;
}

/* ===================================================================
 * 2. 数据集版本
 * =================================================================== */

/** 数据集版本 */
export interface DataSetVersion {
	id: string;
	datasetId: string;
	version: number;
	/** 当前版本的列定义快照 */
	snapshot: DataSetColumn[];
	rowCount: number;
	changelog: string;
	createdAt: string;
	createdBy: string;
}

/** 数据集发布请求（生成新版本） */
export interface DataSetPublishRequest {
	datasetId: string;
	changelog: string;
	/** 发布前的数据校验规则 */
	validateRules?: { column: string; rule: string; param?: unknown }[];
}

/** 版本回退请求 */
export interface DataSetRollbackRequest {
	datasetId: string;
	targetVersion: number;
}

/* ===================================================================
 * 3. 数据集数据查询
 * =================================================================== */

/** 数据集数据查询请求 */
export interface DataSetDataQuery {
	datasetId: string;
	/** 选择返回的列（为空则返回所有列） */
	fields?: string[];
	filters?: FilterCondition[];
	sort?: { field: string; direction: 'asc' | 'desc' }[];
	pager: { pageIndex: number; pageSize: number };
	/** 聚合配置（可选） */
	aggregation?: {
		groupBy: string[];
		measures: { field: string; method: 'sum' | 'avg' | 'count' | 'max' | 'min' }[];
	};
}

/** 数据集数据查询响应 */
export interface DataSetDataResponse {
	total: number;
	records: Record<string, unknown>[];
	columns: DataSetColumn[];
	pageIndex: number;
	pageSize: number;
}

/** 数据集分页响应 */
export type DataSetPageResponse = PageResponse<DataSet>;
