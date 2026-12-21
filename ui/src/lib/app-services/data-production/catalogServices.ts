import { BaseServiceImpl } from '$lib/common/service';
import type { Catalog } from '$lib/app-types';

class CatalogServiceImpl extends BaseServiceImpl<Catalog> {
	constructor() {
		super('/data-production/metadata/catalog');
	}
}

export default new CatalogServiceImpl();
