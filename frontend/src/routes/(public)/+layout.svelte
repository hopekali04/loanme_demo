<script lang="ts">
	import { onMount } from 'svelte';
	import { page } from '$app/state';
	import Logo from '#lib/components/Logo.svelte';
	import ThemeToggle from '#lib/components/ThemeToggle.svelte';
	import { homeFor } from '#lib/navigation.ts';
	import { session } from '#lib/session.svelte.ts';

	let { children } = $props();

	// Only decides which link to show, so a failure here is not worth reporting.
	onMount(() => void session.load().catch(() => {}));
</script>

<div class="flex min-h-screen flex-col">
	<a href="#content" class="bg-surface sr-only z-50 rounded px-4 py-2 focus:not-sr-only focus:absolute focus:m-2">
		Skip to content
	</a>
	<header class="bg-bar text-white">
		<div class="mx-auto flex h-14 max-w-6xl items-center justify-between px-4 sm:px-6">
			<a href="/" aria-label="LoanMe home" class="flex"><Logo /></a>
			<nav class="flex items-center gap-1" aria-label="Main">
				<a href="/calculator" class="rounded px-3 py-2 font-medium hover:bg-white/10">Calculator</a>
				<ThemeToggle />
				{#if session.user}
					<a href={homeFor(session.user)} class="rounded px-3 py-2 font-medium hover:bg-white/10">Open portal</a>
				{:else}
					{#if page.url.pathname !== '/login'}
						<a href="/login" class="rounded px-3 py-2 font-medium hover:bg-white/10">Sign in</a>
					{/if}
					{#if page.url.pathname !== '/register'}
						<a
							href="/register"
							class="ml-1 hidden rounded border border-white/50 px-3 py-1.5 font-medium hover:bg-white/10 sm:block"
							>Create account</a
						>
					{/if}
				{/if}
			</nav>
		</div>
	</header>
	<main id="content" class="flex-1">{@render children()}</main>
	<footer class="border-line text-muted border-t text-sm">
		<p class="mx-auto max-w-6xl px-4 py-5 sm:px-6">
			LoanMe is a demonstration project. It does not lend money or hold real accounts.
		</p>
	</footer>
</div>
