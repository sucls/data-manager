/**
 * DataCube 数据查找
 */
import type { DataCube, Item } from '../types';

/** 按维度项组合查找数据 */
export function findDataCubeData(dataCube: DataCube, items: Item[]): string {
	const keys = items.map((i) => i.dimId + '.' + i.id).sort();
	return dataCube.datas[keys.join('|')]?.data?.strValue || '';
}

/** 按维度项ID + 指标项ID 查找 */
export function findDataCubeSingleData(
	dataCube: DataCube,
	dimItemId: string,
	meaItemId: string
): string | undefined {
	if (dataCube.dimensions.length < 2) return '';
	const dim = dataCube.dimensions.find((d) => d.position == 1);
	const mea = dataCube.dimensions.find((d) => d.position != 1);
	if (!dim || !mea) return;
	const dimItem = dim.items.find((i) => i.id == dimItemId);
	const meaItem = mea.items.find((i) => i.id == meaItemId);
	if (dimItem && meaItem) {
		return findDataCubeData(dataCube, [
			{ ...dimItem, dimId: dim.id },
			{ ...meaItem, dimId: mea.id }
		]);
	}
	return '';
}
