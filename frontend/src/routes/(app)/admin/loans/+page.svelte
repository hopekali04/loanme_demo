<script lang="ts">
	import { page } from '$app/state';
	import Button from '#lib/components/Button.svelte';
	import EmptyState from '#lib/components/EmptyState.svelte';
	import FilterLink from '#lib/components/FilterLink.svelte';
	import PageHeader from '#lib/components/PageHeader.svelte';
	import Pagination from '#lib/components/Pagination.svelte';
	import Panel from '#lib/components/Panel.svelte';
	import SearchBox from '#lib/components/SearchBox.svelte';
	import { date, moneyExact } from '#lib/format.ts';

	let { data } = $props();

	const query = $derived(page.url.searchParams.get('query') ?? '');
	const overdueOnly = $derived(page.url.searchParams.get('overdue') === 'true');

	const reference = (id: number) => `LN-${String(id).padStart(6, '0')}`;

	function href(overdue: boolean) {
		const search = new URLSearchParams();
		if (overdue) search.set('overdue', 'true');
		if (query) search.set('query', query);
		return `?${search}`;
	}
</script>

<PageHeader title="Loans" description="Paid out and not yet repaid. Most overdue first.">
	{#snippet actions()}<SearchBox label="Name, email or reference" keep={['overdue']} />{/snippet}
</PageHeader>

<Panel flush>
	<nav class="border-line flex border-b px-2" aria-label="Filter loans">
		<FilterLink href={href(false)} label="All" active={!overdueOnly} />
		<FilterLink href={href(true)} label="Overdue" active={overdueOnly} />
	</nav>
	{#if data.loans.items.length > 0}
		<table class="w-full text-left tabular-nums max-md:hidden">
			<thead class="bg-sunken text-muted text-sm">
				<tr>
					<th class="px-5 py-2.5 font-medium">Reference</th>
					<th class="px-5 py-2.5 font-medium">Borrower</th>
					<th class="px-5 py-2.5 text-right font-medium">Left to pay</th>
					<th class="px-5 py-2.5 text-right font-medium">Overdue</th>
					<th class="px-5 py-2.5 font-medium">Payment due</th>
				</tr>
			</thead>
			<tbody class="divide-line divide-y">
				{#each data.loans.items as loan (loan.id)}
					<tr class="hover:bg-sunken relative">
						<td class="px-5 py-3">
							<a href="/admin/applications/{loan.id}" class="text-accent font-medium after:absolute after:inset-0">
								{reference(loan.id)}
							</a>
						</td>
						<td class="px-5 py-3">
							{loan.borrowerName}<span class="text-muted block text-sm">{loan.productName}</span>
						</td>
						<td class="px-5 py-3 text-right">{moneyExact(loan.outstanding)}</td>
						<td class="px-5 py-3 text-right {loan.overdue > 0 ? 'text-danger font-medium' : 'text-muted'}">
							{loan.overdue > 0 ? moneyExact(loan.overdue) : 'None'}
						</td>
						<td class="px-5 py-3 whitespace-nowrap">{date(loan.nextDueOn)}</td>
					</tr>
				{/each}
			</tbody>
		</table>
		<ul class="divide-line divide-y md:hidden">
			{#each data.loans.items as loan (loan.id)}
				<li>
					<a href="/admin/applications/{loan.id}" class="hover:bg-sunken block px-4 py-3.5 tabular-nums">
						<span class="block font-medium">{loan.borrowerName}</span>
						<span class="block">{moneyExact(loan.outstanding)} left to pay</span>
						{#if loan.overdue > 0}
							<span class="text-danger block font-medium">{moneyExact(loan.overdue)} overdue</span>
						{/if}
						<span class="text-muted block text-sm">{reference(loan.id)}, due {date(loan.nextDueOn)}</span>
					</a>
				</li>
			{/each}
		</ul>
		<Pagination data={data.loans} noun="loans" />
	{:else if query}
		<EmptyState title="No matches for “{query}”" text="Check the spelling, or search all loans.">
			<Button href="/admin/loans" variant="secondary">Clear search</Button>
		</EmptyState>
	{:else if overdueOnly}
		<EmptyState title="Nothing is overdue" text="Every loan is paid up to today." />
	{:else}
		<EmptyState title="No loans yet" text="Record a payout on an approved application and it appears here." />
	{/if}
</Panel>
