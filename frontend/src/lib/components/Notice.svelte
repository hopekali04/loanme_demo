<script lang="ts">
	import CircleAlert from '@lucide/svelte/icons/circle-alert';
	import Info from '@lucide/svelte/icons/info';
	import TriangleAlert from '@lucide/svelte/icons/triangle-alert';
	import type { Snippet } from 'svelte';

	interface Props {
		tone?: 'info' | 'warning' | 'danger';
		title?: string;
		children: Snippet;
	}

	let { tone = 'info', title, children }: Props = $props();

	const looks = {
		info: { box: 'border-info/40 bg-info-soft', icon: 'text-info', Icon: Info },
		warning: { box: 'border-warning/40 bg-warning-soft', icon: 'text-warning', Icon: TriangleAlert },
		danger: { box: 'border-danger/40 bg-danger-soft', icon: 'text-danger', Icon: CircleAlert }
	};
	const look = $derived(looks[tone]);
</script>

<div class="flex gap-3 rounded-md border px-4 py-3 {look.box}" role={tone === 'danger' ? 'alert' : undefined}>
	<look.Icon class="mt-0.5 size-5 shrink-0 {look.icon}" aria-hidden="true" />
	<div class="min-w-0">
		{#if title}<p class="font-medium">{title}</p>{/if}
		{@render children()}
	</div>
</div>
