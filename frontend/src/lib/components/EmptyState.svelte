<script lang="ts">
	import type { Snippet } from 'svelte';

	let { title, text, children }: { title: string; text: string; children?: Snippet } = $props();
</script>

<div class="px-5 py-12 text-center">
	<p class="font-medium">{title}</p>
	<p class="text-muted mx-auto mt-1 max-w-sm">{text}</p>
	{#if children}<div class="mt-5">{@render children()}</div>{/if}
</div>
