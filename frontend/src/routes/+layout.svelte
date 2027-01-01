<script lang="ts">
	import '../app.css';
	import { goto } from '$app/navigation';
	import { navigating, page } from '$app/state';
	import { Toaster, toast } from 'svelte-sonner';
	import { handleSignedOut } from '#lib/api.ts';
	import { session } from '#lib/session.svelte.ts';
	import { theme } from '#lib/theme.svelte.ts';

	let { children } = $props();

	handleSignedOut(() => {
		if (!session.user) return;
		session.set(null);
		toast.info('Your session has ended. Sign in again to continue.');
		goto(`/login?next=${encodeURIComponent(page.url.pathname)}`);
	});
</script>

{#if navigating.to}
	<div class="progress bg-accent fixed inset-x-0 top-0 z-50 h-0.5" role="progressbar" aria-label="Loading page"></div>
{/if}
{@render children()}
<Toaster
	theme={theme.dark ? 'dark' : 'light'}
	position="bottom-right"
	richColors
	closeButton
	duration={5000}
	toastOptions={{ style: 'font-family: inherit; font-size: 0.9rem' }}
/>
