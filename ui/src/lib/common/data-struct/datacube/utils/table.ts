/**
 * DataCube → Table 转换
 */
import type { DataCube, Item } from '../types';
import { crossTraversalDimensionItems, isEmptyDataCube } from './helpers';

interface TableData {
	headers: TableHeader[];
	records: Record<string, any>[];
}

interface TableHeader {
	property: string;
	caption: string;
	width: string;
	unitId?: string;
	type: string;
	align: string;
}

/** DataCube → 普通表格 */
export function dataCube2Table(dataCube: DataCube, opt?: Record<string, string>): TableData {
	if (isEmptyDataCube(dataCube)) return { headers: [], records: [] };

	const groupDims = dataCube.dimensions.filter((d) => d.position == 1);
	const measureItems = dataCube.dimensions
		.filter((d) => d.position != 1)
		.map((d) => d.items)
		.flat();
	const dims: Item[] = ([] as Item[]).concat(groupDims).concat(measureItems);
	const width = Number((100 / (dims.length + 1)).toFixed(2));

	return {
		headers: dims.map((item) => ({
			property: item.dimId ? `${item.dimId}.${item.id}` : item.id,
			caption: item.text,
			width: !item.dimId ? opt?.dimWidth || width * 1.5 + '%' : width + '%',
			unitId: item.dimId ? item.unitId : '',
			type: item.dimId ? 'item' : 'dim',
			align: item.dimId ? 'right' : ('center' as const)
		})),
		records: crossTraversalDimensionItems(groupDims).map((item) => {
			const record: Record<string, string | number | undefined> = {};
			item.children?.reduce((acc, cur) => {
				acc[cur.dimId || ''] = cur.text;
				return acc;
			}, record);
			return measureItems.reduce((acc, cur) => {
				const key = `${item.id}|${cur.dimId}.${cur.id}`;
				acc[`${cur.dimId}.${cur.id}`] = dataCube.datas[key]?.data?.strValue || '-';
				if (cur.unitId) acc.unitId = cur.unitId;
				return acc;
			}, record);
		})
	};
}

/**
 *
 * @param dataCube
 * @param opt
 */
export function dataCube2HeaderTable(dataCube: DataCube, opt?: Record<string, any>) {
	if (isEmptyDataCube(dataCube)) return { headers: [], records: [] };
	const dim = dataCube.dimensions.find((d) => d.position == 1);
	const measureItems = dataCube.dimensions
		.filter((d) => d.position != 1)
		.map((d) => d.items)
		.flat();
	const dims: Item[] = ([] as Item[]).concat(dim ? [dim] : []).concat(measureItems);
	const width = Number((100 / (dims.length + 1)).toFixed(2));

	const headers: any[] = [];
	if (dim) {
		headers.push({
			property: dim.id,
			caption: dim.text != '维度' ? dim.text : '',
			width: opt?.dimWidth || width * 1.5 + '%',
			unitId: ''
		});
	}
	dataCube.dimensions
		.filter((d) => d.position !== 1)
		.map((d) => ({
			property: d.id,
			caption: d.text,
			...(d.items.length == 1
				? {
						property: d.id + '.' + d.items[0].id,
						caption: d.items[0].text,
						width: width + '%',
						unitId: d.items[0].unitId
					}
				: {
						columns: d.items?.map((it) => ({
							property: d.id + '.' + it.id,
							caption: it.text,
							width: width + '%',
							unitId: it.unitId
						}))
					})
		}))
		.forEach((col) => headers.push(col));

	return {
		headers,
		records: dim?.items.map((item) => {
			const rec: Record<string, string | number | undefined> = { [dim.id]: item.text, id: item.id };
			return measureItems.reduce((acc, cur) => {
				acc[`${cur.dimId}.${cur.id}`] =
					dataCube.datas[`${dim.id}.${item.id}|${cur.dimId}.${cur.id}`]?.data?.strValue || '';
				return acc;
			}, rec);
		})
	};
}
