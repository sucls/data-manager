import { BaseServiceImpl } from '$lib/common/service';
import type { CleaningRule } from '$lib/app-types';

class CleaningServiceImpl extends BaseServiceImpl<CleaningRule> {
	constructor() {
		super('/data-management/cleaning');
	}
}

export default new CleaningServiceImpl();
