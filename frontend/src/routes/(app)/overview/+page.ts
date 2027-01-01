import { loadPage } from '#lib/load.ts';
import type { ApplicationSummary, Page } from '#lib/types.ts';

export const load = async () => ({
	applications: await loadPage<Page<ApplicationSummary>>('/applications?size=5')
});
