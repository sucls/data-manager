import { json, error } from '@sveltejs/kit';
import type { RequestHandler } from './$types';
import { faker } from '@faker-js/faker/locale/zh_CN';

export const prerender = false;

interface Measure {
	id: string;
	name: string;
	code: string;
	description: string;
	dataType: 'integer' | 'decimal' | 'percentage' | 'currency';
	unit?: string;
	aggregationMethod: 'sum' | 'avg' | 'count' | 'max' | 'min' | 'none';
	decimalPlaces: number;
	catalogId?: string;
	sortOrder: number;
	status: 'active' | 'inactive';
	createdAt: string;
}

function createMeasure(): Measure {
	const dataTypes: Measure['dataType'][] = ['integer', 'decimal', 'percentage', 'currency'];
	const aggMethods: Measure['aggregationMethod'][] = ['sum', 'avg', 'count', 'max', 'min', 'none'];
	return {
		id: faker.string.uuid(),
		name: faker.finance.accountName(),
		code: faker.helpers.slugify(faker.finance.accountName()).toLowerCase(),
		description: faker.lorem.sentence(),
		dataType: faker.helpers.arrayElement(dataTypes),
		unit: faker.helpers.arrayElement(['万元', '亿元', '%', '个', '件', '吨']),
		aggregationMethod: faker.helpers.arrayElement(aggMethods),
		decimalPlaces: faker.helpers.arrayElement([0, 1, 2]),
		sortOrder: faker.number.int({ min: 1, max: 100 }),
		status: faker.helpers.arrayElement(['active', 'inactive']),
		createdAt: faker.date.past().toISOString()
	};
}

const store: Measure[] = Array.from({ length: 20 }, createMeasure);

export const POST: RequestHandler = async ({ request, params }) => {
	const body = await request.json();
	switch (params.action) {
		case 'findAll':
			return json({ total: store.length, records: store });
		case 'findByPager': {
			const { pager = { pageIndex: 1, pageSize: 20 }, filter = {} } = body;
			const filtered = store.filter((d) => !filter.name || d.name.includes(filter.name));
			const start = (pager.pageIndex - 1) * pager.pageSize;
			return json({
				total: filtered.length,
				records: filtered.slice(start, start + pager.pageSize)
			});
		}
		case 'save': {
			const item: Measure = {
				...body,
				id: faker.string.uuid(),
				createdAt: new Date().toISOString()
			};
			store.unshift(item);
			return json(item);
		}
		case 'update': {
			const idx = store.findIndex((d) => d.id === body.id);
			if (idx === -1) error(404, '度量不存在');
			store[idx] = { ...store[idx], ...body };
			return json(store[idx]);
		}
		case 'deleteById': {
			const idx = store.findIndex((d) => d.id === body.id);
			if (idx !== -1) store.splice(idx, 1);
			return json({ success: true });
		}
		default:
			error(404, `Unknown action: ${params.action}`);
	}
};
