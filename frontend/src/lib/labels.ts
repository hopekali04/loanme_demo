import type { ApplicationStatus, DocumentType, EmploymentStatus, PaymentMethod } from './types';

export const statusLabels: Record<ApplicationStatus, string> = {
	SUBMITTED: 'Submitted',
	UNDER_REVIEW: 'Under review',
	APPROVED: 'Approved',
	REJECTED: 'Rejected',
	WITHDRAWN: 'Withdrawn',
	PAID_OUT: 'Paid out',
	REPAID: 'Repaid'
};

export const employmentLabels: Record<EmploymentStatus, string> = {
	EMPLOYED_FULL_TIME: 'Employed full time',
	EMPLOYED_PART_TIME: 'Employed part time',
	SELF_EMPLOYED: 'Self-employed',
	RETIRED: 'Retired',
	STUDENT: 'Student',
	UNEMPLOYED: 'Not employed'
};

export const documentLabels: Record<DocumentType, string> = {
	NATIONAL_ID: 'National ID',
	PROOF_OF_INCOME: 'Proof of income',
	BANK_STATEMENT: 'Bank statement',
	OTHER: 'Other document'
};

export const paymentLabels: Record<PaymentMethod, string> = {
	BANK_TRANSFER: 'Bank transfer',
	AIRTEL_MONEY: 'Airtel Money',
	TNM_MPAMBA: 'TNM Mpamba',
	CASH: 'Cash'
};

export const isOpen = (status: ApplicationStatus) => status === 'SUBMITTED' || status === 'UNDER_REVIEW';
export const hasLoan = (status: ApplicationStatus) => status === 'PAID_OUT' || status === 'REPAID';
export const hasEmployer = (status: EmploymentStatus | '') => status.startsWith('EMPLOYED');
