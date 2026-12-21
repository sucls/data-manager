import { BaseServiceImpl } from '$lib/common/service';
import { post } from '$lib/common/http';
import type { DimensionItem } from '$lib/app-types';

class DimensionItemServiceImpl extends BaseServiceImpl<DimensionItem> {
	constructor() {
		super('/data-production/metadata/dimension-item');
	}

	async findByDimensionId(dimensionId: string): Promise<DimensionItem[]> {
		const data = await post<{ total: number; records: DimensionItem[] }>(
			`${this.url}/findByDimensionId`,
			{ data: { dimensionId } }
		);
		return data.records || [];
	}
}

export default new DimensionItemServiceImpl();
