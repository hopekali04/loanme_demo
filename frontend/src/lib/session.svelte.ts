import { api, ApiError } from './api';
import type { User } from './types';

let user = $state<User | null>(null);
let loaded = false;

export const session = {
	get user() {
		return user;
	},

	/** Asks the server once per page load, then answers from memory. */
	async load() {
		if (!loaded) {
			try {
				user = await api.get<User>('/account');
			} catch (error) {
				if (!(error instanceof ApiError && error.status === 401)) throw error;
				user = null;
			}
			loaded = true;
		}
		return user;
	},

	set(next: User | null) {
		user = next;
		loaded = true;
	}
};
