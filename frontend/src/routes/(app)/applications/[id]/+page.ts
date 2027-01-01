import { loadPage } from '#lib/load.ts';
import type { ApplicationDetail, LoanDocument } from '#lib/types.ts';

export const load = async ({ params }) => {
	const path = `/applications/${encodeURIComponent(params.id)}`;
	const [application, documents] = await Promise.all([
		loadPage<ApplicationDetail>(path),
		loadPage<LoanDocument[]>(`${path}/documents`)
	]);
	return { application, documents };
};
