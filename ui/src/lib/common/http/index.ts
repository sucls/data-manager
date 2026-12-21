export interface HttpConfig {
	params?: Record<string, unknown>;
	data?: unknown;
	headers?: Record<string, string>;
	credentials?: RequestCredentials;
}

export class HttpError extends Error {
	status: number;
	body: unknown;

	constructor(status: number, message: string, body?: unknown) {
		super(message);
		this.status = status;
		this.body = body ?? null;
	}
}

export type HttpMethod = 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE';

const baseUrl = ((import.meta.env.PUBLIC_API_BASE_URL as string | undefined) ?? '').replace(
	/\/$/,
	''
);
const prefix = (import.meta.env.PUBLIC_API_PREFIX as string | undefined) ?? '/api';

function normalizePrefix(p: string): string {
	return p.startsWith('/') ? p : `/${p}`;
}

function buildQueryString(params: Record<string, unknown>): string {
	const search = new URLSearchParams();
	for (const [key, value] of Object.entries(params)) {
		if (value === undefined || value === null) continue;
		if (Array.isArray(value)) {
			for (const item of value) {
				search.append(key, String(item));
			}
		} else {
			search.set(key, String(value));
		}
	}
	return search.toString();
}

function resolveUrl(url: string, params?: Record<string, unknown>): string {
	if (/^https?:\/\//i.test(url)) return url;

	const path = url.startsWith('/') ? url : `/${url}`;
	let full = `${baseUrl}${normalizePrefix(prefix)}${path}`;

	if (params) {
		const qs = buildQueryString(params);
		if (qs) {
			full += full.includes('?') ? `&${qs}` : `?${qs}`;
		}
	}

	return full;
}

async function request<T>(method: HttpMethod, url: string, config?: HttpConfig): Promise<T> {
	const finalUrl = resolveUrl(url, config?.params);
	const headers = new Headers(config?.headers);

	if (!headers.has('Accept')) {
		headers.set('Accept', 'application/json');
	}

	const init: RequestInit = {
		method,
		headers,
		credentials: config?.credentials ?? 'same-origin'
	};

	if (config?.data !== undefined) {
		if (!headers.has('Content-Type')) {
			headers.set('Content-Type', 'application/json');
		}
		init.body = JSON.stringify(config.data);
	}

	const response = await fetch(finalUrl, init);

	if (!response.ok) {
		let body: unknown;
		const text = await response.text();
		try {
			body = JSON.parse(text);
		} catch {
			body = text;
		}
		throw new HttpError(response.status, response.statusText, body);
	}

	if (response.status === 204) {
		return undefined as T;
	}

	return (await response.json()) as T;
}

export function get<T>(url: string, config?: HttpConfig): Promise<T> {
	return request<T>('GET', url, config);
}

export function post<T>(url: string, config?: HttpConfig): Promise<T> {
	return request<T>('POST', url, config);
}

export function put<T>(url: string, config?: HttpConfig): Promise<T> {
	return request<T>('PUT', url, config);
}

export function patch<T>(url: string, config?: HttpConfig): Promise<T> {
	return request<T>('PATCH', url, config);
}

export function del<T>(url: string, config?: HttpConfig): Promise<T> {
	return request<T>('DELETE', url, config);
}
