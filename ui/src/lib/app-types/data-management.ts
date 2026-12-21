/**
 * ============================================================
 * 数据管理 — 类型定义 & API 契约
 *
 * 采集/导入后的数据加工整理，包括：
 *   1. 数据列表展示与状态流转
 *   2. 数据清洗（规则 + 作业）
 *   3. 数据归档
 * ============================================================
 */
import type { PageResponse, DataStatus } from '$lib/types/common';
import { DataStatusLabels, DataStatusColors } from '$lib/types/common';

/* ===================================================================
 * 1. 数据列表 & 状态流转
 * =================================================================== */

/** 数据状态定义（含流转信息） */
export interface DataStatusDef {
	code: string;
	label: string;
	/** 可转换到的下一状态列表 */
	nextStatus: string[];
	color: string;
}

/**
 * 预定义数据状态流转图
 * 状态流转规则: draft → reviewing → approved → published → archived
 */
export const DATA_STATUS_FLOW: DataStatusDef[] = [
	{
		code: 'draft',
		label: DataStatusLabels.draft,
		nextStatus: ['reviewing'],
		color: DataStatusColors.draft
	},
	{
		code: 'reviewing',
		label: DataStatusLabels.reviewing,
		nextStatus: ['approved', 'draft'],
		color: DataStatusColors.reviewing
	},
	{
		code: 'approved',
		label: DataStatusLabels.approved,
		nextStatus: ['published', 'draft'],
		color: DataStatusColors.approved
	},
	{
		code: 'published',
		label: DataStatusLabels.published,
		nextStatus: ['archived'],
		color: DataStatusColors.published
	},
	{
		code: 'archived',
		label: DataStatusLabels.archived,
		nextStatus: [],
		color: DataStatusColors.archived
	}
];

/** 采集数据行 */
export interface CollectedData {
	id: string;
	/** 来源采集工具ID */
	instrumentId: string;
	/** 来源采集工具名称 */
	instrumentName?: string;
	/** 字段值（字段ID → 值） */
	values: Record<string, unknown>;
	status: DataStatus;
	submittedBy: string;
	submittedAt: string;
	reviewedBy?: string;
	reviewedAt?: string;
	tags?: string[];
	updatedAt?: string;
}

/** 数据查询参数 */
export interface DataQuery {
	instrumentId?: string;
	status?: DataStatus;
	submittedBy?: string;
	dateRange?: { start: string; end: string };
	tag?: string;
}

/** 数据批量操作请求 */
export interface DataBatchRequest {
	ids: string[];
	action: 'approve' | 'publish' | 'archive' | 'delete' | 'reject';
	reason?: string;
}

/* ===================================================================
 * 2. 数据清洗
 * =================================================================== */

export type CleaningRuleType =
	| 'dedup' /* 去重 */
	| 'trim' /* 去除空格 */
	| 'format' /* 格式统一 */
	| 'convert' /* 类型转换 */
	| 'validate' /* 数据校验 */
	| 'replace' /* 值替换 */
	| 'fill'; /* 空值填充 */

/** 清洗规则 */
export interface CleaningRule {
	id: string;
	name: string;
	type: CleaningRuleType;
	/** 作用字段 */
	field: string;
	/** 类型特定的配置 */
	config: CleaningRuleConfig;
	enabled: boolean;
	description?: string;
	createdAt: string;
}

/** 清洗规则配置（按类型区分） */
export type CleaningRuleConfig =
	| DedupRuleConfig
	| TrimRuleConfig
	| FormatRuleConfig
	| ConvertRuleConfig
	| ReplaceRuleConfig
	| FillRuleConfig;

export interface DedupRuleConfig {
	type: 'dedup';
	/** 按哪些字段判断重复 */
	fields: string[];
	/** 重复时保留策略：first/last/min/max */
	keepStrategy: 'first' | 'last' | 'min' | 'max';
	/** 保留策略的排序字段 */
	orderField?: string;
}

export interface TrimRuleConfig {
	type: 'trim';
	fields: string[];
	/** trim/trimStart/trimEnd */
	mode: 'trim' | 'trimStart' | 'trimEnd';
}

export interface FormatRuleConfig {
	type: 'format';
	field: string;
	/** 目标格式 */
	targetFormat: string;
	/** 源格式（为空则自动检测） */
	sourceFormat?: string;
}

export interface ConvertRuleConfig {
	type: 'convert';
	field: string;
	targetType: 'string' | 'number' | 'date' | 'boolean';
	/** 转换失败时的默认值 */
	defaultValue?: unknown;
}

export interface ReplaceRuleConfig {
	type: 'replace';
	field: string;
	/** 替换映射表：{ 原值: 新值 } */
	mapping: Record<string, string>;
	/** 未匹配到的值处理：keep/remove/default */
	unmatchedAction: 'keep' | 'remove' | 'default';
	defaultValue?: string;
}

export interface FillRuleConfig {
	type: 'fill';
	field: string;
	/** 填充值 */
	fillValue: unknown;
	/** 填充条件 */
	condition: 'isNull' | 'isEmpty' | 'isZero';
}

/** 清洗作业 */
export interface CleaningJob {
	id: string;
	name: string;
	ruleIds: string[];
	datasetId?: string;
	/** 作业执行状态 */
	status: 'pending' | 'running' | 'completed' | 'failed';
	affectedRows: number;
	errorRows?: number;
	errorMessage?: string;
	createdAt: string;
	startedAt?: string;
	completedAt?: string;
}

/** 清洗作业创建请求 */
export interface CleaningJobCreateRequest {
	name: string;
	ruleIds: string[];
	datasetId?: string;
	/** 数据过滤条件 */
	dataFilter?: { status?: DataStatus; dateRange?: { start: string; end: string } };
}

/** 清洗作业执行结果 */
export interface CleaningJobResult {
	jobId: string;
	status: CleaningJob['status'];
	totalRows: number;
	affectedRows: number;
	errorRows: number;
	/** 变更前后的数据示例 */
	samples?: { before: Record<string, unknown>; after: Record<string, unknown> }[];
}

/* ===================================================================
 * 3. 数据归档
 * =================================================================== */

/** 归档策略 */
export interface ArchivePolicy {
	id: string;
	name: string;
	/** 归档条件 */
	condition: {
		/** 数据状态为已发布的 */
		status: 'published';
		/** 发布时间超过多少天 */
		publishedDays: number;
	};
	/** 自动执行 cron 表达式 */
	schedule?: string;
	enabled: boolean;
}

/** 数据管理分页响应 */
export type DataPageResponse = PageResponse<CollectedData>;
