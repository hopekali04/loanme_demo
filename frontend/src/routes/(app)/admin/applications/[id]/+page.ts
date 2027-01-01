import { loadPage } from '#lib/load.ts';
import type { AdminApplicationDetail, LoanDocument } from '#lib/types.ts';

export const load = async ({ params }) => {
	const path = `/admin/applications/${encodeURIComponent(params.id)}`;
	const [application, documents] = await Promise.all([
		loadPage<AdminApplicationDetail>(path),
		loadPage<LoanDocument[]>(`${path}/documents`)
	]);
	return { application, documents };
};
