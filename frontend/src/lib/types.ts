export interface User {
	id: number;
	firstName: string;
	lastName: string;
	email: string;
	phoneNumber: string | null;
	status: 'ACTIVE' | 'DISABLED';
	admin: boolean;
	lastLoginAt: string | null;
	createdAt: string;
}

export type LoanType = 'PERSONAL' | 'BUSINESS' | 'AUTO' | 'EDUCATION' | 'HOME';

export interface LoanProduct {
	loanType: LoanType;
	name: string;
	description: string;
	annualRate: number;
	minAmount: number;
	maxAmount: number;
	minTermMonths: number;
	maxTermMonths: number;
}

export interface Page<T> {
	items: T[];
	page: number;
	size: number;
	totalItems: number;
	totalPages: number;
}
