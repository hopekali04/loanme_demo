import { loadPage } from '#lib/load.ts';
import { searchFrom } from '#lib/search.ts';
import type { ActiveLoan, Page } from '#lib/types.ts';

export const load = async ({ url }) => ({
	loans: await loadPage<Page<ActiveLoan>>(`/admin/loans${searchFrom(url, 'overdue', 'query')}`)
});
