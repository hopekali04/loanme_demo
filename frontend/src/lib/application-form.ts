import { parseMoney, money } from './format';
import { hasEmployer } from './labels';
import type { EmploymentStatus, LoanProduct, LoanType } from './types';

/** What the applicant has typed. Money stays as text until it is sent. */
export interface Draft {
	loanType: LoanType | '';
	amount: string;
	termMonths: string;
	purpose: string;
	employmentStatus: EmploymentStatus | '';
	employerName: string;
	netMonthlyIncome: string;
	monthlyExpenses: string;
	existingRepayments: string;
}

export const emptyDraft: Draft = {
	loanType: '',
	amount: '',
	termMonths: '',
	purpose: '',
	employmentStatus: '',
	employerName: '',
	netMonthlyIncome: '',
	monthlyExpenses: '',
	existingRepayments: ''
};

const COMMON_TERMS = [3, 6, 9, 12, 18, 24, 36, 48, 60, 84, 120, 180, 240];

export const termOptions = (product: LoanProduct) =>
	COMMON_TERMS.filter((term) => term >= product.minTermMonths && term <= product.maxTermMonths);

type Errors = Record<string, string>;

export function checkLoan(draft: Draft, product: LoanProduct | undefined): Errors {
	const errors: Errors = {};
	if (!product) errors.loanType = 'Choose a loan type';
	const amount = parseMoney(draft.amount);
	if (amount === null) errors.amount = 'Enter an amount in kwacha, such as 1,500,000';
	else if (product && (amount < product.minAmount || amount > product.maxAmount)) {
		errors.amount = `Enter an amount from ${money(product.minAmount)} to ${money(product.maxAmount)}`;
	}
	if (!draft.termMonths) errors.termMonths = 'Choose how long you need to repay';
	if (!draft.purpose.trim()) errors.purpose = 'Tell us what the loan is for';
	return errors;
}

export function checkIncome(draft: Draft): Errors {
	const errors: Errors = {};
	if (!draft.employmentStatus) errors.employmentStatus = 'Choose your employment status';
	if (hasEmployer(draft.employmentStatus) && !draft.employerName.trim()) {
		errors.employerName = "Enter your employer's name";
	}
	if (!parseMoney(draft.netMonthlyIncome)) errors.netMonthlyIncome = 'Enter your monthly take-home pay';
	if (parseMoney(draft.monthlyExpenses) === null) errors.monthlyExpenses = 'Enter your monthly expenses';
	if (parseMoney(draft.existingRepayments) === null) {
		errors.existingRepayments = 'Enter your other loan repayments, or 0 if you have none';
	}
	return errors;
}

export const toRequest = (draft: Draft) => ({
	...draft,
	termMonths: Number(draft.termMonths),
	employerName: hasEmployer(draft.employmentStatus) ? draft.employerName : null,
	amount: parseMoney(draft.amount),
	netMonthlyIncome: parseMoney(draft.netMonthlyIncome),
	monthlyExpenses: parseMoney(draft.monthlyExpenses),
	existingRepayments: parseMoney(draft.existingRepayments)
});
