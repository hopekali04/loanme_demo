import { loadPage } from '#lib/load.ts';
import type { ApplicationSummary, Loan, Page } from '#lib/types.ts';

export const load = async () => {
	const [applications, paidOut] = await Promise.all([
		loadPage<Page<ApplicationSummary>>('/applications?size=5'),
		loadPage<Page<ApplicationSummary>>('/applications?status=PAID_OUT')
	]);
	const loans = await Promise.all(
		paidOut.items.map(async (application) => ({
			application,
			loan: await loadPage<Loan>(`/applications/${application.id}/loan`)
		}))
	);
	return { applications, loans };
};
