<script lang="ts">
	import { afterNavigate, invalidateAll } from '$app/navigation';
	import { toast } from 'svelte-sonner';
	import { api } from '#lib/api.ts';
	import Button from '#lib/components/Button.svelte';
	import Dialog from '#lib/components/Dialog.svelte';
	import DocumentReview from '#lib/components/DocumentReview.svelte';
	import Facts from '#lib/components/Facts.svelte';
	import Field from '#lib/components/Field.svelte';
	import LoanRecords from '#lib/components/LoanRecords.svelte';
	import Notice from '#lib/components/Notice.svelte';
	import PageHeader from '#lib/components/PageHeader.svelte';
	import Panel from '#lib/components/Panel.svelte';
	import StatusBadge from '#lib/components/StatusBadge.svelte';
	import Timeline from '#lib/components/Timeline.svelte';
	import { Form } from '#lib/form.svelte.ts';
	import { date, money, moneyExact, months, percent, today } from '#lib/format.ts';
	import { employmentLabels, isOpen } from '#lib/labels.ts';

	let { data } = $props();

	const application = $derived(data.application);
	const review = $derived(application.review);
	const applicant = $derived(review.applicant);
	const form = new Form();

	let approving = $state(false);
	let rejecting = $state(false);
	let payingOut = $state(false);
	let paidOutOn = $state('');
	let note = $state('');
	let reason = $state('');

	// Going back keeps the filter and page the reviewer came from.
	let list = $state('/admin/applications');
	afterNavigate(({ from }) => {
		if (from?.url.pathname === '/admin/applications') list = from.url.pathname + from.url.search;
	});

	const costs = $derived([
		{ label: 'Take-home pay', value: application.netMonthlyIncome },
		{ label: 'Expenses', value: -application.monthlyExpenses },
		{ label: 'Other loan repayments', value: -application.existingRepayments },
		{ label: 'This loan', value: -application.monthlyPayment }
	]);

	// Rounded up, like the concern the server writes, so both show the same figure.
	const share = $derived(Math.ceil(Number((review.repaymentRatio * 100).toFixed(2))));

	const signed = (amount: number) => (amount < 0 ? `−${moneyExact(-amount)}` : moneyExact(amount));

	async function act(path: string, body: unknown, done: string) {
		await form.send(async () => {
			await api.post(`/admin/applications/${application.id}/${path}`, body);
			approving = rejecting = payingOut = false;
			toast.success(done);
			await invalidateAll();
		});
	}

	function decide(event: SubmitEvent, path: 'approve' | 'reject' | 'loan') {
		event.preventDefault();
		if (path === 'approve') act(path, { note }, `${application.reference} is approved`);
		else if (path === 'loan') act(path, { paidOutOn: paidOutOn || null }, `The payout of ${application.reference} is recorded`);
		else act(path, { reason }, `${application.reference} is rejected`);
	}

	function openDialog(which: 'approve' | 'reject' | 'payout') {
		form.errors = {};
		form.problem = '';
		if (which === 'approve') approving = true;
		else if (which === 'reject') rejecting = true;
		else {
			paidOutOn = today();
			payingOut = true;
		}
	}
</script>

<PageHeader
	title={application.reference}
	description="{applicant.firstName} {applicant.lastName}, {application.productName.toLowerCase()}"
	back={{ href: list, label: 'Applications' }}
>
	{#snippet badge()}<StatusBadge status={application.status} />{/snippet}
	{#snippet actions()}
		{#if application.status === 'SUBMITTED'}
			<Button loading={form.sending} onclick={() => act('review', undefined, `You are reviewing ${application.reference}`)}>
				Start review
			</Button>
		{:else if application.status === 'UNDER_REVIEW'}
			<Button variant="danger" onclick={() => openDialog('reject')}>Reject</Button>
			<Button onclick={() => openDialog('approve')}>Approve</Button>
		{:else if application.status === 'APPROVED'}
			<Button onclick={() => openDialog('payout')}>Record payout</Button>
		{/if}
	{/snippet}
</PageHeader>

<div class="grid items-start gap-6 lg:grid-cols-[minmax(0,2fr)_minmax(0,1fr)]">
	<div class="space-y-6">
		{#if isOpen(application.status) && review.concerns.length > 0}
			<Notice tone="warning" title="Check before you decide">
				<ul class="list-disc pl-5">
					{#each review.concerns as concern (concern)}<li>{concern}</li>{/each}
				</ul>
			</Notice>
		{/if}

		{#if data.loan}
			<LoanRecords loan={data.loan} path="/admin/applications/{application.id}/loan" />
		{/if}

		<Panel title="Monthly budget" description="From the figures the applicant gave">
			<dl class="tabular-nums">
				{#each costs as { label, value } (label)}
					<div class="border-line flex justify-between gap-4 border-b py-2.5 first:pt-0">
						<dt class="text-muted">{label}</dt>
						<dd>{signed(value)}</dd>
					</div>
				{/each}
				<div class="flex justify-between gap-4 py-2.5 font-semibold">
					<dt>Left each month</dt>
					<dd class={review.leftAfterCosts < 0 ? 'text-danger' : ''}>{signed(review.leftAfterCosts)}</dd>
				</div>
			</dl>
			<p class="text-muted mt-1 text-sm">
				Loan repayments would take {share}% of take-home pay. The limit is 30%.
			</p>
		</Panel>

		<DocumentReview
			documents={data.documents}
			path="/admin/applications/{application.id}/documents"
			applicant={applicant.firstName}
			open={isOpen(application.status)}
		/>

		<Panel title="Loan">
			<Facts
				items={[
					{ label: 'Type', value: application.productName },
					{ label: 'Purpose', value: application.purpose },
					{ label: 'Amount', value: money(application.amount) },
					{ label: 'Time to repay', value: months(application.termMonths) },
					{ label: 'Yearly rate', value: percent(application.annualRate) },
					{ label: 'Monthly payment', value: moneyExact(application.monthlyPayment) },
					{ label: 'Total interest', value: moneyExact(application.totalInterest) },
					{ label: 'Total to repay', value: moneyExact(application.amount + application.totalInterest) }
				]}
			/>
		</Panel>

		<Panel title="Applicant">
			<Facts
				items={[
					{ label: 'Name', value: `${applicant.firstName} ${applicant.lastName}` },
					{ label: 'Email', value: applicant.email },
					{ label: 'Phone', value: applicant.phoneNumber },
					{ label: 'Customer since', value: date(applicant.createdAt) },
					{ label: 'Employment', value: employmentLabels[application.employmentStatus] },
					{ label: 'Employer', value: application.employerName }
				]}
			/>
		</Panel>
	</div>

	<Panel title="Progress"><Timeline history={application.history} /></Panel>
</div>

<Dialog bind:open={approving} title="Approve {application.reference}?">
	<form novalidate onsubmit={(event) => decide(event, 'approve')}>
		<p class="text-muted mb-4">
			{applicant.firstName} will borrow {money(application.amount)} over {months(application.termMonths)}. You cannot undo
			this.
		</p>
		<Field label="Note" hint="{applicant.firstName} can read this" optional error={form.errors.note}>
			{#snippet children(control)}
				<textarea {...control} bind:value={note} oninput={() => form.clear('note')} rows="3" maxlength="500" class="control"
				></textarea>
			{/snippet}
		</Field>
		{#if form.problem}<div class="mt-4"><Notice tone="danger">{form.problem}</Notice></div>{/if}
		<div class="mt-6 flex flex-wrap justify-end gap-3">
			<Button variant="secondary" onclick={() => (approving = false)}>Cancel</Button>
			<Button type="submit" loading={form.sending}>Approve</Button>
		</div>
	</form>
</Dialog>

<Dialog bind:open={rejecting} title="Reject {application.reference}?">
	<form novalidate onsubmit={(event) => decide(event, 'reject')}>
		<p class="text-muted mb-4">You cannot undo this, but {applicant.firstName} can apply again.</p>
		<Field
			label="Reason"
			hint="{applicant.firstName} reads this. Say what would change the decision."
			error={form.errors.reason}
		>
			{#snippet children(control)}
				<textarea
					{...control}
					bind:value={reason}
					oninput={() => form.clear('reason')}
					rows="4"
					maxlength="500"
					class="control"
				></textarea>
			{/snippet}
		</Field>
		{#if form.problem}<div class="mt-4"><Notice tone="danger">{form.problem}</Notice></div>{/if}
		<div class="mt-6 flex flex-wrap justify-end gap-3">
			<Button variant="secondary" onclick={() => (rejecting = false)}>Cancel</Button>
			<Button type="submit" variant="danger" loading={form.sending}>Reject</Button>
		</div>
	</form>
</Dialog>

<Dialog bind:open={payingOut} title="Record the payout of {application.reference}">
	<form novalidate onsubmit={(event) => decide(event, 'loan')}>
		<p class="text-muted mb-4">
			Send {money(application.amount)} to {applicant.firstName} first. This only records it and starts the repayment schedule.
		</p>
		<Field label="Date the money was sent" error={form.errors.paidOutOn}>
			{#snippet children(control)}
				<input
					{...control}
					type="date"
					bind:value={paidOutOn}
					max={today()}
					oninput={() => form.clear('paidOutOn')}
					class="control"
				/>
			{/snippet}
		</Field>
		{#if form.problem}<div class="mt-4"><Notice tone="danger">{form.problem}</Notice></div>{/if}
		<div class="mt-6 flex flex-wrap justify-end gap-3">
			<Button variant="secondary" onclick={() => (payingOut = false)}>Cancel</Button>
			<Button type="submit" loading={form.sending}>Record payout</Button>
		</div>
	</form>
</Dialog>
