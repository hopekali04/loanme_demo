import { loadPage } from '#lib/load.ts';
import { searchFrom } from '#lib/search.ts';
import type { Page, User } from '#lib/types.ts';

export const load = async ({ url }) => ({
	users: await loadPage<Page<User>>(`/admin/users${searchFrom(url, 'query')}`)
});
