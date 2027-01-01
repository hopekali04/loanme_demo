<script lang="ts">
	import { date, money, moneyExact, months } from '../format';
	import type { ApplicationSummary } from '../types';
	import StatusBadge from './StatusBadge.svelte';

	interface Props {
		items: ApplicationSummary[];
		base: string;
		showApplicant?: boolean;
	}

	let { items, base, showApplicant = false }: Props = $props();
</script>

<table class="w-full text-left max-md:hidden">
	<thead class="bg-sunken text-muted text-sm">
		<tr>
			<th class="px-5 py-2.5 font-medium">Reference</th>
			{#if showApplicant}<th class="px-5 py-2.5 font-medium">Applicant</th>{/if}
			<th class="px-5 py-2.5 font-medium">Loan</th>
			<th class="px-5 py-2.5 text-right font-medium">Amount</th>
			<th class="px-5 py-2.5 text-right font-medium max-lg:hidden">Monthly payment</th>
			<th class="px-5 py-2.5 font-medium">Submitted</th>
			<th class="px-5 py-2.5 font-medium">Status</th>
		</tr>
	</thead>
	<tbody class="divide-line divide-y">
		{#each items as item (item.id)}
			<!-- The link covers its row, so the whole row can be clicked and there is one tab stop. -->
			<tr class="hover:bg-sunken relative">
				<td class="px-5 py-3">
					<a href="{base}/{item.id}" class="text-accent font-medium tabular-nums after:absolute after:inset-0">
						{item.reference}
					</a>
				</td>
				{#if showApplicant}<td class="px-5 py-3">{item.applicantName}</td>{/if}
				<td class="px-5 py-3">{item.productName}<span class="text-muted block text-sm">{months(item.termMonths)}</span></td>
				<td class="px-5 py-3 text-right tabular-nums">{money(item.amount)}</td>
				<td class="px-5 py-3 text-right tabular-nums max-lg:hidden">{moneyExact(item.monthlyPayment)}</td>
				<td class="px-5 py-3 whitespace-nowrap">{date(item.submittedAt)}</td>
				<td class="px-5 py-3"><StatusBadge status={item.status} /></td>
			</tr>
		{/each}
	</tbody>
</table>

<ul class="divide-line divide-y md:hidden">
	{#each items as item (item.id)}
		<li>
			<a href="{base}/{item.id}" class="hover:bg-sunken block px-4 py-3.5">
				<span class="flex items-start justify-between gap-3">
					<span class="font-medium">{showApplicant ? item.applicantName : item.productName}</span>
					<StatusBadge status={item.status} />
				</span>
				<span class="mt-0.5 block tabular-nums">{money(item.amount)} over {months(item.termMonths)}</span>
				<span class="text-muted block text-sm">{item.reference}, {date(item.submittedAt)}</span>
			</a>
		</li>
	{/each}
</ul>
