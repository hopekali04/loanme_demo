<script lang="ts">
	interface Props {
		href: string;
		label: string;
		active: boolean;
		count?: number;
	}

	let { href, label, active, count }: Props = $props();
</script>

<a
	{href}
	aria-current={active ? 'true' : undefined}
	class="flex items-center gap-2 border-b-2 px-3 py-3 font-medium whitespace-nowrap {active
		? 'border-accent text-accent'
		: 'text-muted hover:text-ink border-transparent'}"
>
	{label}
	{#if count !== undefined}<span class="bg-sunken text-muted rounded px-1.5 text-sm tabular-nums">{count}</span>{/if}
</a>
