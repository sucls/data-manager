export type ChartType =
	'line' // 折线图
	|'bar' // 柱状图
	| 'pie' // 饼图
	| 'scatter' // 散点图
	| 'map' // 地理坐标
	| 'radar' // 雷达图
	| 'sunburst' // 旭日图
	| 'funnel' // 漏斗图
	| 'gauge' // 仪表盘
	| 'custom' // 自定义

/**
 * 图表相关
 */
export interface ChartConfigOption {
	/**
	 * 图表类型，控制echarts图表默认option
	 */
	chartType: ChartType | ChartType[];
	/**
	 * 覆盖echarts的配置
	 */
	options?: EChartsOption;
	/**
	 * 扩展配置
	 */
	customOption?: CustomOption;
}

/**
 * 图表扩展配置
 */
export interface CustomOption {
	mapId?: string;
	property?: Record<string, string | boolean | number | Array<string | number>>; // 扩展属性
	rewriteOption?: (options: EChartsOption) => void; // option重写
	rewriteDataset?: (dataset: DatasetOption) => DatasetOption | DatasetOption[]; // dataset重写
}
