import { json, error } from '@sveltejs/kit';
import type { RequestHandler } from './$types';

export const prerender = false;

export const POST: RequestHandler = async ({ params }) => {
	switch (params.action) {
		case 'findByPager':
			return json({ total: 0, records: [] });
		default:
			error(404, `Unknown action: ${params.action}`);
	}
};
