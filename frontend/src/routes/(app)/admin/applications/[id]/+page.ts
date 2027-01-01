import { loadPage } from '#lib/load.ts';
import type { AdminApplicationDetail } from '#lib/types.ts';

export const load = async ({ params }) => ({
	application: await loadPage<AdminApplicationDetail>(`/admin/applications/${encodeURIComponent(params.id)}`)
});
