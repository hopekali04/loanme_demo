import { loadPage } from '#lib/load.ts';
import type { ApplicationSummary, Page } from '#lib/types.ts';

export const load = async ({ url }) => ({
	applications: await loadPage<Page<ApplicationSummary>>(
		`/applications?page=${Number(url.searchParams.get('page')) || 0}`
	)
});
