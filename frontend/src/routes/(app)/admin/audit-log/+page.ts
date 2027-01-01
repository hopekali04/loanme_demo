import { loadPage } from '#lib/load.ts';
import { searchFrom } from '#lib/search.ts';
import type { AuditEntry, Page } from '#lib/types.ts';

export const load = async ({ url }) => ({
	entries: await loadPage<Page<AuditEntry>>(`/admin/audit-logs${searchFrom(url, 'query')}`)
});
