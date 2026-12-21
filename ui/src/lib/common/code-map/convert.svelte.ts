import { SvelteMap } from 'svelte/reactivity';
import { getCodeMapQuery } from '$lib/common/service/code-map-query';
import type { CodeMapItem } from './types';

/**
 * 代码集响应式存储对象，可直接在 Svelte 模板中使用。
 */
export interface CodeMapStore {
	/** 当前代码项列表 */
	readonly items: CodeMapItem[];
	/** 是否正在加载 */
	readonly loading: boolean;
	/** 是否已加载完成 */
	readonly loaded: boolean;
	/** 最近一次加载错误 */
	readonly error: unknown;
	/** 手动刷新 */
	refresh(): Promise<void>;
}

interface Entry {
	items: CodeMapItem[];
	loading: boolean;
	loaded: boolean;
	error: unknown;
	promise?: Promise<void>;
}

const cache = new SvelteMap<string, Entry>();

function createEntry(): Entry {
	const entry = $state<Entry>({ items: [], loading: false, loaded: false, error: null });
	return entry;
}

function ensureEntry(name: string): Entry {
	let entry = cache.get(name);
	if (!entry) {
		entry = createEntry();
		cache.set(name, entry);
	}
	return entry;
}

async function loadEntry(name: string): Promise<void> {
	const entry = ensureEntry(name);
	if (entry.promise) return entry.promise;

	entry.loading = true;
	entry.error = null;

	const promise = getCodeMapQuery()
		.query(name)
		.then((items) => {
			entry.items = items ?? [];
			entry.loaded = true;
		})
		.catch((err) => {
			entry.error = err;
		})
		.finally(() => {
			entry.loading = false;
			entry.promise = undefined;
		});

	entry.promise = promise;
	return promise;
}

/**
 * 获取指定代码集的响应式存储。
 * 首次调用会自动从服务器加载，后续调用返回已缓存的存储。
 */
export function getConvert(name: string): CodeMapStore {
	const entry = ensureEntry(name);
	if (!entry.loaded && !entry.loading && !entry.promise) {
		loadEntry(name).catch(() => {});
	}
	return {
		get items() {
			return entry.items;
		},
		get loading() {
			return entry.loading;
		},
		get loaded() {
			return entry.loaded;
		},
		get error() {
			return entry.error;
		},
		refresh: () => loadEntry(name)
	};
}

/**
 * getConvert 的别名，兼容原有命名。
 */
export const findConvertStore = getConvert;

/**
 * 注册一个自定义代码集。
 * 可传入已准备好的条目数组或一个 Promise。
 */
export function registerConvert(
	name: string,
	source: CodeMapItem[] | Promise<CodeMapItem[]>
): void {
	const entry = ensureEntry(name);
	entry.loading = true;
	entry.error = null;
	entry.loaded = false;

	const promise = Promise.resolve(source)
		.then((items) => {
			entry.items = items ?? [];
			entry.loaded = true;
		})
		.catch((err) => {
			entry.error = err;
		})
		.finally(() => {
			entry.loading = false;
			entry.promise = undefined;
		});

	entry.promise = promise;
}

/**
 * 在已加载的代码项列表中，将单个 code 转换为 text。
 * 找不到时返回 code 字符串本身。
 */
export function convertCodeToText(items: CodeMapItem[], code: string | number): string {
	const target = String(code);
	return items.find((it) => String(it.code) === target)?.text ?? target;
}

/**
 * 在已加载的代码项列表中，将多个 code 批量转换为 text。
 */
export function convertCodesToTexts(items: CodeMapItem[], codes: (string | number)[]): string[] {
	return codes.map((code) => convertCodeToText(items, code));
}

/**
 * 根据代码集名称异步查询，并将 code 转换为 text。
 */
export async function findCodeText(name: string, code: string | number): Promise<string> {
	const store = getConvert(name);
	if (!store.loaded) await store.refresh();
	return convertCodeToText(store.items, code);
}

/**
 * 根据代码集名称异步查询，并将多个 code 批量转换为 text。
 */
export async function findCodesTexts(name: string, codes: (string | number)[]): Promise<string[]> {
	const store = getConvert(name);
	if (!store.loaded) await store.refresh();
	return convertCodesToTexts(store.items, codes);
}
