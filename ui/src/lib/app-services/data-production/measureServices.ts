import { BaseServiceImpl } from '$lib/common/service';
import type { Measure } from '$lib/app-types';

class MeasureServiceImpl extends BaseServiceImpl<Measure> {
	constructor() {
		super('/data-production/metadata/measure');
	}
}

export default new MeasureServiceImpl();
