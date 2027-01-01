import { loadPage } from '#lib/load.ts';
import { searchFrom } from '#lib/search.ts';
import type { ApplicationStatus, ApplicationSummary, Page } from '#lib/types.ts';

export const load = async ({ url }) => {
	const [applications, counts] = await Promise.all([
		loadPage<Page<ApplicationSummary>>(`/admin/applications${searchFrom(url, 'status', 'query')}`),
		loadPage<Partial<Record<ApplicationStatus, number>>>('/admin/applications/counts')
	]);
	return { applications, counts };
};
