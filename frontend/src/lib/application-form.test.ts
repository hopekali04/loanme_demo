import { describe, expect, it } from 'vitest';
import { checkIncome, checkLoan, emptyDraft, termOptions, toRequest, type Draft } from './application-form';
import type { LoanProduct } from './types';

const personal: LoanProduct = {
	loanType: 'PERSONAL',
	name: 'Personal loan',
	description: '',
	annualRate: 36,
	minAmount: 100000,
	maxAmount: 10000000,
	minTermMonths: 3,
	maxTermMonths: 36
};

const complete: Draft = {
	loanType: 'PERSONAL',
	amount: '1,500,000',
	termMonths: '12',
	purpose: 'School fees',
	employmentStatus: 'EMPLOYED_FULL_TIME',
	employerName: 'Nico Holdings',
	netMonthlyIncome: '780,000',
	monthlyExpenses: '260,000',
	existingRepayments: '0'
};

describe('checkLoan', () => {
	it('lists everything missing from an empty form', () => {
		expect(Object.keys(checkLoan(emptyDraft, undefined))).toEqual(['loanType', 'amount', 'termMonths', 'purpose']);
	});

	it('explains the limits of the chosen product', () => {
		expect(checkLoan({ ...complete, amount: '50' }, personal).amount).toBe(
			'Enter an amount from MK100,000 to MK10,000,000'
		);
	});

	it('accepts a complete form', () => expect(checkLoan(complete, personal)).toEqual({}));
});

describe('checkIncome', () => {
	it('needs an employer only when employed', () => {
		const draft = { ...complete, employerName: '' };
		expect(checkIncome(draft)).toHaveProperty('employerName');
		expect(checkIncome({ ...draft, employmentStatus: 'SELF_EMPLOYED' })).toEqual({});
	});

	it('accepts zero repayments but not zero income', () => {
		expect(Object.keys(checkIncome({ ...complete, netMonthlyIncome: '0' }))).toEqual(['netMonthlyIncome']);
	});
});

it('offers only terms the product allows', () => {
	expect(termOptions(personal)).toEqual([3, 6, 9, 12, 18, 24, 36]);
});

it('sends numbers, and no employer for people without one', () => {
	expect(toRequest({ ...complete, employmentStatus: 'RETIRED' })).toMatchObject({
		amount: 1500000,
		termMonths: 12,
		employerName: null,
		existingRepayments: 0
	});
});
