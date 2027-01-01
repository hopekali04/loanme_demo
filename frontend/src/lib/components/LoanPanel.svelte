<script lang="ts">
	import ChevronRight from '@lucide/svelte/icons/chevron-right';
	import type { Snippet } from 'svelte';
	import { date, moneyExact } from '../format';
	import { paymentLabels } from '../labels';
	import type { Loan, Payment } from '../types';
	import Notice from './Notice.svelte';
	import Panel from './Panel.svelte';

	interface Props {
		loan: Loan;
		actions?: Snippet;
		paymentActions?: Snippet<[Payment]>;
	}

	let { loan, actions, paymentActions }: Props = $props();

	const share = $derived(Math.floor((loan.paid / loan.total) * 100));
	const states = {
		PAID: { label: 'Paid', look: 'text-accent' },
		OVERDUE: { label: 'Overdue', look: 'text-danger font-medium' },
		DUE: { label: 'Due', look: 'text-muted' }
	};
</script>

<Panel title="Repayments" description="Paid out {date(loan.paidOutOn)}" {actions} flush>
	<div class="space-y-5 p-5">
		{#if loan.overdue > 0 && loan.next}
			<Notice tone="warning" title="{moneyExact(loan.overdue)} is overdue">
				<p>The oldest payment was due on {date(loan.next.dueOn)}.</p>
			</Notice>
		{/if}
		<dl class="grid gap-4 tabular-nums sm:grid-cols-2">
			<div>
				<dt class="text-muted text-sm">Left to pay</dt>
				<dd class="text-2xl font-semibold">{moneyExact(loan.outstanding)}</dd>
			</div>
			<div>
				<dt class="text-muted text-sm">{loan.overdue > 0 ? 'Oldest unpaid instalment' : 'Next payment'}</dt>
				<dd>
					{#if loan.next}
						<span class="font-medium">{moneyExact(loan.next.amount)}</span>
						<span class="text-muted block">Due {date(loan.next.dueOn)}</span>
					{:else}
						<span class="font-medium">None. This loan is repaid</span>
					{/if}
				</dd>
			</div>
		</dl>
		<div>
			<progress
				class="bg-sunken [&::-moz-progress-bar]:bg-accent [&::-webkit-progress-bar]:bg-sunken [&::-webkit-progress-value]:bg-accent block h-2 w-full overflow-hidden rounded-full"
				value={loan.paid}
				max={loan.total}
				aria-label="Share repaid">{share}%</progress
			>
			<p class="text-muted mt-1.5 text-sm tabular-nums">
				{moneyExact(loan.paid)} of {moneyExact(loan.total)} repaid, {share}%
			</p>
		</div>
	</div>

	<details class="group border-line border-t">
		<summary class="hover:bg-sunken flex cursor-pointer list-none items-center gap-2 px-5 py-3.5 font-medium">
			<ChevronRight class="size-4 transition-transform group-open:rotate-90" aria-hidden="true" />
			Payment schedule, {loan.instalments.length} instalments
		</summary>
		<table class="w-full text-left tabular-nums">
			<thead class="bg-sunken text-muted text-sm">
				<tr>
					<th class="px-5 py-2.5 font-medium">Due</th>
					<th class="px-5 py-2.5 text-right font-medium">Instalment</th>
					<th class="px-5 py-2.5 text-right font-medium max-sm:hidden">Paid</th>
					<th class="px-5 py-2.5 font-medium">Status</th>
				</tr>
			</thead>
			<tbody class="divide-line divide-y">
				{#each loan.instalments as row (row.number)}
					<tr>
						<td class="px-5 py-2.5">{date(row.dueOn)}</td>
						<td class="px-5 py-2.5 text-right">{moneyExact(row.payment)}</td>
						<td class="px-5 py-2.5 text-right max-sm:hidden">{moneyExact(row.paid)}</td>
						<td class="px-5 py-2.5 {states[row.status].look}">{states[row.status].label}</td>
					</tr>
				{/each}
			</tbody>
		</table>
	</details>

	<div class="border-line border-t">
		<h3 class="px-5 pt-4 pb-1 font-semibold">Payments received</h3>
		{#if loan.payments.length > 0}
			<ul class="divide-line divide-y">
				{#each loan.payments as payment (payment.id)}
					<li class="flex flex-wrap items-center justify-between gap-3 px-5 py-3.5">
						<div class="min-w-0">
							<p class="font-medium tabular-nums {payment.cancelled ? 'text-muted line-through' : ''}">
								{moneyExact(payment.amount)}
							</p>
							<p class="text-muted text-sm break-words">
								{date(payment.paidOn)}, {paymentLabels[payment.method]}, {payment.reference}
								{#if payment.recordedBy}<span class="block">Recorded by {payment.recordedBy}</span>{/if}
							</p>
							{#if payment.cancelled}
								<p class="text-danger text-sm break-words">Cancelled: {payment.cancelReason}</p>
							{/if}
						</div>
						{#if !payment.cancelled}{@render paymentActions?.(payment)}{/if}
					</li>
				{/each}
			</ul>
		{:else}
			<p class="text-muted px-5 pb-5">No payments yet.</p>
		{/if}
	</div>
</Panel>
