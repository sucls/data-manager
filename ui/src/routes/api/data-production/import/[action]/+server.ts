import { json, error } from '@sveltejs/kit';
import type { RequestHandler } from './$types';
import { faker } from '@faker-js/faker/locale/zh_CN';

export const prerender = false;

interface ImportRecord {
	id: string;
	fileName: string;
	fileType: 'excel' | 'csv' | 'json';
	fileSize: number;
	rowCount: number;
	columns: { key: string; name: string; type: string; sampleValues: unknown[] }[];
	status: 'pending' | 'parsing' | 'preview' | 'confirmed' | 'imported' | 'failed';
	createdAt: string;
	createdBy: string;
	errorMessage?: string;
}

const types: ImportRecord['fileType'][] = ['excel', 'csv', 'json'];
const statuses: ImportRecord['status'][] = [
	'imported',
	'imported',
	'imported',
	'imported',
	'failed'
];

const store: ImportRecord[] = Array.from({ length: 15 }, () => {
	const fileType = faker.helpers.arrayElement(types);
	return {
		id: faker.string.uuid(),
		fileName: `数据导入_${faker.date.recent().toISOString().slice(0, 10)}.${fileType}`,
		fileType,
		fileSize: faker.number.int({ min: 1024, max: 1048576 }),
		rowCount: faker.number.int({ min: 50, max: 5000 }),
		columns: [],
		status: faker.helpers.arrayElement(statuses),
		createdAt: faker.date.recent({ days: 30 }).toISOString(),
		createdBy: faker.person.fullName()
	};
});

export const POST: RequestHandler = async ({ request, params }) => {
	const body = await request.json();
	switch (params.action) {
		case 'findByPager': {
			const { pager = { pageIndex: 1, pageSize: 20 }, filter = {} } = body;
			const filtered = store.filter((d) => !filter.fileType || d.fileType === filter.fileType);
			const start = (pager.pageIndex - 1) * pager.pageSize;
			return json({
				total: filtered.length,
				records: filtered.slice(start, start + pager.pageSize)
			});
		}
		case 'findById': {
			return json(store.find((d) => d.id === body.id) ?? null);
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
