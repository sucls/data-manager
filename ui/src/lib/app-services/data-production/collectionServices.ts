import { BaseServiceImpl } from '$lib/common/service';
import type { CollectionInstrument } from '$lib/app-types';

class CollectionServiceImpl extends BaseServiceImpl<CollectionInstrument> {
	constructor() {
		super('/data-production/collection');
	}
}

export default new CollectionServiceImpl();
