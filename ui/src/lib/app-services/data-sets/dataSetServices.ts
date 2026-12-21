import { BaseServiceImpl } from '$lib/common/service';
import type { DataSet } from '$lib/app-types';

class DataSetServiceImpl extends BaseServiceImpl<DataSet> {
	constructor() {
		super('/data-sets');
	}
}

export default new DataSetServiceImpl();
