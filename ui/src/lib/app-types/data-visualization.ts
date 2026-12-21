/**
 * ============================================================
 * 数据可视化 — 类型定义 & API 契约
 *
 * 数据可视化的多形态展示，包括：
 *   1. 数据表格（基于 DataTable 组件）
 *   2. 数据图表（基于 layerchart/echarts）
 *   3. 数据地图（基于 svelte-maplibre）
 *   4. 大屏设计器（DashboardBuilder + 组件体系）
 * ============================================================
 */
import type { PageResponse, FilterCondition } from '$lib/types/common';

/* ===================================================================
 * 1. 通用可视化类型
 * =================================================================== */

export type VizType = 'table' | 'chart' | 'map' | 'metric' | 'text' | 'image';

/** 可视化组件的数据源配置 */
export interface VizDataSource {
	/** 数据集ID */
	datasetId: string;
	/** 数据模型ID（可选，使用数据模型转换后输出） */
	modelId?: string;
	/** 数据过滤 */
	filters?: FilterCondition[];
}

/* ===================================================================
 * 2. 大屏定义
 * =================================================================== */

export type DashboardStatus = 'draft' | 'published';

/** 大屏 */
export interface Dashboard {
	id: string;
	name: string;
	description: string;
	/** 画布宽度 */
	width: number;
	/** 画布高度 */
	height: number;
	widgets: DashboardWidget[];
	/** 背景色/背景图 */
	background?: string;
	status: DashboardStatus;
	createdAt: string;
	updatedAt?: string;
	createdBy?: string;
}

/** 创建/更新大屏请求 */
export interface DashboardSaveRequest {
	id?: string;
	name: string;
	description?: string;
	width?: number;
	height?: number;
	widgets: Omit<DashboardWidget, 'id'>[];
	background?: string;
	status?: DashboardStatus;
}

/** 大屏分页响应 */
export type DashboardPageResponse = PageResponse<Dashboard>;

/* ===================================================================
 * 3. 大屏组件 (Widget)
 * =================================================================== */

/** 大屏组件（Widget） */
export interface DashboardWidget {
	id: string;
	type: VizType;
	title: string;
	/** 组件在画布上的位置和大小 */
	x: number;
	y: number;
	width: number;
	height: number;
	dataSource?: VizDataSource;
	config: WidgetConfig;
}

/** 组件配置（按类型区分） */
export type WidgetConfig =
	| TableWidgetConfig
	| ChartWidgetConfig
	| MapWidgetConfig
	| MetricWidgetConfig
	| TextWidgetConfig
	| ImageWidgetConfig;

/* ---------- 数据表格组件 ---------- */

export interface TableWidgetConfig {
	type: 'table';
	columns: { field: string; label: string; width?: number; align?: 'left' | 'center' | 'right' }[];
	pageSize: number;
	sortable: boolean;
	stripe?: boolean;
	bordered?: boolean;
}

/* ---------- 图表组件 ---------- */

export type ChartType = 'bar' | 'line' | 'pie' | 'scatter' | 'area' | 'radar' | 'funnel';

/** 图表系列配置 */
export interface ChartSeriesConfig {
	/** 数据字段 */
	field: string;
	/** 系列名 */
	name: string;
	color?: string;
	/** 图表类型（仅组合图时使用） */
	type?: ChartType;
	/** Y轴索引（多轴图表） */
	yAxisIndex?: number;
}

export interface ChartWidgetConfig {
	type: 'chart';
	chartType: ChartType;
	/** X轴字段（分类轴） */
	xField: string;
	/** Y轴字段列表（值轴，支持多系列） */
	yFields: ChartSeriesConfig[];
	/** 分组/颜色字段 */
	groupField?: string;
	/** 图例位置 */
	legendPosition?: 'top' | 'bottom' | 'left' | 'right' | 'none';
	/** 是否显示数据标签 */
	showLabel?: boolean;
	/** 是否平滑（折线/面积图） */
	smooth?: boolean;
	/** ECharts 高级配置覆盖 */
	echartsOption?: Record<string, unknown>;
}

/* ---------- 地图组件 ---------- */

export type MapType = 'scatter' | 'heatmap' | 'choropleth' | 'flow';

export interface MapWidgetConfig {
	type: 'map';
	mapType: MapType;
	/** 经度字段 */
	longitudeField: string;
	/** 纬度字段 */
	latitudeField: string;
	/** 地理区域字段（区域着色图使用） */
	geoField?: string;
	/** 值字段 */
	valueField?: string;
	/** 初始缩放级别 */
	zoomLevel?: number;
	/** 初始中心点 */
	center?: [number, number];
	/** 瓦片样式 */
	tileStyle?: string;
}

/* ---------- 指标卡组件 ---------- */

export interface MetricWidgetConfig {
	type: 'metric';
	valueField: string;
	label: string;
	prefix?: string;
	suffix?: string;
	decimalPlaces?: number;
	/** 比较值（展示同比/环比） */
	comparison?: { field: string; label: string };
	/** 趋势方向 */
	trend?: 'up' | 'down' | 'flat';
	/** 指标卡尺寸：small/normal/large */
	size?: 'small' | 'normal' | 'large';
}

/* ---------- 文本组件 ---------- */

export interface TextWidgetConfig {
	type: 'text';
	content: string;
	/** 文本格式：markdown / html / plain */
	format?: 'markdown' | 'html' | 'plain';
	fontSize?: number;
	fontColor?: string;
	align?: 'left' | 'center' | 'right';
}

/* ---------- 图片组件 ---------- */

export interface ImageWidgetConfig {
	type: 'image';
	src: string;
	alt?: string;
	/** 填充模式 */
	fit?: 'contain' | 'cover' | 'fill';
}
