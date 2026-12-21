/**
 * ============================================================
 * 数据适配器 — 类型定义 & API 契约
 *
 * 数据适配器实现不同类型/格式数据间的转换。
 * 采用注册表模式，支持内置转换器和自定义转换器。
 * ============================================================
 */
import type { PageResponse } from '$lib/types/common';

/* ===================================================================
 * 1. 适配器定义
 * =================================================================== */

export type AdapterType = 'type-converter' | 'format-converter' | 'protocol-adapter';
export type AdapterDirection = 'inbound' | 'outbound' | 'both';
export type AdapterStatus = 'active' | 'inactive';

/** 数据适配器 */
export interface DataAdapter {
	id: string;
	name: string;
	code: string;
	description: string;
	type: AdapterType;
	/** 源数据类型/格式 */
	sourceType: string;
	/** 目标数据类型/格式 */
	targetType: string;
	/** 转换脚本（可选） */
	script?: string;
	/** 字段映射规则 */
	rules: ConversionRule[];
	direction: AdapterDirection;
	status: AdapterStatus;
	createdAt: string;
	updatedAt?: string;
}

/** 创建/更新适配器请求 */
export interface AdapterSaveRequest {
	id?: string;
	name: string;
	code: string;
	description?: string;
	type: AdapterType;
	sourceType: string;
	targetType: string;
	script?: string;
	rules: Omit<ConversionRule, 'id'>[];
	direction: AdapterDirection;
	status: AdapterStatus;
}

/* ===================================================================
 * 2. 转换规则
 * =================================================================== */

/** 字段转换规则 */
export interface ConversionRule {
	id: string;
	/** 源字段 */
	sourceField: string;
	/** 目标字段 */
	targetField: string;
	/** 转换后的默认值 */
	defaultValue?: unknown;
	/** 值映射（原值 → 目标值） */
	mapping?: Record<string, string>;
	/** 简单转换表达式 */
	transform?: string;
	/** 排序号 */
	sortOrder?: number;
}

/* ===================================================================
 * 3. 适配器执行
 * =================================================================== */

/** 适配器执行请求 */
export interface AdapterExecuteRequest {
	adapterId: string;
	/** 输入数据 */
	data: Record<string, unknown>[];
	options?: {
		/** 遇到错误时继续执行 */
		skipOnError?: boolean;
		/** 仅验证，不实际执行 */
		dryRun?: boolean;
	};
}

/** 适配器执行结果 */
export interface AdapterExecuteResult {
	success: boolean;
	data: Record<string, unknown>[];
	errors?: { row: number; field: string; message: string }[];
	metrics: {
		inputRows: number;
		outputRows: number;
		durationMs: number;
		skippedRows?: number;
	};
}

/** 适配器测试请求（用样本数据测试） */
export interface AdapterTestRequest {
	adapterId: string;
	sampleData: Record<string, unknown>[];
}

/* ===================================================================
 * 4. 内置适配器注册表
 * =================================================================== */

/** 内置适配器定义 */
export interface BuiltInAdapter {
	code: string;
	name: string;
	type: AdapterType;
	sourceType: string;
	targetType: string;
	description: string;
}

/** 内置适配器清单 */
export const BUILT_IN_ADAPTERS: BuiltInAdapter[] = [
	{
		code: 'str-to-num',
		name: '字符串→数字',
		type: 'type-converter',
		sourceType: 'string',
		targetType: 'number',
		description: '将字符串字段转换为数字字段'
	},
	{
		code: 'num-to-str',
		name: '数字→字符串',
		type: 'type-converter',
		sourceType: 'number',
		targetType: 'string',
		description: '将数字字段转换为字符串字段'
	},
	{
		code: 'date-format',
		name: '日期格式化',
		type: 'type-converter',
		sourceType: 'date',
		targetType: 'date',
		description: '日期格式统一转换'
	},
	{
		code: 'json-to-csv',
		name: 'JSON→CSV',
		type: 'format-converter',
		sourceType: 'json',
		targetType: 'csv',
		description: 'JSON 数据转 CSV 格式'
	},
	{
		code: 'csv-to-json',
		name: 'CSV→JSON',
		type: 'format-converter',
		sourceType: 'csv',
		targetType: 'json',
		description: 'CSV 数据转 JSON 格式'
	}
];

/** 适配器分页响应 */
export type AdapterPageResponse = PageResponse<DataAdapter>;
