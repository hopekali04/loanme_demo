import AxeBuilder from '@axe-core/playwright';
import { expect, type Page } from '@playwright/test';

/** Creates a borrower, leaves them signed in and returns their email. */
export async function signUp(page: Page) {
	const email = `${crypto.randomUUID()}@example.com`;
	await page.goto('/register');
	await page.getByLabel('First name').fill('Yankho');
	await page.getByLabel('Last name').fill('Kamanga');
	await page.getByLabel('Email').fill(email);
	await page.getByLabel('Password', { exact: true }).fill('a-long-password');
	await page.getByRole('button', { name: 'Create account' }).click();
	await expect(page.getByRole('heading', { name: 'Hello, Yankho' })).toBeVisible();
	return email;
}

export async function signIn(page: Page, mailbox: string) {
	await page.goto('/login');
	await page.getByLabel('Email').fill(`${mailbox}@loanme.test`);
	await page.getByLabel('Password', { exact: true }).fill('demo-password');
	await page.getByRole('button', { name: 'Sign in' }).click();
	await expect(page).not.toHaveURL(/login/);
}

export async function fillLoan(page: Page, amount = '900000') {
	await page.getByLabel('Loan type').selectOption('PERSONAL');
	await page.getByLabel('How much do you need?').fill(amount);
	await page.getByLabel('Time to repay').selectOption('12');
	await page.getByLabel('What is the loan for?').fill('School fees');
	await page.getByRole('button', { name: 'Continue' }).click();
}

export async function fillIncome(page: Page) {
	await page.getByLabel('Employment').selectOption('SELF_EMPLOYED');
	await page.getByLabel('Monthly take-home pay').fill('780000');
	await page.getByLabel('Monthly expenses').fill('260000');
	await page.getByLabel('Other loan repayments').fill('0');
	await page.getByRole('button', { name: 'Continue' }).click();
}

/** Applies as the signed-in borrower and returns the new reference. */
export async function apply(page: Page) {
	await page.goto('/applications/new');
	await fillLoan(page);
	await fillIncome(page);
	await page.getByRole('button', { name: 'Send application' }).click();
	const heading = page.getByRole('heading', { name: /^LN-\d{6}$/ });
	await expect(heading).toBeVisible();
	return (await heading.textContent())!;
}

export async function expectAccessible(page: Page) {
	for (const colorScheme of ['light', 'dark'] as const) {
		await page.emulateMedia({ colorScheme, reducedMotion: 'reduce' });
		const { violations } = await new AxeBuilder({ page })
			.withTags(['wcag2a', 'wcag2aa', 'wcag21aa'])
			.exclude('[data-sonner-toaster]')
			.analyze();
		const summary = violations.map(({ id, nodes }) => `${id}: ${nodes.map((node) => node.target).join(', ')}`);
		expect(summary, `${page.url()} in ${colorScheme}`).toEqual([]);
	}
}
