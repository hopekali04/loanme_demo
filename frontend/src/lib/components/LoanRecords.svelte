<script lang="ts">
	import { invalidateAll } from '$app/navigation';
	import { toast } from 'svelte-sonner';
	import { api } from '../api';
	import { focusFirstError, Form } from '../form.svelte';
	import { moneyExact, parseMoney, today } from '../format';
	import { paymentLabels } from '../labels';
	import type { Loan, Payment, PaymentMethod } from '../types';
	import Button from './Button.svelte';
	import Dialog from './Dialog.svelte';
	import Field from './Field.svelte';
	import LoanPanel from './LoanPanel.svelte';
	import MoneyInput from './MoneyInput.svelte';
	import Notice from './Notice.svelte';

	/** Lets administrators record and cancel payments. */
	let { loan, path }: { loan: Loan; path: string } = $props();

	const form = new Form();
	let recording = $state(false);
	let cancelling = $state(false);
	let chosen = $state<Payment>();
	let amount = $state('');
	let paidOn = $state('');
	let method = $state<PaymentMethod | ''>('');
	let reference = $state('');
	let reason = $state('');

	function reset() {
		form.errors = {};
		form.problem = '';
	}

	function startRecording() {
		reset();
		amount = loan.next ? loan.next.amount.toLocaleString('en-GB', { minimumFractionDigits: 2 }) : '';
		paidOn = today();
		method = '';
		reference = '';
		recording = true;
	}

	async function record(event: SubmitEvent) {
		event.preventDefault();
		const value = parseMoney(amount);
		if (value === null) {
			form.errors = { amount: 'Enter the amount received, such as 85,000' };
			return focusFirstError();
		}
		await form.send(async () => {
			await api.post(`${path}/payments`, { amount: value, paidOn: paidOn || null, method: method || null, reference });
			recording = false;
			toast.success(`${moneyExact(value)} is recorded`);
			await invalidateAll();
		});
	}

	async function cancel(event: SubmitEvent) {
		event.preventDefault();
		await form.send(async () => {
			await api.post(`${path}/payments/${chosen?.id}/cancel`, { reason });
			cancelling = false;
			toast.success('The payment is cancelled');
			await invalidateAll();
		});
	}
</script>

<LoanPanel {loan}>
	{#snippet actions()}
		{#if loan.outstanding > 0}<Button onclick={startRecording}>Record payment</Button>{/if}
	{/snippet}
	{#snippet paymentActions(payment)}
		<Button
			variant="secondary"
			aria-label="Cancel payment {payment.reference}"
			onclick={() => {
				reset();
				reason = '';
				chosen = payment;
				cancelling = true;
			}}>Cancel</Button
		>
	{/snippet}
</LoanPanel>

<Dialog bind:open={recording} title="Record a payment">
	<form class="mt-4 space-y-4" novalidate onsubmit={record}>
		<Field label="Amount received" hint="{moneyExact(loan.outstanding)} is left to pay" error={form.errors.amount}>
			{#snippet children(control)}
				<MoneyInput {...control} bind:value={amount} oninput={() => form.clear('amount')} />
			{/snippet}
		</Field>
		<Field label="Date received" error={form.errors.paidOn}>
			{#snippet children(control)}
				<input
					{...control}
					type="date"
					bind:value={paidOn}
					min={loan.paidOutOn}
					max={today()}
					oninput={() => form.clear('paidOn')}
					class="control"
				/>
			{/snippet}
		</Field>
		<Field label="Paid by" error={form.errors.method}>
			{#snippet children(control)}
				<select {...control} bind:value={method} onchange={() => form.clear('method')} class="control">
					<option value="" disabled>Choose one</option>
					{#each Object.entries(paymentLabels) as [value, label] (value)}<option {value}>{label}</option>{/each}
				</select>
			{/snippet}
		</Field>
		<Field label="Receipt or transaction number" error={form.errors.reference}>
			{#snippet children(control)}
				<input
					{...control}
					bind:value={reference}
					oninput={() => form.clear('reference')}
					maxlength="50"
					autocomplete="off"
					class="control"
				/>
			{/snippet}
		</Field>
		{#if form.problem}<Notice tone="danger">{form.problem}</Notice>{/if}
		<div class="flex flex-wrap justify-end gap-3 pt-2">
			<Button variant="secondary" onclick={() => (recording = false)}>Close</Button>
			<Button type="submit" loading={form.sending}>Record payment</Button>
		</div>
	</form>
</Dialog>

<Dialog bind:open={cancelling} title="Cancel this payment?">
	<form novalidate onsubmit={cancel}>
		<p class="text-muted mb-4">
			{chosen ? moneyExact(chosen.amount) : ''} goes back on the balance. The record stays, marked as cancelled.
		</p>
		<Field label="Reason" hint="The borrower can read this" error={form.errors.reason}>
			{#snippet children(control)}
				<input {...control} bind:value={reason} oninput={() => form.clear('reason')} maxlength="200" class="control" />
			{/snippet}
		</Field>
		{#if form.problem}<div class="mt-4"><Notice tone="danger">{form.problem}</Notice></div>{/if}
		<div class="mt-6 flex flex-wrap justify-end gap-3">
			<Button variant="secondary" onclick={() => (cancelling = false)}>Keep payment</Button>
			<Button type="submit" variant="danger" loading={form.sending}>Cancel payment</Button>
		</div>
	</form>
</Dialog>
