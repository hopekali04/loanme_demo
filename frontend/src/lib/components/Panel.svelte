<script lang="ts">
	import type { Snippet } from 'svelte';

	interface Props {
		title?: string;
		description?: string;
		actions?: Snippet;
		/** Set for tables, which bring their own spacing. */
		flush?: boolean;
		children: Snippet;
	}

	let { title, description, actions, flush = false, children }: Props = $props();
</script>

<section class="border-line bg-surface rounded-md border">
	{#if title}
		<header class="border-line flex flex-wrap items-center justify-between gap-3 border-b px-5 py-3.5">
			<div>
				<h2>{title}</h2>
				{#if description}<p class="text-muted text-sm">{description}</p>{/if}
			</div>
			{@render actions?.()}
		</header>
	{/if}
	<div class={flush ? '' : 'p-5'}>{@render children()}</div>
</section>
