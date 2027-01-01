import { expect, test } from '@playwright/test';
import { apply, signIn, signUp } from './support';

test('a loan is paid out, a payment is recorded and then cancelled', async ({ page, browser }) => {
	await signUp(page);
	const reference = await apply(page);

	const admin = await (await browser.newContext()).newPage();
	await signIn(admin, 'admin');
	await admin.goto(`/admin/applications?query=${reference}`);
	await admin.getByRole('link', { name: reference }).first().click();
	await admin.getByRole('button', { name: 'Start review' }).click();
	await admin.getByRole('button', { name: 'Approve' }).click();
	await admin.getByRole('dialog').getByRole('button', { name: 'Approve' }).click();
	await admin.getByRole('button', { name: 'Record payout' }).click();
	await admin.getByRole('dialog').getByRole('button', { name: 'Record payout' }).click();
	await expect(admin.getByText(`The payout of ${reference} is recorded`)).toBeVisible();

	await admin.getByRole('button', { name: 'Record payment' }).click();
	const dialog = admin.getByRole('dialog');
	await expect(dialog.getByLabel('Amount received')).toHaveValue('90,415.88');
	await dialog.getByRole('button', { name: 'Record payment' }).click();
	await expect(dialog.getByText('Choose how it was paid')).toBeVisible();
	const receipt = crypto.randomUUID();
	await dialog.getByLabel('Paid by').selectOption('AIRTEL_MONEY');
	await dialog.getByLabel('Receipt or transaction number').fill(receipt);
	await dialog.getByRole('button', { name: 'Record payment' }).click();
	await expect(admin.getByText('MK90,415.88 is recorded')).toBeVisible();

	await page.goto('/overview');
	await expect(page.getByText('MK994,574.63 left to pay')).toBeVisible();
	await page.getByRole('link', { name: 'View repayments' }).click();
	await expect(page.getByText(receipt)).toBeVisible();

	await admin.getByRole('button', { name: `Cancel payment ${receipt}` }).click();
	await admin.getByRole('dialog').getByLabel('Reason').fill('Wrong loan');
	await admin.getByRole('dialog').getByRole('button', { name: 'Cancel payment' }).click();
	await expect(admin.getByText('Cancelled: Wrong loan')).toBeVisible();
	await page.reload();
	await expect(page.getByText('MK0.00 of MK1,084,990.51 repaid')).toBeVisible();
});
