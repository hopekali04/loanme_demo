<script lang="ts">
	import type { HTMLInputAttributes } from 'svelte/elements';
	import { parseMoney } from '../format';

	let { value = $bindable(''), onblur, ...rest }: HTMLInputAttributes & { value?: string } = $props();

	function tidy() {
		const amount = parseMoney(value);
		if (amount !== null) value = amount.toLocaleString('en-GB', { maximumFractionDigits: 2 });
	}
</script>

<div class="relative">
	<span class="text-muted pointer-events-none absolute inset-y-0 left-3 flex items-center" aria-hidden="true">MK</span>
	<input
		{...rest}
		bind:value
		inputmode="decimal"
		autocomplete="off"
		class="control pl-11 tabular-nums"
		onblur={(event) => {
			tidy();
			onblur?.(event);
		}}
	/>
</div>
