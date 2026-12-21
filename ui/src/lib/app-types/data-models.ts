/**
 * ============================================================
 * 数据模型 — 类型定义 & API 契约
 *
 * 数据模型定义从数据集到展示层的字段转换。
 * 基于已有数据集，通过字段映射和计算字段生成新的数据视图。
 * ============================================================
 */
import type { PageResponse } from '$lib/types/common';
import type { AggregationMethod } from './data-production';
import type { DataSetColumn } from './data-sets';

/* ===================================================================
 * 1. 数据模型
 * =================================================================== */

export type ModelStatus = 'draft' | 'active';

/** 数据模型 */
export interface DataModel {
	id: string;
	name: string;
	code: string;
	description: string;
	/** 来源数据集ID */
	datasetId: string;
	/** 来源数据集名称（冗余字段，方便展示） */
	datasetName?: string;
	mappings: ModelMapping[];
	computedFields: ComputedField[];
	status: ModelStatus;
	createdAt: string;
	updatedAt?: string;
	createdBy?: string;
}

/** 创建/更新数据模型请求 */
export interface DataModelSaveRequest {
	id?: string;
	name: string;
	code: string;
	description?: string;
	datasetId: string;
	mappings: Omit<ModelMapping, 'id'>[];
	computedFields: Omit<ComputedField, 'id'>[];
	status?: ModelStatus;
}

/* ===================================================================
 * 2. 字段映射
 * =================================================================== */

/** 字段映射：数据集字段 → 模型字段 */
export interface ModelMapping {
	id: string;
	/** 模型字段名称 */
	modelField: string;
	/** 模型显示标签 */
	modelLabel: string;
	/** 源数据集字段 */
	datasetField: string;
	/** 输出数据类型 */
	dataType: 'string' | 'number' | 'date' | 'boolean';
	/** 简单转换表达式 */
	transformExpr?: string;
	/** 聚合方式（度量字段使用） */
	aggregation?: AggregationMethod;
	/** 排序号 */
	sortOrder?: number;
}

/* ===================================================================
 * 3. 计算字段
 * =================================================================== */

// 支持的计算函数
export type ComputeFunction =
	| 'add'
	| 'subtract'
	| 'multiply'
	| 'divide' /* 算术 */
	| 'concat' /* 拼接 */
	| 'year'
	| 'month'
	| 'day'
	| 'quarter' /* 日期 */
	| 'substring'
	| 'replace'
	| 'upper'
	| 'lower' /* 文本 */
	| 'case' /* 条件 */
	| 'ifNull'
	| 'coalesce'; /* 空值 */

/** 计算字段 */
export interface ComputedField {
	id: string;
	name: string;
	label: string;
	/** 计算表达式 */
	expression: string;
	/** 返回值类型 */
	dataType: 'string' | 'number' | 'date' | 'boolean';
	/** 表达式说明 */
	description?: string;
}

/* ===================================================================
 * 4. 模型模板
 * =================================================================== */

/** 模型模板分类 */
export type ModelTemplateCategory =
	| 'summary' /* 汇总统计 */
	| 'time-series' /* 时间序列 */
	| 'comparison' /* 对比分析 */
	| 'ranking' /* 排名 */
	| 'proportion' /* 占比 */
	| 'custom'; /* 自定义 */

/** 模型模板 */
export interface ModelTemplate {
	id: string;
	name: string;
	description: string;
	category: ModelTemplateCategory;
	/** 模板需要的源数据集列定义（用于匹配） */
	requiredColumns?: { type: 'dimension' | 'measure'; count: number }[];
	mappings: Omit<ModelMapping, 'id'>[];
	computedFields: Omit<ComputedField, 'id'>[];
}

/** 应用模板请求 */
export interface ApplyTemplateRequest {
	templateId: string;
	datasetId: string;
	/** 字段映射：模板字段 → 数据集实际字段 */
	fieldMapping: Record<string, string>;
	modelName: string;
	modelCode: string;
}

/* ===================================================================
 * 5. 模型数据查询
 * =================================================================== */

/** 模型数据查询请求 */
export interface ModelDataQuery {
	modelId: string;
	filters?: { field: string; operator: string; value: unknown }[];
	sort?: { field: string; direction: 'asc' | 'desc' }[];
	pager: { pageIndex: number; pageSize: number };
}

/** 模型数据查询响应 */
export interface ModelDataResponse {
	total: number;
	records: Record<string, unknown>[];
	/** 返回的列定义（含模型映射后的列名） */
	columns: { field: string; label: string; dataType: string }[];
}

/** 数据模型分页响应 */
export type DataModelPageResponse = PageResponse<DataModel>;
