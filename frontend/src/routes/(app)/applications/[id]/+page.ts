import { loadPage } from '#lib/load.ts';
import type { ApplicationDetail } from '#lib/types.ts';

export const load = async ({ params }) => ({
	application: await loadPage<ApplicationDetail>(`/applications/${encodeURIComponent(params.id)}`)
});
