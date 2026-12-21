import type { DataCube, Dimension, Item } from '../types';

interface CrossItem extends Item {
	children: Item[];
}

/** 判断 DataCube 是否为空 */
export function isEmptyDataCube(dataCube: DataCube | null): boolean {
	return !dataCube || !dataCube.dimensions || !dataCube.dimensions.length;
}

/** 维度项全交叉 */
export function crossTraversalDimensionItems(dimensions: Dimension[]): CrossItem[] {
	let items: CrossItem[] | null = null;
	dimensions.forEach((dim) => {
		if (items == null) {
			items = dim.items.map((item) => ({
				...item,
				id: `${item.dimId}.${item.id}`,
				children: [item]
			}));
		} else {
			const newItems: CrossItem[] = [];
			items.forEach((prev) => {
				dim.items.forEach((curr) => {
					newItems.push({
						id: `${prev.id}|${curr.dimId}.${curr.id}`,
						text: `${prev.text}-${curr.text}`,
						children: [...(prev.children || []), curr]
					});
				});
			});
			items = newItems;
		}
	});
	return items || [];
}

/**
 * 构建维度（内部工具）
 *  text: 维度名:维度项名称@单位
 */
export function buildDimension(items: string[], position: number): Dimension[] {
	const prefix = position == 1 ? 'DIM_' : 'MEA_';
	const defaultText = position == 1 ? '维度' : '指标';
	const dimensions: Dimension[] = [];
	let index = 1;
	let currDim: Dimension | undefined;
	for (let item of items) {
		const texts = item.split(':');
		if (texts.length > 1) {
			const dimText = texts[0].trim();
			if (currDim && dimText != currDim.text) index++;
			currDim = { id: prefix + index, text: dimText, position, items: [] };
			item = texts[1].trim();
		}
		if (!currDim) currDim = { id: prefix + index, text: defaultText, position, items: [] };
		if (item.includes('@')) {
			const [text, unitId] = item.split('@');
			currDim.items.push({ id: text, text, unitId, dimId: currDim.id });
		} else {
			currDim.items.push({ id: item, text: item, dimId: currDim.id });
		}
		if (!dimensions.some((d) => d.id == currDim?.id)) dimensions.push(currDim);
	}
	return dimensions;
}

/** 拆分数据集（纯指标场景） */
export function splitDataCubeMeasure(dataCube: DataCube): DataCube[] {
	if (!dataCube?.dimensions) return [];
	return dataCube.dimensions
		.filter((d) => d.position == 0)
		.map((dim) =>
			dim.items.map((item) => {
				const dataId = `${dim.id}.${item.id}`;
				return {
					dimensions: [{ ...dim, items: [item] }],
					datas: { [dataId]: dataCube.datas[dataId] }
				};
			})
		)
		.flat();
}

/**
 * 按维度拆分
 * @param dataCube
 */
export function splitDataCube(dataCube: DataCube): DataCube[] {
	// todo
	return [];
}