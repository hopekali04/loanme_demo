<script lang="ts">
	import type { HTMLInputAttributes } from 'svelte/elements';

	let { value = $bindable(''), ...rest }: HTMLInputAttributes & { value?: string } = $props();
	let visible = $state(false);
</script>

<div class="relative">
	<input {...rest} bind:value type={visible ? 'text' : 'password'} class="control pr-16" />
	<button
		type="button"
		class="text-accent absolute inset-y-0 right-0 px-3 text-sm font-medium"
		aria-label={visible ? 'Hide password' : 'Show password'}
		onclick={() => (visible = !visible)}>{visible ? 'Hide' : 'Show'}</button
	>
</div>
