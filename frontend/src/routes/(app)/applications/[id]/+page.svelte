<script lang="ts">
	import { invalidateAll } from '$app/navigation';
	import { toast } from 'svelte-sonner';
	import { api } from '#lib/api.ts';
	import Button from '#lib/components/Button.svelte';
	import Dialog from '#lib/components/Dialog.svelte';
	import DocumentList from '#lib/components/DocumentList.svelte';
	import DocumentUpload from '#lib/components/DocumentUpload.svelte';
	import Facts from '#lib/components/Facts.svelte';
	import LoanPanel from '#lib/components/LoanPanel.svelte';
	import Notice from '#lib/components/Notice.svelte';
	import PageHeader from '#lib/components/PageHeader.svelte';
	import Panel from '#lib/components/Panel.svelte';
	import StatusBadge from '#lib/components/StatusBadge.svelte';
	import Timeline from '#lib/components/Timeline.svelte';
	import { Form } from '#lib/form.svelte.ts';
	import { money, moneyExact, months, percent } from '#lib/format.ts';
	import { documentLabels, employmentLabels, isOpen } from '#lib/labels.ts';
	import type { LoanDocument } from '#lib/types.ts';

	let { data } = $props();

	const application = $derived(data.application);
	const form = new Form();
	const documentsPath = $derived(`/applications/${application.id}/documents`);
	let confirming = $state(false);
	let removing = $state<LoanDocument>();
	let confirmingRemoval = $state(false);

	async function withdraw() {
		await form.send(async () => {
			await api.post(`/applications/${application.id}/withdraw`);
			toast.success(`${application.reference} is withdrawn`);
		});
		confirming = false;
		await invalidateAll();
	}

	async function remove() {
		const { id, fileName } = removing!;
		await form.send(async () => {
			await api.delete(`${documentsPath}/${id}`);
			toast.success(`${fileName} is removed`);
		});
		confirmingRemoval = false;
		await invalidateAll();
	}
</script>

<PageHeader title={application.reference} back={{ href: '/applications', label: 'Applications' }}>
	{#snippet badge()}<StatusBadge status={application.status} />{/snippet}
	{#snippet actions()}
		{#if isOpen(application.status)}
			<Button variant="danger" onclick={() => (confirming = true)}>Withdraw</Button>
		{/if}
	{/snippet}
</PageHeader>

<div class="grid items-start gap-6 lg:grid-cols-[minmax(0,2fr)_minmax(0,1fr)]">
	<div class="space-y-6">
		{#if application.status === 'APPROVED'}
			<Notice title="Your loan is approved">
				<p>{application.decisionNote ?? 'We will contact you about the next steps.'}</p>
			</Notice>
		{:else if application.status === 'REJECTED'}
			<Notice tone="warning" title="We could not approve this loan">
				<p>{application.decisionNote}</p>
			</Notice>
		{/if}

		{#if data.loan}<LoanPanel loan={data.loan} />{/if}

		{#if isOpen(application.status) || data.documents.length > 0}
			<Panel
				title="Documents"
				description={isOpen(application.status) ? 'The reviewer needs your national ID and a proof of income.' : undefined}
				flush
			>
				{#if data.documents.length > 0}
					<div class={isOpen(application.status) ? 'border-line border-b' : ''}>
						<DocumentList documents={data.documents} path={documentsPath}>
							{#snippet actions(document)}
								{#if isOpen(application.status) && document.status !== 'ACCEPTED'}
									<Button
										variant="secondary"
										aria-label="Remove {document.fileName}"
										onclick={() => {
											removing = document;
											confirmingRemoval = true;
										}}>Remove</Button
									>
								{/if}
							{/snippet}
						</DocumentList>
					</div>
				{/if}
				{#if isOpen(application.status)}<DocumentUpload path={documentsPath} />{/if}
			</Panel>
		{/if}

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

		<Panel title="Income you gave us">
			<Facts
				items={[
					{ label: 'Employment', value: employmentLabels[application.employmentStatus] },
					{ label: 'Employer', value: application.employerName },
					{ label: 'Monthly take-home pay', value: money(application.netMonthlyIncome) },
					{ label: 'Monthly expenses', value: money(application.monthlyExpenses) },
					{ label: 'Other loan repayments', value: money(application.existingRepayments) }
				]}
			/>
		</Panel>
	</div>

	<Panel title="Progress"><Timeline history={application.history} /></Panel>
</div>

<Dialog bind:open={confirming} title="Withdraw {application.reference}?">
	<p class="text-muted">We will stop reviewing it. This cannot be undone, but you can apply again.</p>
	<div class="mt-6 flex flex-wrap justify-end gap-3">
		<Button variant="secondary" onclick={() => (confirming = false)}>Keep application</Button>
		<Button variant="danger" loading={form.sending} onclick={withdraw}>Withdraw</Button>
	</div>
</Dialog>

<Dialog bind:open={confirmingRemoval} title="Remove this document?">
	<p class="text-muted break-all">
		{removing ? `${documentLabels[removing.type]}, ${removing.fileName}` : ''}
	</p>
	<div class="mt-6 flex flex-wrap justify-end gap-3">
		<Button variant="secondary" onclick={() => (confirmingRemoval = false)}>Keep document</Button>
		<Button variant="danger" loading={form.sending} onclick={remove}>Remove</Button>
	</div>
</Dialog>
