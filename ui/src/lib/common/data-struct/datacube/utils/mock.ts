/**
 * Mock DataCube 构建工具
 */
import type { DataCube, Dimension, DataMap } from '../types';
import { buildDimension } from './helpers';

/** 构建 1个分组维度 + N个指标 的 DataCube */
export function buildCubeData(
	dimTexts: string[],
	meaTexts: string[],
	dataFunc: ((dimIndex?: number) => number)[]
): DataCube {
	const dimensions = ([] as Dimension[])
		.concat(buildDimension(dimTexts, 1))
		.concat(buildDimension(meaTexts, 0));
	const dimItems = dimensions
		.filter((d) => d.position == 1)
		.map((d) => d.items || [])
		.flat();
	const meaItems = dimensions
		.filter((d) => d.position != 1)
		.map((d) => d.items || [])
		.flat();
	return {
		dimensions,
		datas: dimItems.reduce((acc, curr, dimIndex) => {
			meaItems.forEach((item, i) => {
				acc[`${curr.dimId}.${curr.id}|${item.dimId}.${item.id}`] = {
					data: { strValue: String(dataFunc[i]?.call(null, dimIndex) || 0) }
				};
			});
			return acc;
		}, {} as DataMap)
	};
}

/** 构建纯指标维度的 DataCube */
export function buildMeasureCubeData(
	meaTexts: string[],
	dataFunc: (() => number | string)[]
): DataCube {
	const dimensions = buildDimension(meaTexts, 0);
	const meaItems = dimensions
		.filter((d) => d.position != 1)
		.map((d) => d.items || [])
		.flat();
	return {
		dimensions,
		datas: meaItems.reduce((acc, curr, i) => {
			acc[`${curr.dimId}.${curr.id}`] = { data: { strValue: String(dataFunc[i]?.() ?? 0) } };
			return acc;
		}, {} as DataMap)
	};
}

/** 构建多个指标维度但项相同的 DataCube */
export function buildSameMeasureCubeData(
	measureTexts: string[],
	itemTexts: string[],
	dataFunc: (() => number | string)[]
): DataCube {
	let meaItems: any[] = [];
	const dimensions = measureTexts.map((mea, i) => {
		const items = itemTexts.map((item) => {
			const [text, unitId] = item.split('@');
			return { id: text, text, unitId, dimId: 'MEA_' + i };
		});
		if (!meaItems.length) meaItems = items;
		return { id: 'MEA_' + i, text: mea, items };
	});
	return {
		dimensions,
		datas: dimensions.reduce((acc, curr) => {
			curr.items?.forEach((item, i) => {
				acc[`${item.dimId}.${item.id}`] = { data: { strValue: String(dataFunc[i]?.() ?? 0) } };
			});
			return acc;
		}, {} as DataMap)
	};
}
