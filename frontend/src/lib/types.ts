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

export interface Instalment {
	number: number;
	payment: number;
	principal: number;
	interest: number;
	balance: number;
}

export interface Quote {
	monthlyPayment: number;
	totalInterest: number;
	totalPayable: number;
	schedule: Instalment[];
}

export type ApplicationStatus = 'SUBMITTED' | 'UNDER_REVIEW' | 'APPROVED' | 'REJECTED' | 'WITHDRAWN';

export type EmploymentStatus =
	'EMPLOYED_FULL_TIME' | 'EMPLOYED_PART_TIME' | 'SELF_EMPLOYED' | 'RETIRED' | 'STUDENT' | 'UNEMPLOYED';

export interface ApplicationSummary {
	id: number;
	reference: string;
	productName: string;
	applicantName: string;
	amount: number;
	termMonths: number;
	monthlyPayment: number;
	status: ApplicationStatus;
	submittedAt: string;
}

export interface ApplicationDetail extends Omit<ApplicationSummary, 'applicantName'> {
	loanType: LoanType;
	purpose: string;
	annualRate: number;
	totalInterest: number;
	netMonthlyIncome: number;
	monthlyExpenses: number;
	existingRepayments: number;
	employmentStatus: EmploymentStatus;
	employerName: string | null;
	decisionNote: string | null;
	decidedAt: string | null;
	history: { status: ApplicationStatus; note: string | null; changedBy: string; changedAt: string }[];
}

export interface AdminApplicationDetail extends ApplicationDetail {
	review: { applicant: User; repaymentRatio: number; leftAfterCosts: number; concerns: string[] };
}

export interface AuditEntry {
	id: number;
	eventType: string;
	description: string;
	applicationId: number | null;
	createdAt: string;
	actorName: string | null;
	actorEmail: string | null;
}

export type DocumentType = 'NATIONAL_ID' | 'PROOF_OF_INCOME' | 'BANK_STATEMENT' | 'OTHER';

export interface LoanDocument {
	id: number;
	type: DocumentType;
	fileName: string;
	sizeBytes: number;
	status: 'WAITING' | 'ACCEPTED' | 'REJECTED';
	rejectReason: string | null;
	uploadedAt: string;
	checkedAt: string | null;
}
