<script lang="ts">
	import LoaderCircle from '@lucide/svelte/icons/loader-circle';
	import type { Snippet } from 'svelte';
	import type { HTMLAnchorAttributes, HTMLButtonAttributes } from 'svelte/elements';

	type Props = {
		variant?: 'primary' | 'secondary' | 'danger' | 'quiet';
		loading?: boolean;
		href?: string;
		children: Snippet;
	} & Omit<HTMLButtonAttributes, 'children'> &
		Pick<HTMLAnchorAttributes, 'download'>;

	let {
		variant = 'primary',
		loading = false,
		href,
		download,
		type = 'button',
		class: extra = '',
		disabled,
		children,
		...rest
	}: Props = $props();

	const looks = {
		primary: 'bg-accent text-on-accent hover:bg-accent-hover',
		secondary: 'border border-line-strong bg-surface text-ink hover:bg-sunken',
		danger: 'border border-danger text-danger hover:bg-danger-soft',
		quiet: 'text-accent hover:bg-accent-soft'
	};
	const classes = $derived(
		`inline-flex min-h-10 items-center justify-center gap-2 rounded px-4 py-2 font-medium transition-colors disabled:cursor-not-allowed disabled:opacity-60 ${looks[variant]} ${extra}`
	);
</script>

{#if href}
	<a {href} {download} class={classes}>{@render children()}</a>
{:else}
	<button {type} class={classes} disabled={disabled || loading} aria-busy={loading} {...rest}>
		{#if loading}<LoaderCircle class="size-4 animate-spin" aria-hidden="true" />{/if}
		{@render children()}
	</button>
{/if}
