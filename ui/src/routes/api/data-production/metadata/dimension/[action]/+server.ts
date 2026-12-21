import { json, error } from '@sveltejs/kit';
import type { RequestHandler } from './$types';
import { faker } from '@faker-js/faker/locale/zh_CN';

export const prerender = false;

interface Dimension {
	id: string;
	name: string;
	code: string;
	description: string;
	dataType: 'string' | 'number' | 'date' | 'boolean';
	catalogId?: string;
	enumValues?: string[];
	sortOrder: number;
	status: 'active' | 'inactive';
	createdAt: string;
}

function createDimension(): Dimension {
	const dataTypes: Dimension['dataType'][] = ['string', 'number', 'date', 'boolean'];
	return {
		id: faker.string.uuid(),
		name: faker.word.noun(),
		code: faker.helpers.slugify(faker.word.noun()).toLowerCase(),
		description: faker.lorem.sentence(),
		dataType: faker.helpers.arrayElement(dataTypes),
		sortOrder: faker.number.int({ min: 1, max: 100 }),
		status: faker.helpers.arrayElement(['active', 'inactive']),
		createdAt: faker.date.past().toISOString()
	};
}

const store: Dimension[] = Array.from({ length: 20 }, createDimension);

export const POST: RequestHandler = async ({ request, params }) => {
	const body = await request.json();

	switch (params.action) {
		case 'findById': {
			return json(store.find((d) => d.id === body.id) ?? null);
		}
		case 'findAll': {
			return json({ total: store.length, records: store });
		}
		case 'findByPager': {
			const { pager = { pageIndex: 1, pageSize: 20 }, filter = {} } = body;
			const filtered = store.filter((d) => {
				if (filter.name && !d.name.includes(filter.name)) return false;
				if (filter.code && !d.code.includes(filter.code)) return false;
				return true;
			});
			const start = (pager.pageIndex - 1) * pager.pageSize;
			return json({
				total: filtered.length,
				records: filtered.slice(start, start + pager.pageSize)
			});
		}
		case 'save': {
			const item: Dimension = {
				...body,
				id: faker.string.uuid(),
				createdAt: new Date().toISOString()
			};
			store.unshift(item);
			return json(item);
		}
		case 'update': {
			const idx = store.findIndex((d) => d.id === body.id);
			if (idx === -1) error(404, '维度不存在');
			store[idx] = { ...store[idx], ...body, id: store[idx].id, createdAt: store[idx].createdAt };
			return json(store[idx]);
		}
		case 'deleteById': {
			const idx = store.findIndex((d) => d.id === body.id);
			if (idx !== -1) store.splice(idx, 1);
			return json({ success: true });
		}
		case 'deleteAll': {
			const ids: string[] = body.ids ?? [];
			for (let i = store.length - 1; i >= 0; i--) {
				if (ids.includes(store[i].id)) store.splice(i, 1);
			}
			return json({ success: true, deleted: ids.length });
		}
		default:
			error(404, `Unknown action: ${params.action}`);
	}
};
