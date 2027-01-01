<script lang="ts">
	import ApplicationList from '#lib/components/ApplicationList.svelte';
	import Button from '#lib/components/Button.svelte';
	import EmptyState from '#lib/components/EmptyState.svelte';
	import PageHeader from '#lib/components/PageHeader.svelte';
	import Panel from '#lib/components/Panel.svelte';
	import StatusBadge from '#lib/components/StatusBadge.svelte';
	import { date, money, moneyExact, months } from '#lib/format.ts';
	import { isOpen } from '#lib/labels.ts';
	import { session } from '#lib/session.svelte.ts';

	let { data } = $props();

	const open = $derived(data.applications.items.filter((application) => isOpen(application.status)));
</script>

<PageHeader title="Hello, {session.user?.firstName}">
	{#snippet actions()}
		<Button href="/loan-calculator" variant="secondary">Calculate a payment</Button>
		<Button href="/applications/new">Apply for a loan</Button>
	{/snippet}
</PageHeader>

<div class="space-y-6">
	{#if data.loans.length > 0}
		<Panel title="Your loans" flush>
			<ul class="divide-line divide-y">
				{#each data.loans as { application, loan } (application.id)}
					<li class="flex flex-wrap items-center justify-between gap-4 px-5 py-4">
						<div class="tabular-nums">
							<p class="font-medium">{application.productName}</p>
							<p class="mt-0.5">{moneyExact(loan.outstanding)} left to pay</p>
							{#if loan.overdue > 0}
								<p class="text-danger font-medium">{moneyExact(loan.overdue)} is overdue</p>
							{:else if loan.next}
								<p class="text-muted">{moneyExact(loan.next.amount)} due {date(loan.next.dueOn)}</p>
							{/if}
						</div>
						<Button href="/applications/{application.id}" variant="secondary">View repayments</Button>
					</li>
				{/each}
			</ul>
		</Panel>
	{/if}

	{#if open.length > 0}
		<Panel title="In progress" flush>
			<ul class="divide-line divide-y">
				{#each open as application (application.id)}
					<li class="flex flex-wrap items-center justify-between gap-4 px-5 py-4">
						<div>
							<p class="flex flex-wrap items-center gap-2.5 font-medium">
								{application.productName}<StatusBadge status={application.status} />
							</p>
							<p class="text-muted mt-0.5">
								{money(application.amount)} over {months(application.termMonths)}. Sent {date(application.submittedAt)}.
								{application.status === 'SUBMITTED'
									? 'Waiting for a reviewer.'
									: 'A reviewer is checking your details.'}
							</p>
						</div>
						<Button href="/applications/{application.id}" variant="secondary">View progress</Button>
					</li>
				{/each}
			</ul>
		</Panel>
	{/if}

	<Panel title="Recent applications" flush>
		{#snippet actions()}
			{#if data.applications.totalItems > 5}<a href="/applications" class="link">See all</a>{/if}
		{/snippet}
		{#if data.applications.items.length > 0}
			<ApplicationList items={data.applications.items} base="/applications" />
		{:else}
			<EmptyState title="You have not applied yet" text="Check what a loan costs first, or go straight to the form.">
				<Button href="/applications/new">Apply for a loan</Button>
			</EmptyState>
		{/if}
	</Panel>
</div>
