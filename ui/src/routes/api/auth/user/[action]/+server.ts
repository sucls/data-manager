import { error, json } from '@sveltejs/kit';
import { faker } from '@faker-js/faker/locale/zh_CN';
import type { PagerRecords } from '$lib/types/common';
import type { User } from '$lib/app-types';
import type { RequestHandler } from './$types';

export const prerender = false;

faker.seed(42);

function createUser(index = 0): User {
	const username = `user${String(index + 1).padStart(3, '0')}`;
	return {
		id: String(index + 1),
		username,
		name: faker.person.fullName(),
		phone:
			faker.helpers.arrayElement(['13', '14', '15', '16', '17', '18', '19']) +
			faker.string.numeric({ length: 9 }),
		email: faker.internet.email({ firstName: username }),
		role: faker.helpers.arrayElement(['管理员', '编辑', '访客']),
		status: faker.helpers.arrayElement(['active', 'inactive'])
	};
}

function createUsers(count = 35): User[] {
	return Array.from({ length: count }, (_, i) => createUser(i));
}

const users: User[] = createUsers();

export const POST: RequestHandler = async ({ request, params }) => {
	const body = await request.json();

	switch (params.action) {
		case 'findById':
			return json(findById(body));
		case 'findAll':
			return json(findAll(body));
		case 'findByPager':
			return json(findByPager(body));
		case 'save':
			return json(save(body));
		case 'update':
			return json(update(body));
		case 'deleteById':
			return json(deleteById(body));
		case 'deleteAll':
			return json(deleteAll(body));
		default:
			error(404, `Unknown action: ${params.action}`);
	}
};

function findById(body: { id: string | number }): User | null {
	return users.find((u) => u.id === String(body.id)) ?? null;
}

function findAll(body: { conditions?: Partial<User> }): User[] {
	return filterUsers(body.conditions ?? {});
}

function findByPager(body: {
	pageIndex: number;
	pageSize: number;
	conditions?: Partial<User>;
	orders?: Partial<User>;
}): PagerRecords<User> {
	const pageIndex = Math.max(1, body.pageIndex ?? 1);
	const pageSize = Math.max(1, body.pageSize ?? 10);
	const list = filterUsers(body.conditions ?? {});
	const total = list.length;
	const start = (pageIndex - 1) * pageSize;
	const records = list.slice(start, start + pageSize);
	return { total, records };
}

function save(body: Partial<User>): User {
	const user: User = {
		id: String(Date.now()),
		username: body.username ?? '',
		name: body.name ?? '',
		phone: body.phone ?? '',
		email: body.email ?? '',
		role: body.role ?? '编辑',
		status: body.status ?? 'active'
	};
	users.unshift(user);
	return user;
}

function update(body: Partial<User>): User | null {
	const idx = users.findIndex((u) => u.id === body.id);
	if (idx === -1) return null;
	users[idx] = { ...users[idx], ...body } as User;
	return users[idx];
}

function deleteById(body: { id: string | number }): number {
	const before = users.length;
	const id = String(body.id);
	for (let i = users.length - 1; i >= 0; i--) {
		if (users[i].id === id) users.splice(i, 1);
	}
	return before - users.length;
}

function deleteAll(body: { ids?: (string | number)[] }): number {
	const ids = (body.ids ?? []).map(String);
	if (ids.length === 0) return 0;
	const before = users.length;
	for (let i = users.length - 1; i >= 0; i--) {
		if (ids.includes(users[i].id)) users.splice(i, 1);
	}
	return before - users.length;
}

function filterUsers(conditions: Partial<User>): User[] {
	const username = conditions.username?.trim().toLowerCase();
	const name = conditions.name?.trim();
	const phone = conditions.phone?.trim();

	return users.filter((u) => {
		const matchUsername = !username || u.username.toLowerCase().includes(username);
		const matchName = !name || u.name.includes(name);
		const matchPhone = !phone || u.phone.includes(phone);
		return matchUsername && matchName && matchPhone;
	});
}
