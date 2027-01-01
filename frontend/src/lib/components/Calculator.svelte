<script lang="ts">
	import { toast } from 'svelte-sonner';
	import { api, ApiError } from '../api';
	import { termOptions } from '../application-form';
	import { money, moneyExact, months, parseMoney, percent } from '../format';
	import type { LoanProduct, LoanType, Quote } from '../types';
	import Button from './Button.svelte';
	import Field from './Field.svelte';
	import MoneyInput from './MoneyInput.svelte';
	import Panel from './Panel.svelte';

	let { products, applyHref }: { products: LoanProduct[]; applyHref: string } = $props();

	let loanType = $state<LoanType>('PERSONAL');
	let amountText = $state('1,000,000');
	let termMonths = $state(12);
	let quote = $state<Quote | null>(null);

	const product = $derived(products.find((candidate) => candidate.loanType === loanType)!);
	const terms = $derived(termOptions(product));
	const amount = $derived(parseMoney(amountText));
	const limits = $derived(`From ${money(product.minAmount)} to ${money(product.maxAmount)}`);
	const amountError = $derived(
		amount === null
			? 'Enter an amount in kwacha, such as 1,500,000'
			: amount < product.minAmount || amount > product.maxAmount
				? `Enter an amount ${limits.toLowerCase().replaceAll('mk', 'MK')}`
				: undefined
	);

	function chooseType() {
		if (!terms.includes(termMonths)) termMonths = terms.includes(12) ? 12 : terms[0];
	}

	// Waits for a pause in typing, and ignores answers that arrive after the inputs have changed.
	$effect(() => {
		if (amountError) {
			quote = null;
			return;
		}
		const request = { loanType, amount, termMonths };
		let current = true;
		const timer = setTimeout(async () => {
			try {
				const result = await api.post<Quote>('/loans/calculate', request);
				if (current) quote = result;
			} catch (error) {
				if (current) toast.error(error instanceof ApiError ? error.message : 'The calculation failed. Try again.');
			}
		}, 250);
		return () => {
			current = false;
			clearTimeout(timer);
		};
	});
</script>

<div class="grid items-start gap-6 lg:grid-cols-[minmax(0,5fr)_minmax(0,7fr)]">
	<Panel title="Your loan">
		<div class="space-y-5">
			<Field label="Loan type">
				{#snippet children(control)}
					<select {...control} bind:value={loanType} onchange={chooseType} class="control">
						{#each products as option (option.loanType)}
							<option value={option.loanType}>{option.name}, {percent(option.annualRate)} a year</option>
						{/each}
					</select>
				{/snippet}
			</Field>
			<Field label="Amount" hint={limits} error={amountError}>
				{#snippet children(control)}<MoneyInput {...control} bind:value={amountText} />{/snippet}
			</Field>
			<Field label="Time to repay">
				{#snippet children(control)}
					<select {...control} bind:value={termMonths} class="control">
						{#each terms as term (term)}<option value={term}>{months(term)}</option>{/each}
					</select>
				{/snippet}
			</Field>
		</div>
	</Panel>

	<Panel title="What it costs">
		<div aria-live="polite">
			{#if quote && amount !== null}
				<p class="text-muted">Monthly payment</p>
				<p class="text-3xl leading-10 font-semibold tabular-nums">{moneyExact(quote.monthlyPayment)}</p>
				<dl class="border-line divide-line mt-4 divide-y border-y">
					<div class="flex justify-between gap-4 py-2.5">
						<dt class="text-muted">You borrow</dt>
						<dd class="tabular-nums">{moneyExact(amount)}</dd>
					</div>
					<div class="flex justify-between gap-4 py-2.5">
						<dt class="text-muted">Interest</dt>
						<dd class="tabular-nums">{moneyExact(quote.totalInterest)}</dd>
					</div>
					<div class="flex justify-between gap-4 py-2.5 font-medium">
						<dt>You repay in total</dt>
						<dd class="tabular-nums">{moneyExact(quote.totalPayable)}</dd>
					</div>
				</dl>
				<Button href="{applyHref}?type={loanType}&amount={amount}&term={termMonths}" class="mt-5 max-sm:w-full">
					Apply for this loan
				</Button>
			{:else}
				<p class="text-muted py-8">Enter an amount within the limits to see the cost.</p>
			{/if}
		</div>
	</Panel>
</div>

{#if quote}
	<div class="mt-6">
		<Panel title="Payment schedule" description="Interest falls each month as you repay the loan." flush>
			<!-- svelte-ignore a11y_no_noninteractive_tabindex: keyboard users need focus to scroll it -->
			<div class="max-h-[26rem] overflow-auto" role="region" aria-label="Payment schedule" tabindex="0">
				<table class="w-full text-right tabular-nums">
					<thead class="bg-sunken text-muted sticky top-0 text-sm">
						<tr>
							<th class="px-4 py-2.5 text-left font-medium sm:px-5">Month</th>
							<th class="px-4 py-2.5 font-medium sm:px-5">Payment</th>
							<th class="px-4 py-2.5 font-medium max-sm:hidden sm:px-5">Loan</th>
							<th class="px-4 py-2.5 font-medium max-sm:hidden sm:px-5">Interest</th>
							<th class="px-4 py-2.5 font-medium sm:px-5">Still owed</th>
						</tr>
					</thead>
					<tbody class="divide-line divide-y">
						{#each quote.schedule as row (row.number)}
							<tr>
								<td class="px-4 py-2 text-left sm:px-5">{row.number}</td>
								<td class="px-4 py-2 sm:px-5">{moneyExact(row.payment)}</td>
								<td class="px-4 py-2 max-sm:hidden sm:px-5">{moneyExact(row.principal)}</td>
								<td class="px-4 py-2 max-sm:hidden sm:px-5">{moneyExact(row.interest)}</td>
								<td class="px-4 py-2 sm:px-5">{moneyExact(row.balance)}</td>
							</tr>
						{/each}
					</tbody>
				</table>
			</div>
		</Panel>
	</div>
{/if}
