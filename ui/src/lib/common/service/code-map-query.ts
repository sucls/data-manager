import type { CodeMapItem } from '$lib/common/code-map/types';

/**
 * 代码集查询服务接口。
 * 在应用/页面入口处调用 registerCodeMapQuery 注入具体实现。
 */
export interface CodeMapQuery {
	query(codemap: string): Promise<CodeMapItem[]>;
}

let queryService: CodeMapQuery | null = null;

/**
 * 注册代码集查询服务。建议在页面入口或根 layout 中调用一次。
 */
export function registerCodeMapQuery(query: CodeMapQuery): void {
	queryService = query;
}

export function getCodeMapQuery(): CodeMapQuery {
	if (!queryService) {
		throw new Error(
			'CodeMap query service is not registered. Call registerCodeMapQuery(...) in your entry/layout.'
		);
	}
	return queryService;
}
