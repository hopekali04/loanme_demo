<script lang="ts">
	import { page } from '$app/state';
	import Button from '#lib/components/Button.svelte';
</script>

<svelte:head><title>{page.status === 404 ? 'Page not found' : 'Something went wrong'} | LoanMe</title></svelte:head>

<main class="mx-auto max-w-lg px-4 py-24">
	<p class="text-muted font-medium">Error {page.status}</p>
	<h1 class="mt-1">{page.status === 404 ? 'We could not find that page' : 'This page did not load'}</h1>
	<p class="text-muted mt-2 mb-6">
		{page.status === 404
			? 'The link may be old, or the address may have a typing mistake.'
			: (page.error?.message ?? 'Try again in a moment.')}
	</p>
	<Button href="/">Go to the start page</Button>
</main>
