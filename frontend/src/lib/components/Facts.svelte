<script lang="ts">
	let { items }: { items: { label: string; value: string | null }[] } = $props();
</script>

<dl class="grid gap-x-8 gap-y-4 sm:grid-cols-2">
	{#each items as item (item.label)}
		<div>
			<dt class="text-muted text-sm">{item.label}</dt>
			<dd class="break-words tabular-nums">{item.value || 'Not given'}</dd>
		</div>
	{/each}
</dl>
