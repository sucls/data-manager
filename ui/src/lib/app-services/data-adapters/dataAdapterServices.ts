import { BaseServiceImpl } from '$lib/common/service';
import type { DataAdapter } from '$lib/app-types';

class DataAdapterServiceImpl extends BaseServiceImpl<DataAdapter> {
	constructor() {
		super('/data-adapters');
	}
}

export default new DataAdapterServiceImpl();
