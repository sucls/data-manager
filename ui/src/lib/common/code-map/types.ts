/**
 * 代码集（码表）相关类型定义
 */

/** 代码集条目：code 为码值，text 为显示文本 */
export interface CodeMapItem {
	id: string | number;
	/** 代码值 */
	code: string;
	/** 显示文本 */
	text: string;
	/** 排序号 */
	num?: number;
	/** 父节点 ID */
	pid?: string | number | null;
	/** 扩展字段 */
	[key: string]: unknown;
}

/** 代码集分组/分类 */
export interface CodeMap {
	id?: string | number;
	/** 代码集编码 */
	code?: string;
	/** 代码集名称 */
	name?: string;
	/** 代码集文本 */
	text?: string;
	/** 扩展字段 */
	[key: string]: unknown;
}
