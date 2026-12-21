/**
 * DataCube → ECharts Dataset 转换
 */
import type { DatasetOption } from 'echarts/types/dist/shared';
import type { DataCube, Dimension, Item } from '../types';
import { isEmptyDataCube } from './helpers';

/**
 * 将 DataCube 转换为 ECharts Dataset
 *
 * 输出格式:
 * { dimensions: ['地区','GDP','人口'], source: [{ '地区':'海南', 'GDP':100 }] }
 *
 * 支持场景:
 * - 1个分组维度 + N个指标
 * - 2个分组维度交叉 + 指标
 */
export function dataCube2Dataset(dataCube: DataCube | null): DatasetOption {
	if (isEmptyDataCube(dataCube)) return { dimensions: [], source: [] };

	const groupDims: Dimension[] = dataCube!.dimensions.filter((d) => d.position == 1);
	const firstDim = groupDims[0];

	let measureItems: Item[] = [];
	if (groupDims.length > 1) {
		const firstMea = dataCube!.dimensions.find((d) => d.position != 1);
		groupDims[1].items.forEach((gItem) => {
			firstMea?.items?.forEach((item) => {
				measureItems.push({
					id: `${groupDims[1].id}.${gItem.id}|${firstMea.id}.${item.id}`,
					text: `${gItem.text}-${item.text}`,
					unitId: item.unitId
				});
			});
		});
	} else {
		measureItems = dataCube!.dimensions
			.filter((d) => d.position != 1)
			.map((d) => d.items)
			.flat();
	}

	const dims = firstDim ? [firstDim, ...measureItems] : measureItems;
	return {
		dimensions: dims.map((d) => d.text),
		source: (firstDim || dataCube?.dimensions[0])?.items?.map((item) => {
			return measureItems.reduce(
				(acc, curr) => {
					const key =
						(firstDim ? firstDim.id + '.' + item.id + '|' : '') +
						(curr.dimId ? `${curr.dimId}.${curr.id}` : curr.id);
					acc[curr.text] = dataCube?.datas?.[key]?.data?.strValue || '';
					return acc;
				},
				{ [dims[0].text]: item.text } as Record<string, string>
			);
		})
	};
}
