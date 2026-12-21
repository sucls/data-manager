import { json, error } from '@sveltejs/kit';
import type { RequestHandler } from './$types';
import { faker } from '@faker-js/faker/locale/zh_CN';

export const prerender = false;

interface Catalog {
	id: string;
	name: string;
	code: string;
	parentId?: string;
	sortOrder: number;
	description?: string;
}

const store: Catalog[] = [
	{ id: faker.string.uuid(), name: '人口统计', code: 'demographic', sortOrder: 1 },
	{ id: faker.string.uuid(), name: '经济指标', code: 'economy', sortOrder: 2 },
	{ id: faker.string.uuid(), name: '社会发展', code: 'society', sortOrder: 3 },
	{ id: faker.string.uuid(), name: '科技创新', code: 'tech', sortOrder: 4 },
	{ id: faker.string.uuid(), name: '资源环境', code: 'environment', sortOrder: 5 }
];

export const POST: RequestHandler = async ({ request, params }) => {
	const body = await request.json();
	switch (params.action) {
		case 'findAll':
			return json({ total: store.length, records: store });
		case 'save': {
			const item: Catalog = { ...body, id: faker.string.uuid() };
			store.push(item);
			return json(item);
		}
		case 'update': {
			const idx = store.findIndex((d) => d.id === body.id);
			if (idx === -1) error(404, '目录不存在');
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
