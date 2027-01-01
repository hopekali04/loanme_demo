<script lang="ts">
	import CircleAlert from '@lucide/svelte/icons/circle-alert';
	import type { Snippet } from 'svelte';

	interface Control {
		id: string;
		'aria-describedby': string | undefined;
		'aria-invalid': boolean;
	}

	interface Props {
		label: string;
		hint?: string;
		error?: string;
		optional?: boolean;
		/** Spread the argument on the input so its label, hint and error are announced together. */
		children: Snippet<[Control]>;
	}

	let { label, hint, error, optional = false, children }: Props = $props();

	const id = $props.id();
	const describedBy = $derived(
		[hint && `${id}-hint`, error && `${id}-error`].filter(Boolean).join(' ') || undefined
	);
</script>

<div>
	<label for={id} class="mb-1 block font-medium">
		{label}{#if optional}<span class="text-muted ml-1 font-normal">(optional)</span>{/if}
	</label>
	{#if hint}<p id="{id}-hint" class="text-muted mb-1.5 text-sm">{hint}</p>{/if}
	{@render children({ id, 'aria-describedby': describedBy, 'aria-invalid': !!error })}
	{#if error}
		<p id="{id}-error" class="text-danger mt-1.5 flex items-start gap-1.5 text-sm">
			<CircleAlert class="mt-0.5 size-4 shrink-0" aria-hidden="true" />{error}
		</p>
	{/if}
</div>
