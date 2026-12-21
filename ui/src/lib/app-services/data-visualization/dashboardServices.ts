import { BaseServiceImpl } from '$lib/common/service';
import type { Dashboard } from '$lib/app-types';

class DashboardServiceImpl extends BaseServiceImpl<Dashboard> {
	constructor() {
		super('/data-visualization');
	}
}

export default new DashboardServiceImpl();
