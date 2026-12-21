import type { EChartsOption, SeriesOption } from 'echarts';
import type { DatasetOption } from 'echarts/types/dist/shared';
import * as echarts from 'echarts';
import type { DataCube } from '$lib/common/data-struct/datacube/types';
import type { ChartConfigOption } from '$lib/page-components/chart/type';
import { dataCube2Dataset } from '$lib/common/data-struct/datacube/utils';

export function updateOptionValues(option: EChartsOption, customOption?: CustomOption) {
	if (customOption?.property) {
		// 设置echarts option属性值
		for (const key in customOption.property) {
			updateOptionValue(option, key, customOption.property[key]);
		}
	}
	if (customOption?.rewriteOption) {
		customOption?.rewriteOption(option);
	}
}

/**
 * 提取数据集指标，(雷达图)
 * @param option
 */
export const extractIndicatorRecords = (
	option: EChartsOption
): Record<string, string | number>[] => {
	const records: Record<string, string | number>[] = [];
	if (option && option.dataset) {
		if (Array.isArray(option.dataset) && option.dataset.length) {
			const first = option.dataset[0];
			const [dimName, ...indicators] = first?.dimensions || [];
			const firstValue = (first?.source || [])[0] || {};
			if (dimName && indicators.length) {
				for (const name of indicators) {
					records.push({
						name,
						value: isNaN(firstValue[name]) ? firstValue[name] : Number(firstValue[name])
					});
				}
			}
		}
	}
	return records;
};

/**
 * 图表多序列切换
 * @param instance
 * @param options
 */
export const startChartAnimation = (instance, options: EChartsOption) => {
	let currentIndex = 0;
	let currentSeriesIndex = 0;

	let timer;
	const resetSelect = () => {
		// instance.dispatchAction({
		//     type: 'downplay',
		//     seriesIndex: currentSeriesIndex
		// })
		// instance.dispatchAction({
		//     type: 'unselect',
		//     seriesIndex: currentSeriesIndex
		// })
		instance.dispatchAction({
			type: 'hideTip',
			seriesIndex: currentSeriesIndex
		});
	};
	const selectSector = () => {
		// instance.dispatchAction({
		//     type: 'highlight',
		//     seriesIndex: currentSeriesIndex,
		//     dataIndex: currentIndex,
		// })
		// instance.dispatchAction({
		//     type: 'select',
		//     seriesIndex: currentSeriesIndex,
		//     dataIndex: currentIndex,
		// })
		instance.dispatchAction({
			type: 'showTip',
			seriesIndex: 0,
			dataIndex: currentIndex
		});
	};
	const rotatingAnimation = () => {
		timer && clearInterval(timer);
		if (options.dataset) {
			timer = setInterval(() => {
				const dataset = options.dataset[0];
				if (dataset) {
					// 维度数量
					const dataLen = dataset.source.length ?? 0;
					// 序列数量
					// const seriesLen = options.dimensions?.length - 1

					currentIndex = (currentIndex + 1) % dataLen;

					resetSelect();
					selectSector();
				}
			}, 3000);
		} else {
			//
		}
	};

	rotatingAnimation();

	return () => {
		timer && clearInterval(timer);
		resetSelect();
	};
};

/**
 * dataZoom动画
 * @param instance
 * @param options
 * @param updateChartOption
 */
export const startChartDataZoomAnimation = (instance, options, updateChartOption) => {
	let timer: string | number | NodeJS.Timeout | undefined;
	if (options.dataZoom) {
		const { start, end } = options.dataZoom;
		const step = end - start;
		if (start == 0 && end == 100) {
			//
		} else {
			timer = setInterval(() => {
				const { start, end } = options.dataZoom;
				if (end !== 100) {
					options.dataZoom.start = start + step;
					options.dataZoom.end = Math.min(end + step, 100);
				} else {
					options.dataZoom.start = 0;
					options.dataZoom.end = step;
				}
				updateChartOption && updateChartOption(options);
			}, 5000);
		}
	}
	return () => {
		timer && clearInterval(timer);
	};
};

const multiSeriesChartTypes = ['line', 'bar'];

const supportMultiSeries = (chartType: ChartType[]) => {
	return !chartType.some((type) => !multiSeriesChartTypes.includes(type));
};

const getSingleDataSet = (option: EChartsOption) => {
	if (option) {
		const dataset = option.dataset;
		return Array.isArray(dataset) ? dataset[0] : dataset;
	}
};

function series2MultiSeries(
	chartType: ChartType[],
	dataset: DatasetOption | undefined
): SeriesOption[] {
	const seriesCount = (dataset?.dimensions?.length || 0) - 1;
	if (seriesCount > 0) {
		return [...Array(seriesCount)].map((_, index) => {
			const type = chartType[index % chartType.length];
			const yAxisIndex = Math.min(1, chartType.findIndex((v) => v == type) );
			return { type, yAxisIndex };
		});
	}
	return chartType.map((type) => ({ type }));
}

function loadChartThemeProperty(
	chartType: ChartType,
	option: EChartsOption,
	themeProperties: Record<string, any>
) {
	for (const key in themeProperties) {
		if (key.startsWith(`${chartType}.`)) {
			updateOptionValue(option, key.substring(chartType.length + 1), themeProperties[key]);
		}
	}
}

function buildMapData(option: EChartsOption | undefined) {
	const dataset = getSingleDataSet(option);
	const values: { name: string; value: number }[] = [];
	let text: string = '';
	if (dataset?.dimensions && dataset?.source) {
		const dim = dataset.dimensions[0] as string;
		text = dataset.dimensions[1] as string;
		if (Array.isArray(dataset.source)) {
			dataset.source.forEach((item) => {
				values.push({
					name: item[dim] as string,
					value: isNaN(Number(item[text])) ? '-' : item[text]
				});
			});
		}
	}
	return {
		text, // 指标名称
		values
	};
}

/**
 *
 * @param chartType
 */
export function getDefaultChartOption(
	chartType: ChartType | ChartType[],
	customOption?: CustomOption,
	getDataOption?: () => EChartsOption,
	themeProperties?: Record<string, any>
): EChartsOption {
	const defaultOption = buildEchartsOption();
	const dataOption = getDataOption && getDataOption();

	const type = Array.isArray(chartType) ? chartType[0] : chartType;
	switch (type) {
		case 'line':
			Object.assign(defaultOption, {
				series: [{ type: 'line', smooth: true }]
			});
			break;
		case 'bar': // 柱状图
			Object.assign(defaultOption, {
				series: [
					{
						type: 'bar',
						itemStyle: {
							//柱状图渐变色
							// color: new echarts.graphic.LinearGradient(0, 1, 0, 0, [{ offset: 0, color: "#73bc77" }, { offset: 1, color: "#2a45cd" }])
						}
					}
				]
			});
			break;
		case 'pie': // 饼图
			Object.assign(
				defaultOption,
				{
					legend: { show: false },
					series: [
						{
							type: 'pie',
							center: ['50%', '50%'],
							radius: ['40%', '70%'],
							datasetIndex: 0,
							avoidLabelOverlap: false,
							padAngle: 3,
							itemStyle: {
								borderRadius: 5,
								emphasis: {}
							},
							label: {
								show: true,
								// alignTo: 'edge',
								formatter: '{b} {value|{d}%}',
								// minMargin: 5,
								// edgeDistance: 10,
								// lineHeight: 15,
								// color: 'inherit',
								rich: {
									value: {
										fontSize: 10
										// color: 'auto'
									}
								}
							},
							labelLine: {
								length: 15,
								length2: 5,
								maxSurfaceAngle: 80
								// color: 'inherit'
							}
						}
					]
				},
				{ xAxis: { show: false }, yAxis: { show: false } }
			);
			updateOptionValue(defaultOption, 'legend.orient', 'vertical');
			break;
		case 'scatter':
			// todo
			break;
		case 'map':
			const mapData = buildMapData(dataOption);
			Object.assign(defaultOption, buildMapOption(customOption?.mapId || '000000000000', mapData), {
				xAxis: undefined,
				yAxis: undefined
			});
			break;
		case 'radar':
			dataOption && dataset2RadarOption(getSingleDataSet(dataOption), defaultOption);
			updateOptionValue(defaultOption, 'xAxis.0.axisLine.show', false);
			updateOptionValue(defaultOption, 'tooltip.axisPointer', null); // 必须处理
			break;
		case 'gauge': // 仪表盘
			// eslint-disable-next-line no-case-declarations
			Object.assign(defaultOption, {
				title: {
					text: '标题', // 中间显示的文本
					left: 'center', // 水平居中
					top: 'bottom', // 垂直居中
					textStyle: {
						fontSize: 10 // 字体大小
					}
				},
				xAxis: { axisLine: { show: false } },
				yAxis: { axisLine: { show: false } },
				series: [
					{
						type: 'gauge',
						center: ['50%', '55%'],
						radius: '100%',
						startAngle: 200, // 开始角度
						endAngle: -20, // 结束角度
						// min: -30,
						// max: 30,
						// splitNumber: 10,
						// itemStyle: { //
						//     color
						// },
						// progress: { // 进度
						//     show: true,
						//     width: 8
						// },
						// pointer: { // 指针
						//     show: true,
						//     width: 4,
						// },
						// axisLine: {// 轨道轴
						//     lineStyle: {
						//         width: 7,
						//         color: [ [1, '#37455d'] ],
						//     }
						// },
						// axisTick: { //
						//     show: false,
						//     distance: -20,
						//     splitNumber: 5,
						//     lineStyle: {
						//         width: 2,
						//         color: '#50637d'
						//     }
						// },
						// splitLine: {// 分割线
						//     show: false,
						//     distance: -25,
						//     length: 10,
						//     lineStyle: {
						//         width: 1,
						//         color: '#cfd2d4'
						//     }
						// },
						// axisLabel: { // 刻度标签
						//     show: true,
						//     distance: 28,
						//     color: '#d4d9e1',
						//     fontSize: 8
						// },
						// anchor: { // 指针中间
						//     show: false,
						//     showAbove: true,
						//     size: 10,
						//     itemStyle: {
						//         borderWidth: 10
						//     }
						// },
						// title: {
						//     show: false
						// },
						detail: {
							valueAnimation: true,
							width: '100%',
							// lineHeight: 40,
							borderRadius: 200,
							offsetCenter: [0, '40%'],
							fontSize: 12,
							// fontWeight: 'bolder',
							formatter: '{value}%',
							color: customOption?.fontColor || '#d7d8dc'
							// backgroundColor: '#09244d',
						},
						data: []
					}
				]
			});
			dataOption && dataset2GaugeOption(getSingleDataSet(dataOption), defaultOption);
			break;
	}

	// 设置echarts option属性值
	updateOptionValues(defaultOption, customOption);

	// 多坐标轴
	if (Array.isArray(chartType) && supportMultiSeries(chartType) && dataOption) {
		dataOption.series = series2MultiSeries(chartType, getSingleDataSet(dataOption));
		if( new Set(chartType).size > 1 ){
			defaultOption.yAxis = [defaultOption.yAxis[0], defaultOption.yAxis[0]];
		}
	}

	// 根据主题处理颜色
	// themeProperties && loadChartThemeProperty(type, defaultOption, themeProperties);
	return defaultOption;
}

/**
 * 雷达图不支持数据集，手动处理
 * @param dataset
 * @param option
 */
export function dataset2RadarOption(dataset: DatasetOption | undefined, option: EChartsOption) {
	const [dim, ...indicators] = dataset?.dimensions || []; // 多维度 多指标
	const source = dataset?.source || [];

	const data: { name: string; value: number[] }[] = [];
	let maxValue = 0;
	Array.isArray(source) &&
		source.forEach((row) => {
			data.push({
				name: row[dim],
				value: indicators.map((name) => {
					const value = row[name];
					maxValue = Math.max(value, maxValue || 0);
					return value;
				})
			});
		});

	const indicator = indicators.map((name) => {
		return {
			name: name?.replace(/(.{6})/g, '$1\n'),
			max: Number(maxValue || 100) * 1.2,
			color: '#656972'
		};
	});
	Object.assign(option, {
		// grid: {
		//     show: true,
		//     left: '2%',
		//     right: '2%',
		//     bottom: '0%',
		//     top: '0%',
		//     containLabel: true,
		//     borderWidth: 0
		// },
		legend: {
			show: false
		},
		radar: {
			// shape: 'circle',
			indicator,
			center: ['50%', '55%'],
			radius: 76,
			axisName: {
				formatter: '{value}',
				padding: -10
			}
		},
		series: [
			{
				type: 'radar',
				data,
				areaStyle: {
					show: true
				}
			}
		]
	});
}

/**
 * 仪表盘
 * @param dataset
 * @param option
 */
export function dataset2GaugeOption(dataset: DatasetOption | undefined, option: EChartsOption) {
	const dimensions = dataset?.dimensions || [];
	const indicator = dimensions[dimensions.length - 1];
	const source = dataset?.source || [];
	if (Array.isArray(source) && source[0] && indicator) {
		option.series = option.series || [{}];
		if (Array.isArray(option.series) && option.series.length) {
			option.series[0].data = [{ value: Number(source[0][indicator]) || 0 }];
		}
		option.title = option.title || {};
		option.title.text = indicator;
	}
}

/**
 *
 */
export function buildEchartsOption(): EChartsOption {
	const option: EChartsOption = {
		// dataZoom: {type: 'inside', start: 0, end: 50, show: false}, // 显示一半数据
		title: { show: false },
		tooltip: {
			trigger: 'item',
			// 自定义提示框位置
			position: function (point, params, dom, rect, size) {
				// point 是鼠标位置 [x, y]
				// size 包含 {contentSize: [width, height], viewSize: [width, height]}
				const [x, y] = point;
				const [contentWidth, contentHeight] = size.contentSize;
				const [viewWidth, viewHeight] = size.viewSize;

				// 防止 tooltip 超出容器边界
				const posX = Math.min(x + 10, viewWidth - contentWidth - 10); // 距离右侧至少10px
				const posY = Math.min(y + 10, viewHeight - contentHeight - 10); // 距离底部至少10px

				return [posX, posY];
			},
			axisPointer: {
				type: 'cross',
				// type: 'axis',
				label: {
					backgroundColor: '#283b56'
				}
			},
			backgroundColor: 'rgb(38, 70, 129,0.8)',
			textStyle: {
				color: '#fff',
				fontSize: 12
			}
		},
		toolbox: { show: false },
		legend: { right: 0, top: 0, icon: 'circle', itemWidth: 10 },
		xAxis: [
			{
				type: 'category'
			}
		],
		yAxis: [
			{
				type: 'value',
				splitArea: {
					//网格区域
					show: false //是否显示
				}
			}
		]
		// color: defaultTheme.colors.map(colors => getGradientColors(colors) )
	};
	return { ...option };
}

const buildMapOption = (
	map: string,
	mapData: { text: string; values: Array<{ name: string; value: number }> }
): EChartsOption => {
	if (!echarts.getMap(map)) {
		console.warn(`地图${map}不存在`);
		return {};
	}

	return {
		tooltip: {
			trigger: 'item',
			padding: [10, 20],
			// formatter: '{b}<br/> {a}: {c}',
			formatter: function (params) {
				//@ts-ignore
				const data = params.data;
				if (!data) {
					return '';
				}
				const texts = [`<span style="font-size:18px;color:#ffad00;">${data.name}</span>`];
				for (const prop in data) {
					if (prop == 'value') {
						let value = data[prop];
						if (Array.isArray(data[prop])) {
							value = value[value.length - 1];
						}
						texts.push(
							(mapData.text || data.name || '') +
								`：<span style="color:#00eff8;float:right;">${value || ''}</span>`
						);
					}
					if (prop != 'name' && prop != 'value' && prop != 'itemStyle') {
						texts.push(
							prop + '：<span style="color:#00eff8;float:right;">' + data[prop] + '</span>'
						);
					}
				}
				return texts.join('<br/>');
			}
		},
		visualMap: {
			...buildMapVisualMap(mapData.values),
			seriesIndex: 0,
			show: true,
			x: '10%',
			y: '10%',
			textStyle: {
				color: '#ddd' //字体颜色
			},
			text: ['高', '低'],
			// splitList,
			// calculable: true,
			inRange: {
				color: ['#FF951D', '#FEB348', '#FEF747', '#BFE894', '#00A3FF'].reverse() // 数值序列颜色
			}
		},
		series: [
			{
				name: mapData.text || '指标',
				type: 'map',
				map: map,
				roam: true,
				zoom: 1.2,
				selectedMode: false,
				label: {
					show: true,
					// formatter: mapData?'{img|}{c|{c}} \n {b|{b}}':'{img|}{b|{b}}',
					formatter: function (params) {
						const value = params.value === '-' || isNaN(params.value) ? '-' : params.value;
						return `{img|} {c|${value}} \n {b|${params.name}}`;
					},
					// position: "center",
					// distance: 10,
					// backgroundColor: "#0d2a4f", // transparent
					// borderRadius: 100,
					// padding: [5,5,5,5],
					// fontSize: 14,
					// fontWeight: "normal",
					// color: '#ddd',
					rich: {
						img: {
							backgroundColor: {
								image: '/images/map/map-loc.png'
							},
							width: 22,
							height: 20,
							padding: 2,
							shadowColor: '#02568a',
							shadowBlur: 3,
							shadowOffsetX: 5,
							shadowOffsetY: 5
						},
						c: {
							fontWeight: 'bold',
							color: '#fff',
							backgroundColor: '#02568a8a',
							padding: [6, 10],
							borderRadius: 5,
							lineHeight: 16,
							height: 16,
							letterSpacing: 2
						},
						b: {
							fontWeight: 'bold',
							color: '#fff',
							padding: [5, 8],
							height: 20,
							textShadowColor: '#02568a',
							textShadowBlur: 3,
							textShadowOffsetX: 2,
							textShadowOffsetY: 5
						}
					}
				},
				itemStyle: {
					areaColor: 'rgba(12,153,200,0.4)', // 默认底色
					borderColor: '#214889', //区块的边框颜色
					borderWidth: 1, // 省份边框宽度
					shadowColor: '#60c3f6', // 省份边框阴影
					shadowBlur: 5, // 省份边框聚焦
					emphasis: {
						// 悬停时的样式
						areaColor: '#3787d5', // 悬停时的区域颜色
						label: {
							textStyle: {
								color: '#e2f3f8'
							}
						}
					}
				},
				// tooltip: {formatter: mapData ? "{b} \n {a}: {c}" : "{b}"},
				tooltip: {
					formatter: function (params) {
						const value = params.value === '-' || isNaN(params.value) ? '-' : params.value;
						return `${params.name} <br/> &nbsp; ${params.seriesName}:  ${value}`;
					}
				},
				universalTransition: { enabled: false },
				data: mapData.values
			}
		]
	};
};

const buildMapCatalogOption = (map: string, mapData: [string, string, number][]): EChartsOption => {
	return {
		tooltip: {
			trigger: 'item',
			padding: [10, 20],
			// formatter: '{b}<br/> {a}: {c}',
			formatter: function (params) {
				//@ts-ignore
				const data = params.data;
				if (!data) {
					return '';
				}
				const texts = [`<span style="font-size:18px;color:#ffad00;">${data.name}</span>`];
				for (const prop in data) {
					if (prop == 'value') {
						let value = data[prop];
						if (Array.isArray(data[prop])) {
							value = value[value.length - 1];
						}
						texts.push(
							(data.name || '') + `：<span style="color:#00eff8;float:right;">${value || ''}</span>`
						);
					}
					if (prop != 'name' && prop != 'value' && prop != 'itemStyle') {
						texts.push(
							prop + '：<span style="color:#00eff8;float:right;">' + data[prop] + '</span>'
						);
					}
				}
				return texts.join('<br/>');
			}
		},
		visualMap: {
			show: true,
			//@ts-ignore
			x: '10%',
			y: '10%',
			textStyle: {
				color: '#ddd' //字体颜色
			},
			text: ['高', '低'],
			inRange: {
				color: ['#FF4818', '#F7B74A', '#FFF598', '#91EABC', '#2EA9A1', '#206C7C'].reverse()
			}
		},
		geo: {
			//地理坐标系组件用于地图的绘制，支持在地理坐标系上绘制散点图，线集。
			map: map, //配置中国地图
			roam: true, //是否开启鼠标缩放和平移漫游
			zoom: 1.2,
			label: {
				show: true,
				formatter: '{img|}{b|{a}}',
				rich: {
					img: {
						backgroundColor: {
							image: '/images/map-loc.png'
						},
						width: 22,
						height: 20,
						padding: 2,
						shadowColor: '#02568a',
						shadowBlur: 3,
						shadowOffsetX: 5,
						shadowOffsetY: 5
					},
					b: {
						fontWeight: 'bold',
						color: '#f5e31b',
						padding: [0, 0],
						height: 20,
						textShadowColor: '#02568a',
						textShadowBlur: 3,
						textShadowOffsetX: 2,
						textShadowOffsetY: 5
					}
				}
			},
			itemStyle: {
				areaColor: 'rgba(12,153,200,0.4)', // 默认底色
				borderColor: '#214889', //区块的边框颜色
				borderWidth: 1, // 省份边框宽度
				shadowColor: '#60c3f6', // 省份边框阴影
				shadowBlur: 5, // 省份边框聚焦
				emphasis: {
					// 悬停时的样式
					areaColor: '#3787d5', // 悬停时的区域颜色
					label: {
						textStyle: {
							color: '#e2f3f8'
						}
					}
				}
			},
			tooltip: { show: false },
			universalTransition: { enabled: false }
			// aspectScale: Math.cos((icelandRoughLatitude * Math.PI) / 180),
		},
		series: [
			// {
			//     name: '散点',
			//     type: 'heatmap',//'effectScatter',
			//     coordinateSystem: "geo",
			//     data: [
			//         {name:'呼和浩特市',value: [110.736, 41.3841, 599]},
			//         {name:'鄂尔多斯市',value: [108.214, 40.821, 300]},
			//         {name:'阿拉善盟',value: [105.23, 41.7484, 400]},
			//     ],
			//     // 设置散点样式
			//     symbolSize: function (val) {
			//         return val[2] / 10;
			//     },
			//     showEffectOn: 'render',
			//     rippleEffect: {
			//         brushType: 'stroke'
			//     },
			//     label: {
			//         formatter: '{b}',
			//         position: 'right',
			//         show: false
			//     },
			//     itemStyle: {
			//         shadowBlur: 10,
			//         shadowColor: '#333'
			//     },
			//     emphasis: {
			//         scale: true
			//     },
			//     zlevel: 2
			// }
		]
	};
};

const buildMapVisualMap = (values: { value: number }[]) => {
	let min = 0,
		max = 0;
	if (values && values.length) {
		const sortedValues = values
			.map((val) => val.value)
			.filter((val) => !isNaN(val))
			.sort((a, b) => a - b);
		if (sortedValues.length) {
			min = sortedValues[0];
			max = sortedValues[sortedValues.length - 1];
		}
		if (min === max) {
			min = 0;
		}
		if (min != 0) {
			min = Math.sign(min) * Math.abs(min / 2);
		}
	}
	return { min: Number(min), max: Number(max) };
};

/**
 * 构建Echarts option
 * @param dataset 图表数据集
 * @param chartConfigFind 图表配置集
 */
export const buildChartOption = (
	dataset: DataCube | null,
	chartConfigFind: () => ChartConfigOption
) => {
	// 自定义图表配置
	const chartConfigOption: ChartConfigOption = getChartOption(dataset, chartConfigFind);
	const option: Partial<EChartsOption> = getDefaultChartOption(
		chartConfigOption.chartType,
		chartConfigOption.customOption,
		() => {
			return chartConfigOption.options as EChartsOption; // 处理不支持数据集的图表，重构option
		}
	);
	// 用来覆盖根配置（grid dataZoom series）
	if (chartConfigOption.options) {
		Object.assign(option, chartConfigOption.options);
	}
	return option;
};

export const getChartOption = (
	dataCube: DataCube | null,
	chartConfigFind: () => ChartConfigOption
) => {
	const chartOption = chartConfigFind() || {};
	if (chartOption.chartType) {
		chartOption.options = chartOption.options || {};
		let dataset = dataCube2Dataset(dataCube);
		if (chartOption?.customOption?.transpose) {
			// 行列置换
			// dataset.transform = chartOption.customOption.transform;
			dataset = transposeDataset(dataset);
		}
		let finalDataset: DatasetOption | DatasetOption[] = dataset;
		if (chartOption?.customOption?.rewriteDataset) {
			finalDataset = chartOption.customOption.rewriteDataset(dataset);
		}
		chartOption.options.dataset = Array.isArray(finalDataset) ? finalDataset : [finalDataset];
	}
	return chartOption;
};

const transposeDataset = (dataset) => {
	const { source, dimensions } = dataset;
	const [dimName, ...measureNames] = dimensions || [];
	const dims = source.map((d) => d[dimName]);
	const measureSource: Record<string, Record<string, string>> = {};
	measureNames.forEach((d) => {
		measureSource[d] = source.reduce((acc, curr) => {
			acc[curr[dimName]] = curr[d];
			return acc;
		}, measureSource[d] || {});
	});
	dataset = {
		dimensions: ['指标'].concat(dims),
		source: measureNames.map((d) => ({ 指标: d, ...measureSource[d] }))
	};
	return dataset;
};
