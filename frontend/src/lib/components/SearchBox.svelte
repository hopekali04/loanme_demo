<script lang="ts">
	import Search from '@lucide/svelte/icons/search';
	import { page } from '$app/state';
	import Button from './Button.svelte';

	interface Props {
		label: string;
		/** Other filters in the address that a new search should keep. */
		keep?: string[];
	}

	let { label, keep = [] }: Props = $props();

	const query = $derived(page.url.searchParams.get('query') ?? '');
	const kept = $derived(
		keep.flatMap((name) => {
			const value = page.url.searchParams.get(name);
			return value ? [{ name, value }] : [];
		})
	);
</script>

<form role="search" class="flex w-full gap-2" data-sveltekit-keepfocus>
	{#each kept as { name, value } (name)}<input type="hidden" {name} {value} />{/each}
	<div class="relative min-w-0 flex-1 sm:w-80 sm:flex-none">
		<Search class="text-muted pointer-events-none absolute top-1/2 left-3 size-4 -translate-y-1/2" aria-hidden="true" />
		<input type="search" name="query" value={query} aria-label={label} placeholder={label} maxlength="100" class="control pl-9" />
	</div>
	<Button type="submit" variant="secondary">Search</Button>
</form>
