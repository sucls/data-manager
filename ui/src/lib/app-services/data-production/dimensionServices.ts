import { BaseServiceImpl } from '$lib/common/service';
import type { Dimension } from '$lib/app-types';

class DimensionServiceImpl extends BaseServiceImpl<Dimension> {
	constructor() {
		super('/data-production/metadata/dimension');
	}
}

export default new DimensionServiceImpl();
