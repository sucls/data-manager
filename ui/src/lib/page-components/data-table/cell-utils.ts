import { getConvert, convertCodeToText } from '$lib/common/code-map';
import type { DataTableColumn } from './DataTable.svelte';

function pad2(n: number): string {
	return n.toString().padStart(2, '0');
}

function formatDateValue(value: unknown, withTime: boolean): string {
	const d = value instanceof Date ? value : new Date(value as string | number);
	if (isNaN(d.getTime())) return String(value ?? '');

	const datePart = `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())}`;
	if (!withTime) return datePart;

	return `${datePart} ${pad2(d.getHours())}:${pad2(d.getMinutes())}:${pad2(d.getSeconds())}`;
}

/**
 * 根据列 type 对原始值做基础格式化。
 */
export function formatTypedValue(value: unknown, type?: string): string | number {
	if (value == null || value === '') return '';

	switch (type) {
		case 'number': {
			const n = Number(value);
			return Number.isNaN(n) ? (value as string | number) : n;
		}
		case 'boolean':
			return value ? '是' : '否';
		case 'date':
			return formatDateValue(value, false);
		case 'datetime':
			return formatDateValue(value, true);
		default:
			return value as string | number;
	}
}

/**
 * 获取单元格的最终显示值。
 * 优先级：formatter > codemap > type > 原始值
 */
export function getCellDisplayValue<T>(
	record: T,
	column: DataTableColumn<T>,
	index: number
): string | number {
	const raw = (record as Record<string, unknown>)[column.key];

	if (column.formatter) {
		return column.formatter(raw, record as never, index);
	}

	if (column.codemap) {
		return convertCodeToText(getConvert(column.codemap).items, raw as string | number);
	}

	return formatTypedValue(raw, column.type);
}
