<script lang="ts">
	import ChevronLeft from '@lucide/svelte/icons/chevron-left';
	import type { Snippet } from 'svelte';

	interface Props {
		title: string;
		description?: string;
		back?: { href: string; label: string };
		badge?: Snippet;
		actions?: Snippet;
	}

	let { title, description, back, badge, actions }: Props = $props();
</script>

<svelte:head><title>{title} | LoanMe</title></svelte:head>

<div class="mb-6">
	{#if back}
		<a href={back.href} class="text-muted hover:text-ink -ml-1 mb-2 inline-flex items-center gap-0.5 text-sm font-medium">
			<ChevronLeft class="size-4" aria-hidden="true" />{back.label}
		</a>
	{/if}
	<div class="flex flex-wrap items-start justify-between gap-4">
		<div>
			<div class="flex flex-wrap items-center gap-3">
				<h1>{title}</h1>
				{@render badge?.()}
			</div>
			{#if description}<p class="text-muted mt-1">{description}</p>{/if}
		</div>
		{#if actions}<div class="flex flex-wrap gap-3 empty:hidden max-sm:w-full">{@render actions()}</div>{/if}
	</div>
</div>
