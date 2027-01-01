<script lang="ts">
	import { page } from '$app/state';
	import type { Page } from '../types';

	let { data, noun }: { data: Page<unknown>; noun: string } = $props();

	const first = $derived(data.page * data.size + 1);

	function href(target: number) {
		const query = new URLSearchParams(page.url.search);
		if (target === 0) query.delete('page');
		else query.set('page', String(target));
		return `?${query}`;
	}
</script>

{#snippet step(label: string, target: number, enabled: boolean)}
	{#if enabled}
		<a href={href(target)} class="border-line-strong hover:bg-sunken rounded border px-3 py-1.5 font-medium">{label}</a>
	{:else}
		<span class="border-line text-muted rounded border px-3 py-1.5" aria-disabled="true">{label}</span>
	{/if}
{/snippet}

<nav class="border-line flex flex-wrap items-center justify-between gap-3 border-t px-4 py-3 text-sm md:px-5" aria-label="Pages">
	<p class="text-muted tabular-nums">{first} to {first + data.items.length - 1} of {data.totalItems} {noun}</p>
	{#if data.totalPages > 1}
		<div class="flex gap-2">
			{@render step('Previous', data.page - 1, data.page > 0)}
			{@render step('Next', data.page + 1, data.page + 1 < data.totalPages)}
		</div>
	{/if}
</nav>
