import adapter from '@sveltejs/adapter-static';
import { sveltekit } from '@sveltejs/kit/vite';
import tailwindcss from '@tailwindcss/vite';
import { defineConfig } from 'vitest/config';

export default defineConfig({
	plugins: [
		tailwindcss(),
		sveltekit({
			adapter: adapter({ fallback: '200.html' }),
			csp: {
				mode: 'hash',
				directives: {
					'default-src': ['self'],
					'script-src': ['self'],
					'style-src': ['self', 'unsafe-inline'],
					'img-src': ['self', 'data:'],
					'base-uri': ['self'],
					'form-action': ['self']
				}
			}
		})
	],
	test: { include: ['src/**/*.test.ts'] },
	server: {
		port: 5173,
		// The API and the pages share an origin, in development and behind nginx alike.
		proxy: { '/api': process.env.API_URL ?? 'http://localhost:8080' }
	}
});
