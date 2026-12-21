export interface DataCube {
	id?: string;
	dimensions: Dimension[];
	datas: DataMap;
}

/**
 * 度量
 */
interface Measure extends AbstractItem {
	unitText: string;
}

/**
 * 维度
 */
export interface Dimension extends AbstractItem {
	items: Item[];
	position?: number;
}

export interface DataMap {
	[key: string]: DataItem;
}

interface DataItem {
	data: DataValue;
	dims?: DataValueRef[];
}

interface DataValue {
	value?: number;
	strValue: string;
	status?: string;
}

interface DataValueRef {
	dimValue: string;
	itemValue: string;
}

export interface Item extends AbstractItem {
	dimId?: string;
	unitId?: string;
}

interface AbstractItem {
	id: string;
	text: string;
	level?: number;
	mappedId?: string;
	expression?: string;
	key?: string; // id.id
}

export interface ValueItem extends Item {
	value?: number | string;
	unit?: string;
	items?: ValueItem[];
}