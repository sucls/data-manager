import { json, error } from '@sveltejs/kit';
import type { RequestHandler } from './$types';
import { faker } from '@faker-js/faker/locale/zh_CN';

export const prerender = false;

interface DimensionItem {
	id: string;
	dimensionId: string;
	name: string;
	code: string;
	description?: string;
	parentId?: string;
	sortOrder: number;
	status: 'active' | 'inactive';
	createdAt: string;
}

const store: DimensionItem[] = [];

export const POST: RequestHandler = async ({ request, params }) => {
	const body = await request.json();
	switch (params.action) {
		case 'findByDimensionId': {
			const { dimensionId } = body;
			const items = store.filter((d) => d.dimensionId === dimensionId);
			return json({ total: items.length, records: items });
		}
		case 'save': {
			const item: DimensionItem = {
				...body,
				id: faker.string.uuid(),
				createdAt: new Date().toISOString()
			};
			store.push(item);
			return json(item);
		}
		case 'update': {
			const idx = store.findIndex((d) => d.id === body.id);
			if (idx === -1) error(404, '维度项不存在');
			store[idx] = { ...store[idx], ...body };
			return json(store[idx]);
		}
		case 'deleteById': {
			const idx = store.findIndex((d) => d.id === body.id);
			if (idx !== -1) store.splice(idx, 1);
			// Also remove children
			for (let i = store.length - 1; i >= 0; i--) {
				if (store[i].parentId === body.id) store.splice(i, 1);
			}
			return json({ success: true });
		}
		default:
			error(404, `Unknown action: ${params.action}`);
	}
};
