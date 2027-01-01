<script lang="ts">
	import Moon from '@lucide/svelte/icons/moon';
	import Sun from '@lucide/svelte/icons/sun';
	import { theme } from '../theme.svelte';
</script>

<button
	type="button"
	class="inline-flex size-10 items-center justify-center rounded text-white hover:bg-white/10"
	aria-label={theme.dark ? 'Switch to light mode' : 'Switch to dark mode'}
	title={theme.dark ? 'Light mode' : 'Dark mode'}
	onclick={() => theme.set(theme.dark ? 'light' : 'dark')}
>
	{#if theme.dark}<Sun class="size-5" aria-hidden="true" />{:else}<Moon class="size-5" aria-hidden="true" />{/if}
</button>
