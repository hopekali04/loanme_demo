import { expect, test } from '@playwright/test';
import { apply, signIn, signUp } from './support';

const pdf = { name: 'national-id.pdf', mimeType: 'application/pdf', buffer: Buffer.from('%PDF-1.4 sample') };

test('a document is uploaded, rejected with a reason and replaced', async ({ page, browser }) => {
	await signUp(page);
	const reference = await apply(page);

	await page.getByRole('button', { name: 'Upload' }).click();
	await expect(page.getByText('Choose what the document is')).toBeVisible();
	await page.getByLabel('File').setInputFiles({ ...pdf, name: 'national-id.docx' });
	await page.getByLabel('Document', { exact: true }).selectOption('NATIONAL_ID');
	await page.getByRole('button', { name: 'Upload' }).click();
	await expect(page.getByText('Choose a PDF, JPG or PNG file')).toBeVisible();

	await page.getByLabel('File').setInputFiles(pdf);
	await page.getByRole('button', { name: 'Upload' }).click();
	await expect(page.getByText('national-id.pdf is uploaded')).toBeVisible();

	const admin = await (await browser.newContext()).newPage();
	await signIn(admin, 'admin');
	await admin.goto(`/admin/applications?query=${reference}`);
	await admin.getByRole('link', { name: reference }).first().click();

	const download = admin.waitForEvent('download');
	await admin.getByRole('link', { name: 'national-id.pdf' }).click();
	expect((await download).suggestedFilename()).toBe('national-id.pdf');

	await admin.getByRole('button', { name: 'Reject national-id.pdf' }).click();
	await admin.getByRole('dialog').getByLabel('Reason').fill('The photo is blurred.');
	await admin.getByRole('dialog').getByRole('button', { name: 'Reject document' }).click();
	await expect(admin.getByText('National ID is rejected')).toBeVisible();

	await page.reload();
	await expect(page.getByText('The photo is blurred.')).toBeVisible();
	await page.getByRole('button', { name: 'Remove national-id.pdf' }).click();
	await page.getByRole('dialog').getByRole('button', { name: 'Remove' }).click();
	await expect(page.getByText('national-id.pdf is removed')).toBeVisible();
});
