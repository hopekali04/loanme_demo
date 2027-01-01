<script lang="ts">
	import { page } from '$app/state';
	import ApplicationList from '#lib/components/ApplicationList.svelte';
	import Button from '#lib/components/Button.svelte';
	import EmptyState from '#lib/components/EmptyState.svelte';
	import FilterLink from '#lib/components/FilterLink.svelte';
	import PageHeader from '#lib/components/PageHeader.svelte';
	import Pagination from '#lib/components/Pagination.svelte';
	import Panel from '#lib/components/Panel.svelte';
	import SearchBox from '#lib/components/SearchBox.svelte';
	import { statusLabels } from '#lib/labels.ts';
	import type { ApplicationStatus } from '#lib/types.ts';

	let { data } = $props();

	const statuses = Object.keys(statusLabels) as ApplicationStatus[];
	const status = $derived(page.url.searchParams.get('status') ?? '');
	const query = $derived(page.url.searchParams.get('query') ?? '');
	const total = $derived(Object.values(data.counts).reduce((sum, count) => sum + count, 0));

	function href(next: string) {
		const search = new URLSearchParams();
		if (next) search.set('status', next);
		if (query) search.set('query', query);
		return `?${search}`;
	}
</script>

<PageHeader title="Applications">
	{#snippet actions()}<SearchBox label="Name, email or reference" keep={['status']} />{/snippet}
</PageHeader>

<Panel flush>
	<nav class="border-line flex overflow-x-auto border-b px-2" aria-label="Filter by status">
		<FilterLink href={href('')} label="All" active={status === ''} count={total} />
		{#each statuses as value (value)}
			<FilterLink
				href={href(value)}
				label={statusLabels[value]}
				active={status === value}
				count={data.counts[value] ?? 0}
			/>
		{/each}
	</nav>
	{#if data.applications.items.length > 0}
		<ApplicationList items={data.applications.items} base="/admin/applications" showApplicant />
		<Pagination data={data.applications} noun="applications" />
	{:else if query}
		<EmptyState title="No matches for “{query}”" text="Check the spelling, or search every status.">
			<Button href="/admin/applications" variant="secondary">Clear search</Button>
		</EmptyState>
	{:else}
		<EmptyState title="Nothing here" text="Applications appear here when they reach this status." />
	{/if}
</Panel>
