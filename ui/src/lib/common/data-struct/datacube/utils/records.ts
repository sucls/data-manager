/**
 * DataCube → 各类记录格式
 */
import type { DataCube, Item, ValueItem } from '../types';
import { isEmptyDataCube } from './helpers';

/** 按指标维度展开（纯指标） */
export function dataCube2Records(dataCube: DataCube): ValueItem[] {
	if (isEmptyDataCube(dataCube)) return [];
	return dataCube.dimensions
		.filter((d) => d.position != 1)
		.map((d) => d.items)
		.flat()
		.map((item) => ({
			id: `${item.dimId}.${item.id}`,
			text: item.text,
			value: dataCube.datas[`${item.dimId}.${item.id}`]?.data?.strValue || '',
			unitId: item.unitId
		}));
}

/** 分组指标全交叉 */
export function dataCube2Rows(dataCube: DataCube): ValueItem[] {
	if (isEmptyDataCube(dataCube)) return [];
	const groupDims = dataCube.dimensions.filter((d) => d.position == 1);
	const measureItems = dataCube.dimensions
		.filter((d) => d.position != 1)
		.map((d) => d.items)
		.flat();
	let groupItems: Item[] | undefined;

	groupDims.forEach((dim) => {
		if (!groupItems) {
			groupItems = dim.items.map((it) => ({ id: `${it.dimId}.${it.id}`, text: it.text }));
		} else {
			const items: Item[] = [];
			groupItems.forEach((it1) => {
				dim.items.forEach((it2) => {
					items.push({ id: `${it1.id}|${it2.dimId}.${it2.id}`, text: `${it1.text}|${it2.text}` });
				});
			});
			groupItems = items;
		}
	});

	const records: ValueItem[] = [];
	if (groupItems) {
		for (const gItem of groupItems) {
			for (const item of measureItems) {
				const id = `${gItem.id}|${item.dimId}.${item.id}`;
				records.push({
					id,
					text: `${gItem.text}${item.text}`,
					value: dataCube.datas[id]?.data?.strValue || '',
					unitId: item.unitId
				});
			}
		}
	} else {
		for (const item of measureItems) {
			const id = `${item.dimId}.${item.id}`;
			records.push({
				id,
				text: item.text,
				value: dataCube.datas[id]?.data?.strValue || '',
				unitId: item.unitId
			});
		}
	}
	return records;
}

/** 按度量维度分组 */
export function dataCube2GroupRecords(dataCube: DataCube): ValueItem[] {
	if (isEmptyDataCube(dataCube)) return [];
	return dataCube.dimensions
		.filter((d) => d.position != 1)
		.map((measure) => ({
			id: measure.id,
			text: measure.text,
			items: measure.items.map((item) => ({
				id: `${measure.id}.${item.id}`,
				text: item.text,
				value: dataCube.datas[`${measure.id}.${item.id}`]?.data?.strValue || '',
				unit: item.unitId
			}))
		}));
}

/** DataCube → 矩阵列表 */
export function dataCube2List(dataCube: DataCube): ValueItem[][] {
	if (isEmptyDataCube(dataCube)) return [];
	const groupItems: Item[] = dataCube.dimensions
		.filter((d) => d.position == 1)
		.map((d) => d.items)
		.flat();
	const measures = dataCube.dimensions.filter((d) => d.position != 1);
	const records: ValueItem[][] = [
		[{ id: '-', text: '-' }, ...groupItems.map((item) => ({ id: item.id, text: item.text }))]
	];
	measures.forEach((measure) => {
		const row: ValueItem[] = [{ id: measure.id, text: measure.text }];
		for (const gItem of groupItems) {
			const record: ValueItem = { id: gItem.id, text: gItem.text, items: [] };
			measure.items?.forEach((mItem) => {
				record.items!.push({
					id: `${gItem.id}|${mItem.id}`,
					text: mItem.text,
					value:
						dataCube.datas[`${gItem.dimId}.${gItem.id}|${mItem.dimId}.${mItem.id}`]?.data
							?.strValue || ''
				});
			});
			row.push(record);
		}
		records.push(row);
	});
	return records;
}
