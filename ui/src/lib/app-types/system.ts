export interface User {
	id: string;
	username: string;
	name: string;
	phone: string;
	email: string;
	role: string;
	status: 'active' | 'inactive';
}
