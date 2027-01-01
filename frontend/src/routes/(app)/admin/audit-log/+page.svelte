<script lang="ts">
	import { page } from '$app/state';
	import Button from '#lib/components/Button.svelte';
	import EmptyState from '#lib/components/EmptyState.svelte';
	import PageHeader from '#lib/components/PageHeader.svelte';
	import Pagination from '#lib/components/Pagination.svelte';
	import Panel from '#lib/components/Panel.svelte';
	import SearchBox from '#lib/components/SearchBox.svelte';
	import { dateTime } from '#lib/format.ts';
	import type { AuditEntry } from '#lib/types.ts';

	let { data } = $props();

	const query = $derived(page.url.searchParams.get('query') ?? '');
</script>

{#snippet what(entry: AuditEntry)}
	{#if entry.applicationId}
		<a href="/admin/applications/{entry.applicationId}" class="link">{entry.description}</a>
	{:else}
		{entry.description}
	{/if}
{/snippet}

<PageHeader title="Audit log" description="Sign-ins, account changes and loan decisions. Entries cannot be edited here.">
	{#snippet actions()}<SearchBox label="Person, email or action" />{/snippet}
</PageHeader>

<Panel flush>
	{#if data.entries.items.length > 0}
		<div class="overflow-hidden rounded-t-md">
			<table class="w-full text-left max-md:hidden">
				<thead class="bg-sunken text-muted text-sm">
					<tr>
						<th class="w-52 px-5 py-2.5 font-medium">When</th>
						<th class="px-5 py-2.5 font-medium">Who</th>
						<th class="px-5 py-2.5 font-medium">What</th>
					</tr>
				</thead>
				<tbody class="divide-line divide-y">
					{#each data.entries.items as entry (entry.id)}
						<tr>
							<td class="px-5 py-2.5 whitespace-nowrap tabular-nums">{dateTime(entry.createdAt)}</td>
							<td class="px-5 py-2.5">
								{entry.actorName}<span class="text-muted block text-sm break-all">{entry.actorEmail}</span>
							</td>
							<td class="px-5 py-2.5 break-words">{@render what(entry)}</td>
						</tr>
					{/each}
				</tbody>
			</table>
			<ul class="divide-line divide-y md:hidden">
				{#each data.entries.items as entry (entry.id)}
					<li class="px-4 py-3">
						<p class="break-words">{@render what(entry)}</p>
						<p class="text-muted text-sm">{entry.actorName}, {dateTime(entry.createdAt)}</p>
					</li>
				{/each}
			</ul>
		</div>
		<Pagination data={data.entries} noun="entries" />
	{:else if query}
		<EmptyState title="No matches for “{query}”" text="Try a name, an email or a reference such as LN-000003.">
			<Button href="/admin/audit-log" variant="secondary">Clear search</Button>
		</EmptyState>
	{:else}
		<EmptyState title="Nothing recorded yet" text="Activity appears here as people use the portal." />
	{/if}
</Panel>
