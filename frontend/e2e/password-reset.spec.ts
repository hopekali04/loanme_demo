import { expect, test } from '@playwright/test';
import { signUp } from './support';

const mailpit = process.env.MAILPIT_URL ?? 'http://localhost:8025';

test('a forgotten password is reset with the link from the email', async ({ page, request }) => {
	const email = await signUp(page);
	await page.getByRole('button', { name: 'Sign out' }).click();
	await page.getByRole('link', { name: 'Forgot your password?' }).click();
	await page.getByLabel('Email').fill(email);
	await page.getByRole('button', { name: 'Email me a link' }).click();
	await expect(page.getByRole('heading', { name: 'Check your email' })).toBeVisible();

	let link = '';
	await expect(async () => {
		const search = await request.get(`${mailpit}/api/v1/search`, { params: { query: `to:${email} subject:Reset` } });
		const { messages } = await search.json();
		const message = await (await request.get(`${mailpit}/api/v1/message/${messages[0].ID}`)).json();
		link = message.Text.match(/\/reset-password#\S+/)[0];
	}).toPass({ timeout: 15_000 });

	await page.goto(link);
	await page.getByLabel('New password').fill('another-long-password');
	await page.getByRole('button', { name: 'Change password' }).click();
	await expect(page).toHaveURL('/login');

	await page.getByLabel('Email').fill(email);
	await page.getByLabel('Password', { exact: true }).fill('another-long-password');
	await page.getByRole('button', { name: 'Sign in' }).click();
	await expect(page.getByRole('heading', { name: 'Hello, Yankho' })).toBeVisible();

	await page.goto(link);
	await page.getByLabel('New password').fill('yet-another-password');
	await page.getByRole('button', { name: 'Change password' }).click();
	await expect(page.getByRole('alert')).toContainText('expired or was already used');
});
