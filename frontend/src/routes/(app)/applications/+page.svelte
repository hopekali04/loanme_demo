<script lang="ts">
	import ApplicationList from '#lib/components/ApplicationList.svelte';
	import Button from '#lib/components/Button.svelte';
	import EmptyState from '#lib/components/EmptyState.svelte';
	import PageHeader from '#lib/components/PageHeader.svelte';
	import Pagination from '#lib/components/Pagination.svelte';
	import Panel from '#lib/components/Panel.svelte';

	let { data } = $props();
</script>

<PageHeader title="Applications">
	{#snippet actions()}<Button href="/applications/new">Apply for a loan</Button>{/snippet}
</PageHeader>

<Panel flush>
	{#if data.applications.items.length > 0}
		<div class="overflow-hidden rounded-t-md">
			<ApplicationList items={data.applications.items} base="/applications" />
		</div>
		<Pagination data={data.applications} noun="applications" />
	{:else}
		<EmptyState title="No applications yet" text="Loans you apply for are listed here with their status." />
	{/if}
</Panel>
