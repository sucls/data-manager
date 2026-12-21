import { BaseServiceImpl } from '$lib/common/service';
import type { User } from '$lib/app-types';

class UserServiceImpl extends BaseServiceImpl<User> {
	constructor(url: string) {
		super(url);
	}
}

export default new UserServiceImpl('/auth/user');
