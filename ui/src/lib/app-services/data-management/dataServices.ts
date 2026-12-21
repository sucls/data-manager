import { BaseServiceImpl } from '$lib/common/service';
import type { CollectedData } from '$lib/app-types';

class DataServiceImpl extends BaseServiceImpl<CollectedData> {
	constructor() {
		super('/data-management');
	}
}

export default new DataServiceImpl();
