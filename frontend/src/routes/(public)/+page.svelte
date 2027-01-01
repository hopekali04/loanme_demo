<script lang="ts">
	import Button from '#lib/components/Button.svelte';
	import { money, months, percent } from '#lib/format.ts';

	let { data } = $props();
</script>

<svelte:head>
	<title>LoanMe | Loans in kwacha</title>
	<meta name="description" content="Compare loan rates and limits in Malawi kwacha, apply online and follow your loan until it is repaid." />
</svelte:head>

<div class="mx-auto max-w-6xl px-4 sm:px-6">
	<section class="grid gap-10 py-12 md:grid-cols-[3fr_2fr] md:py-20">
		<div>
			<h1 class="max-w-xl text-3xl leading-10 md:text-[2.5rem] md:leading-[3rem]">
				Know what a loan costs before you apply
			</h1>
			<p class="text-muted mt-4 max-w-lg text-lg leading-7">
				See the monthly payment and total interest in kwacha, apply online, and follow your loan
				until it is repaid.
			</p>
			<div class="mt-7 flex flex-wrap gap-3">
				<Button href="/register">Create an account</Button>
				<Button href="/calculator" variant="secondary">Calculate a payment</Button>
			</div>
		</div>
		<div class="border-line md:border-l md:pl-10">
			<h2>What you will need</h2>
			<ul class="text-muted mt-3 list-disc space-y-2 pl-5">
				<li>Your monthly take-home pay</li>
				<li>Your monthly expenses and any other loan repayments</li>
				<li>Your employer's name, if you are employed</li>
				<li>Your national ID and proof of income, as photos or PDFs</li>
			</ul>
			<p class="text-muted mt-4">You see the full cost before you send anything.</p>
		</div>
	</section>

	<section class="pb-16" aria-labelledby="rates">
		<h2 id="rates" class="text-xl">Rates and limits</h2>
		<p class="text-muted mt-1 mb-4">Rates are yearly and charged on the balance you still owe.</p>
		<div class="border-line bg-surface overflow-x-auto rounded-md border">
			<table class="w-full text-left max-md:hidden">
				<thead class="bg-sunken text-muted text-sm">
					<tr>
						<th class="px-5 py-2.5 font-medium">Loan</th>
						<th class="px-5 py-2.5 font-medium">Yearly rate</th>
						<th class="px-5 py-2.5 font-medium">Amount</th>
						<th class="px-5 py-2.5 font-medium">Term</th>
					</tr>
				</thead>
				<tbody class="divide-line divide-y">
					{#each data.products as product (product.loanType)}
						<tr>
							<td class="px-5 py-3.5">
								<span class="font-medium">{product.name}</span>
								<span class="text-muted block text-sm">{product.description}</span>
							</td>
							<td class="px-5 py-3.5 tabular-nums">{percent(product.annualRate)}</td>
							<td class="px-5 py-3.5 tabular-nums">{money(product.minAmount)} to {money(product.maxAmount)}</td>
							<td class="px-5 py-3.5 tabular-nums">{months(product.minTermMonths)} to {months(product.maxTermMonths)}</td>
						</tr>
					{/each}
				</tbody>
			</table>
			<ul class="divide-line divide-y md:hidden">
				{#each data.products as product (product.loanType)}
					<li class="px-4 py-4">
						<div class="flex justify-between gap-4 font-medium">
							<span>{product.name}</span><span>{percent(product.annualRate)}</span>
						</div>
						<p class="text-muted text-sm">{product.description}</p>
						<p class="mt-1.5 text-sm">{money(product.minAmount)} to {money(product.maxAmount)}</p>
						<p class="text-sm">{months(product.minTermMonths)} to {months(product.maxTermMonths)}</p>
					</li>
				{/each}
			</ul>
		</div>
	</section>
</div>
