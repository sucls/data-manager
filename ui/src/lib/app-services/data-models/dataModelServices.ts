import { BaseServiceImpl } from '$lib/common/service';
import type { DataModel } from '$lib/app-types';

class DataModelServiceImpl extends BaseServiceImpl<DataModel> {
	constructor() {
		super('/data-models');
	}
}

export default new DataModelServiceImpl();
