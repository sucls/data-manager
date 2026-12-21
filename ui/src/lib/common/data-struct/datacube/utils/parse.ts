/**
 * DataCube → 解析用 ValueItem 数组
 */
import type { DataCube, ValueItem } from '../types';
import { isEmptyDataCube } from './helpers';
import { fillArray } from '$lib/utils/array';

/** 按分组维度提取主指标与子指标（常用于地图点位） */
export function flatCubeGroupData(
	dataCube: DataCube | null,
	render: (dimItem: any, meaItem: any, value: string, item: any) => Record<string, any> | undefined
): any[] {
	if (isEmptyDataCube(dataCube)) return [];
	const dim = dataCube!.dimensions.find((d) => d.position == 1);
	const meaItems = (dataCube!.dimensions.filter((d) => d.position != 1) || [])
		.map((d) => d.items || [])
		.flat();
	const result = new Map();
	if (dim && meaItems) {
		for (const dimItem of dim.items) {
			for (const meaItem of meaItems) {
				const key = dim.id + '.' + dimItem.id + '|' + meaItem.dimId + '.' + meaItem.id;
				const value = dataCube!.datas[key]?.data?.strValue;
				if (!result.has(dimItem.id))
					result.set(dimItem.id, { id: dimItem.id, text: dimItem.text, items: [] });
				const record = render(dimItem, meaItem, value, result.get(dimItem.id));
				if (record) result.get(dimItem.id).items.push(record);
			}
		}
	}
	return Array.from(result.values());
}

/** 只处理度量维度（position=0）的所有项 */
export function parseMeasureDataCube(
	dataCube: DataCube | null,
	emptyValue = '-',
	count = -1
): ValueItem[] {
	if (isEmptyDataCube(dataCube)) return [];
	return dataCube!.dimensions
		.filter((d) => d.position === 0)
		.map((dim) => ({
			id: dim.id,
			text: dim.text,
			items: dim.items.map((item) => {
				const id = `${dim.id}.${item.id}`;
				return {
					id,
					text: item.text,
					value: dataCube?.datas[id]?.data?.strValue ?? emptyValue,
					unit: item.unitId || ''
				};
			})
		}))
		.map((r) => {
			fillArray(r.items, count);
			return r;
		});
}

/** 只处理单个度量维度（position=0）的多个项 */
export function parseSingleMeasureDataCube(
	dataCube: DataCube | null,
	emptyValue = '-',
	count = -1,
	readItem?: (i: number, value: ValueItem) => void
): ValueItem[] {
	if (isEmptyDataCube(dataCube)) return [];
	const dim = dataCube!.dimensions.find((d) => d.position === 0);
	const records: ValueItem[] =
		dim?.items.map((item, index) => {
			const id = `${dim.id}.${item.id}`;
			const valueItem: ValueItem = {
				id: item.id,
				text: item.text,
				value: dataCube?.datas[id]?.data?.strValue ?? emptyValue,
				unit: item.unitId || ''
			};
			readItem?.(index, valueItem);
			return valueItem;
		}) || [];
	fillArray(records, count);
	return records;
}

/** 分组 + 度量展开 */
export function parseGroupAndMeasureDataCube(dataCube: DataCube | null): ValueItem[] {
	if (isEmptyDataCube(dataCube)) return [];
	const group = dataCube!.dimensions.find((d) => d.position === 1);
	const measure = dataCube!.dimensions.find((d) => d.position !== 1);
	const records: ValueItem[] = [];
	group?.items.forEach((gItem) => {
		measure?.items.forEach((mItem) => {
			const id = `${group.id}.${gItem.id}|${measure.id}.${mItem.id}`;
			records.push({
				id: gItem.id,
				text: gItem.text,
				value: dataCube?.datas[id]?.data?.strValue ?? '',
				unit: mItem.unitId || ''
			});
		});
	});
	return records;
}
