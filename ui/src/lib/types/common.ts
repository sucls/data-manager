/**
 * ============================================================
 * 平台通用类型
 * 与业务无关的通用基础设施类型（分页、排序、过滤、CRUD响应等）
 * ============================================================
 */

/* ========== 分页 ========== */

/** 分页参数（向后兼容保留） */
export interface Pager {
	pageIndex: number;
	pageSize: number;
}

/** 分页参数（语义化别名） */
export type PageRequest = Pager;

/** 分页记录响应 */
export interface PagerRecords<T> {
	total: number;
	records: Array<T>;
}

/** 分页响应（含页码信息） */
export interface PageResponse<T> {
	total: number;
	records: T[];
	pageIndex: number;
	pageSize: number;
	totalPages: number;
}

/** 分页+排序查询请求 */
export interface PageQuery<TFilter = Record<string, unknown>> {
	pager: PageRequest;
	filter?: TFilter;
	sort?: SortRequest;
}

/* ========== 排序 ========== */

/** 排序请求 */
export interface SortRequest {
	field: string;
	direction: 'asc' | 'desc';
}

/** 排序 - 泛型约束版（向后兼容） */
export type Order<T> = {
	[K in keyof T]: 'asc' | 'desc';
};

/** 排序 - 属性值版（向后兼容） */
export type Sorted<T> = {
	property: keyof T;
	direction: boolean;
};

/* ========== 过滤条件 ========== */

export type FilterOperator =
	| 'eq'
	| 'ne' /* 等于/不等于 */
	| 'gt'
	| 'gte' /* 大于/大于等于 */
	| 'lt'
	| 'lte' /* 小于/小于等于 */
	| 'in'
	| 'nin' /* 包含于/不包含于 */
	| 'like'
	| 'notLike' /* 模糊匹配 */
	| 'between' /* 范围 */
	| 'isNull'
	| 'isNotNull'; /* 空判断 */

/** 过滤条件 */
export interface FilterCondition {
	field: string;
	operator: FilterOperator;
	value: unknown;
}

/** 查询条件（向后兼容） */
export interface Condition {
	property: string;
	value: unknown;
	operator: string;
}

/** 参数化查询（向后兼容） */
export type Parameter<T> = {
	[K in keyof T as `${K & string}:operator`]?: string;
} & {
	[K in keyof T]?: T[K];
};

/* ========== CRUD 响应 ========== */

/** 保存/更新的标准响应 */
export interface SaveResponse<T = string> {
	success: boolean;
	id: T;
}

/** 删除响应 */
export interface DeleteResponse {
	success: boolean;
	affectedRows: number;
}

/** 批量操作响应 */
export interface BatchResponse {
	success: boolean;
	affectedIds: string[];
	failedIds?: string[];
}

/* ========== 通用枚举 ========== */

/**
 * 数据状态常量
 * 单单词命名，便于后端实体映射
 */
export const DataStatusValues = {
	DRAFT: 'draft', // 草稿
	REVIEWING: 'reviewing', // 审查中
	APPROVED: 'approved', // 已批准
	PUBLISHED: 'published', // 已发布
	ARCHIVED: 'archived' // 已归档
} as const;

export type DataStatus = (typeof DataStatusValues)[keyof typeof DataStatusValues];

/** 数据状态中文描述映射 */
export const DataStatusLabels: Record<DataStatus, string> = {
	draft: '草稿',
	reviewing: '审查中',
	approved: '已批准',
	published: '已发布',
	archived: '已归档'
};

/** 数据状态颜色映射 */
export const DataStatusColors: Record<DataStatus, string> = {
	draft: '#9E9E9E',
	reviewing: '#FF9800',
	approved: '#2196F3',
	published: '#4CAF50',
	archived: '#607D8B'
};

/** 激活状态常量 */
export const ActiveStatusValues = {
	ACTIVE: 'active', // 启用
	INACTIVE: 'inactive' // 停用
} as const;

export type ActiveStatus = (typeof ActiveStatusValues)[keyof typeof ActiveStatusValues];

/** 激活状态中文描述映射 */
export const ActiveStatusLabels: Record<ActiveStatus, string> = {
	active: '启用',
	inactive: '停用'
};

/* ========== 基础实体 ========== */

export interface Item {
	id: string;
	name: string;
	text: string;
}

/* ========== 工具类型 ========== */

export type WithoutChild<T> = Omit<T, 'children'>;
export type WithoutChildren<T> = Omit<T, 'children'>;

export type WithElementRef<T, U = HTMLElement> = T & { ref?: U | null };

export type Optional<T, K extends keyof T> =	Omit<T, K> & Partial<Pick<T, K>>;