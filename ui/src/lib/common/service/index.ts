import type { Pager, PagerRecords } from '$lib/types/common';
import { post } from '$lib/common/http';

/**
 * 通用查询
 */
export interface BaseService<T = unknown> {
	findById(id: string | number): Promise<T | null>;
	findAll(query: Partial<T>): Promise<T[]>;
	findByPager(pager: Pager, conditions: Partial<T>, orders: Partial<T>): Promise<PagerRecords<T>>;
	save(toSave: Partial<T>): Promise<T | null>;
	update(toUpdate: Partial<T>): Promise<T | null>;
	deleteById(id: string | number): Promise<number>;
	deleteAll<D extends Record<string, unknown> = Partial<T>>(toDelete: D): Promise<number>;
}

export { registerCodeMapQuery, getCodeMapQuery, type CodeMapQuery } from './code-map-query';

export class BaseServiceImpl<T = unknown> implements BaseService<T> {
	url: string;

	constructor(url: string) {
		this.url = url;
	}

	findById(id: string | number): Promise<T | null> {
		return post<T | null>(`${this.url}/findById`, { data: { id } });
	}

	findAll(query: Partial<T>): Promise<T[]> {
		return post<T[]>(`${this.url}/findAll`, { data: { conditions: query } });
	}

	findByPager(pager: Pager, conditions: Partial<T>, orders: Partial<T>): Promise<PagerRecords<T>> {
		return post<PagerRecords<T>>(`${this.url}/findByPager`, {
			data: {
				pageIndex: pager.pageIndex,
				pageSize: pager.pageSize,
				conditions,
				orders
			}
		});
	}

	save(toSave: Partial<T>): Promise<T | null> {
		return post<T>(`${this.url}/save`, { data: toSave });
	}

	update(toUpdate: Partial<T>): Promise<T | null> {
		return post<T>(`${this.url}/update`, { data: toUpdate });
	}

	deleteById(id: string | number): Promise<number> {
		return post<number>(`${this.url}/deleteById`, { data: { id } });
	}

	deleteAll<D extends Record<string, unknown> = Partial<T>>(toDelete: D): Promise<number> {
		return post<number>(`${this.url}/deleteAll`, { data: toDelete });
	}
}
