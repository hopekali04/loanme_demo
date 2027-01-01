import { expect, test } from '@playwright/test';
import { apply, expectAccessible, fillIncome, fillLoan, signIn, signUp } from './support';

test('a new borrower applies, follows the application and withdraws it', async ({ page }) => {
	await signUp(page);
	const reference = await apply(page);
	await expect(page.getByText(`${reference} is sent`)).toBeVisible();

	await page.getByRole('link', { name: 'Applications' }).first().click();
	await page.getByRole('link', { name: reference }).first().click();
	await page.getByRole('button', { name: 'Withdraw' }).click();
	await page.getByRole('dialog').getByRole('button', { name: 'Withdraw' }).click();
	await expect(page.getByText(`${reference} is withdrawn`)).toBeVisible();
	await expect(page.getByRole('button', { name: 'Withdraw' })).toHaveCount(0);
});

test('the form explains mistakes and keeps answers after a reload', async ({ page }) => {
	await signUp(page);
	await page.goto('/applications/new');
	await page.getByRole('button', { name: 'Continue' }).click();
	await expect(page.getByText('Choose a loan type', { exact: true }).last()).toBeVisible();
	await expect(page.getByLabel('Loan type')).toBeFocused();

	await fillLoan(page, '50');
	await expect(page.getByText('Enter an amount from MK100,000 to MK10,000,000')).toBeVisible();

	await page.reload();
	await expect(page.getByLabel('What is the loan for?')).toHaveValue('School fees');
});

test('a second application for the same loan type is refused before it is sent twice', async ({ page }) => {
	await signUp(page);
	await apply(page);
	await page.goto('/applications/new');
	await fillLoan(page);
	await fillIncome(page);
	await page.getByRole('button', { name: 'Send application' }).click();
	await expect(page.getByRole('alert')).toContainText('already have an open application');
});

test('the calculator carries its figures into the form', async ({ page }) => {
	await signUp(page);
	await page.getByRole('link', { name: 'Calculator' }).click();
	await expect(page.getByText('MK100,462.09').first()).toBeVisible();
	await page.getByRole('link', { name: 'Apply for this loan' }).click();
	await expect(page.getByLabel('How much do you need?')).toHaveValue('1,000,000');
	await expect(page.getByLabel('Time to repay')).toHaveValue('12');
});

test('signed-out visitors return to the page they asked for', async ({ page }) => {
	await page.goto('/applications');
	await expect(page).toHaveURL('/login?next=%2Fapplications');
	await page.getByLabel('Email').fill('borrower@loanme.test');
	await page.getByLabel('Password', { exact: true }).fill('demo-password');
	await page.getByRole('button', { name: 'Sign in' }).click();
	await expect(page).toHaveURL('/applications');
});

for (const path of ['/', '/login', '/register', '/forgot-password', '/reset-password#token', '/calculator']) {
	test(`${path} is accessible`, async ({ page }) => {
		await page.goto(path);
		await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
		await expectAccessible(page);
	});
}

for (const path of ['/overview', '/applications', '/applications/1', '/applications/3', '/applications/new', '/loan-calculator', '/account']) {
	test(`${path} is accessible`, async ({ page }) => {
		await signIn(page, 'borrower');
		await page.goto(path);
		await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
		await expectAccessible(page);
	});
}
