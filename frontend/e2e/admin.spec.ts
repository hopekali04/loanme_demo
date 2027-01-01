import { expect, test } from '@playwright/test';
import { apply, expectAccessible, signIn, signUp } from './support';

test('an administrator reviews and approves an application, and the borrower sees it', async ({ page, browser }) => {
	await signUp(page);
	const reference = await apply(page);

	const admin = await (await browser.newContext()).newPage();
	await signIn(admin, 'admin');
	await admin.getByRole('searchbox').fill(reference);
	await admin.getByRole('button', { name: 'Search' }).click();
	await admin.getByRole('link', { name: reference }).first().click();
	await admin.getByRole('button', { name: 'Start review' }).click();
	await admin.getByRole('button', { name: 'Approve' }).click();
	await admin.getByRole('dialog').getByLabel('Note').fill('Payslips checked.');
	await admin.getByRole('dialog').getByRole('button', { name: 'Approve' }).click();
	await expect(admin.getByText(`${reference} is approved`)).toBeVisible();

	await page.reload();
	await expect(page.getByText('Your loan is approved')).toBeVisible();
	await expect(page.getByText('Payslips checked.').first()).toBeVisible();
});

test('a rejection needs a reason', async ({ page, browser }) => {
	await signUp(page);
	const reference = await apply(page);

	const admin = await (await browser.newContext()).newPage();
	await signIn(admin, 'admin');
	await admin.goto(`/admin/applications?query=${reference}`);
	await admin.getByRole('link', { name: reference }).first().click();
	await admin.getByRole('button', { name: 'Start review' }).click();
	await admin.getByRole('button', { name: 'Reject' }).click();
	const dialog = admin.getByRole('dialog');
	await dialog.getByRole('button', { name: 'Reject' }).click();
	await expect(dialog.getByText('Give the applicant a reason')).toBeVisible();
	await expect(dialog.getByLabel('Reason')).toBeFocused();
	await dialog.getByLabel('Reason').fill('Send a recent payslip and apply again.');
	await dialog.getByRole('button', { name: 'Reject' }).click();
	await expect(admin.getByText(`${reference} is rejected`)).toBeVisible();
});

test('disabling an account signs the person out until it is enabled', async ({ page, browser }) => {
	const email = await signUp(page);

	const admin = await (await browser.newContext()).newPage();
	await signIn(admin, 'admin');
	await admin.goto(`/admin/users?query=${email}`);
	await admin.getByRole('button', { name: 'Disable Yankho Kamanga' }).first().click();
	await admin.getByRole('button', { name: 'Disable account' }).click();
	await expect(admin.getByText("Yankho's account is disabled")).toBeVisible();

	await page.goto('/applications');
	await expect(page).toHaveURL(/login/);

	await admin.getByRole('button', { name: 'Enable Yankho Kamanga' }).first().click();
	await expect(admin.getByText("Yankho's account is enabled")).toBeVisible();
});

test('borrowers cannot open admin pages', async ({ page }) => {
	await signUp(page);
	await page.goto('/admin/users');
	await expect(page).toHaveURL('/overview');
});

for (const path of ['/admin/applications', '/admin/applications/3', '/admin/applications/5', '/admin/applications/6', '/admin/loans', '/admin/users', '/admin/audit-log']) {
	test(`${path} is accessible`, async ({ page }) => {
		await signIn(page, 'admin');
		await page.goto(path);
		await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
		await expectAccessible(page);
	});
}
