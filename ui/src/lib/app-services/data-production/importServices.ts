import { BaseServiceImpl } from '$lib/common/service';
import type { ImportRecord } from '$lib/app-types';

class ImportServiceImpl extends BaseServiceImpl<ImportRecord> {
	constructor() {
		super('/data-production/import');
	}
}

export default new ImportServiceImpl();
