<script lang="ts">
	import type { Snippet } from 'svelte';

	interface Props {
		open: boolean;
		title: string;
		children: Snippet;
	}

	let { open = $bindable(), title, children }: Props = $props();
	let dialog: HTMLDialogElement;
	const id = $props.id();

	$effect(() => {
		if (open && !dialog.open) dialog.showModal();
		else if (!open && dialog.open) dialog.close();
	});
</script>

<dialog
	bind:this={dialog}
	aria-labelledby={id}
	class="border-line bg-surface text-ink m-auto w-[calc(100%-2rem)] max-w-md rounded-md border p-0 shadow-xl backdrop:bg-black/50"
	onclose={() => (open = false)}
>
	<div class="p-6">
		<h2 {id} class="text-lg">{title}</h2>
		<div class="mt-2">{@render children()}</div>
	</div>
</dialog>
