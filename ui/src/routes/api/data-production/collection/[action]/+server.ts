import { json, error } from '@sveltejs/kit';
import type { RequestHandler } from './$types';

export const prerender = false;

const store: Record<string, unknown>[] = [];

export const POST: RequestHandler = async ({ request, params }) => {
	const body = await request.json();
	switch (params.action) {
		case 'findByPager': {
			const { pager = { pageIndex: 1, pageSize: 20 } } = body;
			const start = (pager.pageIndex - 1) * pager.pageSize;
			return json({ total: store.length, records: store.slice(start, start + pager.pageSize) });
		}
		case 'findById':
			return json(store.find((d) => d.id === body.id) ?? null);
		case 'save':
			store.push({ ...body, id: crypto.randomUUID() });
			return json({ success: true });
		case 'deleteById': {
			const idx = store.findIndex((d) => d.id === body.id);
			if (idx !== -1) store.splice(idx, 1);
			return json({ success: true });
		}
		default:
			error(404, `Unknown action: ${params.action}`);
	}
};
