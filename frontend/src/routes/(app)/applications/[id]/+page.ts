import { hasLoan } from '#lib/labels.ts';
import { loadPage } from '#lib/load.ts';
import type { ApplicationDetail, Loan, LoanDocument } from '#lib/types.ts';

export const load = async ({ params }) => {
	const path = `/applications/${encodeURIComponent(params.id)}`;
	const [application, documents] = await Promise.all([
		loadPage<ApplicationDetail>(path),
		loadPage<LoanDocument[]>(`${path}/documents`)
	]);
	const loan = hasLoan(application.status) ? await loadPage<Loan>(`${path}/loan`) : null;
	return { application, documents, loan };
};
