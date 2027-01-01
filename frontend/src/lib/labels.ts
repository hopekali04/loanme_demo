import type { ApplicationStatus, DocumentType, EmploymentStatus } from './types';

export const statusLabels: Record<ApplicationStatus, string> = {
	SUBMITTED: 'Submitted',
	UNDER_REVIEW: 'Under review',
	APPROVED: 'Approved',
	REJECTED: 'Rejected',
	WITHDRAWN: 'Withdrawn'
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

export const isOpen = (status: ApplicationStatus) => status === 'SUBMITTED' || status === 'UNDER_REVIEW';
export const hasEmployer = (status: EmploymentStatus | '') => status.startsWith('EMPLOYED');
