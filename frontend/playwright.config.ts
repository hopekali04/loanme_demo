import { defineConfig } from '@playwright/test';

/** Runs against a started stack with the demo profile on. See the README. */
export default defineConfig({
	testDir: 'e2e',
	fullyParallel: true,
	forbidOnly: !!process.env.CI,
	retries: process.env.CI ? 1 : 0,
	reporter: process.env.CI ? [['list'], ['html', { open: 'never' }]] : 'list',
	use: {
		baseURL: process.env.BASE_URL ?? 'http://localhost:3000',
		channel: process.env.BROWSER_CHANNEL,
		screenshot: 'only-on-failure',
		trace: 'retain-on-failure'
	}
});
