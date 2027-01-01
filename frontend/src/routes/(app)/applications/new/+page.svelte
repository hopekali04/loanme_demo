<script lang="ts">
	import Check from '@lucide/svelte/icons/check';
	import { goto } from '$app/navigation';
	import { page } from '$app/state';
	import { tick, untrack } from 'svelte';
	import { toast } from 'svelte-sonner';
	import { api } from '#lib/api.ts';
	import {
		checkIncome,
		checkLoan,
		emptyDraft,
		termOptions,
		toRequest,
		type Draft
	} from '#lib/application-form.ts';
	import Button from '#lib/components/Button.svelte';
	import Facts from '#lib/components/Facts.svelte';
	import Field from '#lib/components/Field.svelte';
	import MoneyInput from '#lib/components/MoneyInput.svelte';
	import Notice from '#lib/components/Notice.svelte';
	import PageHeader from '#lib/components/PageHeader.svelte';
	import Panel from '#lib/components/Panel.svelte';
	import { focusFirstError, Form } from '#lib/form.svelte.ts';
	import { money, moneyExact, months, parseMoney, percent } from '#lib/format.ts';
	import { employmentLabels, hasEmployer } from '#lib/labels.ts';
	import { session } from '#lib/session.svelte.ts';
	import type { ApplicationDetail, LoanType, Quote } from '#lib/types.ts';

	let { data } = $props();

	// Kept per person so a shared computer never shows someone else's answers.
	const storageKey = `loan-draft-${session.user?.id}`;
	const steps = ['Loan', 'Income', 'Check and send'];
	const form = new Form();

	const draft = $state<Draft>(untrack(startingDraft));
	let step = $state(0);
	let quote = $state<Quote | null>(null);
	let heading = $state<HTMLElement>();

	const product = $derived(data.products.find((candidate) => candidate.loanType === draft.loanType));
	const terms = $derived(product ? termOptions(product) : []);

	$effect(() => sessionStorage.setItem(storageKey, JSON.stringify(draft)));

	function startingDraft(): Draft {
		const saved = sessionStorage.getItem(storageKey);
		const start: Draft = saved ? { ...emptyDraft, ...JSON.parse(saved) } : { ...emptyDraft };
		const query = page.url.searchParams;
		const chosen = data.products.find((candidate) => candidate.loanType === query.get('type'));
		if (chosen) {
			start.loanType = chosen.loanType as LoanType;
			start.amount = Number(query.get('amount') ?? 0).toLocaleString('en-GB');
			start.termMonths = termOptions(chosen).includes(Number(query.get('term'))) ? query.get('term')! : '';
		}
		return start;
	}

	function chooseType() {
		form.clear('loanType');
		if (!terms.includes(Number(draft.termMonths))) draft.termMonths = '';
	}

	async function show(next: number) {
		step = next;
		await tick();
		heading?.focus();
		document.getElementById('content')?.scrollTo(0, 0);
	}

	async function next(event: SubmitEvent) {
		event.preventDefault();
		form.errors = step === 0 ? checkLoan(draft, product) : checkIncome(draft);
		if (Object.keys(form.errors).length > 0) return focusFirstError();
		if (step === 1) {
			const { loanType, amount, termMonths } = toRequest(draft);
			const priced = await form.send(async () => {
				quote = await api.post<Quote>('/loans/calculate', { loanType, amount, termMonths });
			});
			if (!priced) return;
		}
		await show(step + 1);
	}

	async function submit() {
		const sent = await form.send(async () => {
			const application = await api.post<ApplicationDetail>('/applications', toRequest(draft));
			sessionStorage.removeItem(storageKey);
			toast.success(`${application.reference} is sent. We will review it next.`);
			await goto(`/applications/${application.id}`, { replaceState: true });
		});
		// The server checks again. Take people back to the step that holds the first problem.
		if (!sent && Object.keys(form.errors).length > 0) {
			step = ['loanType', 'amount', 'termMonths', 'purpose'].some((field) => form.errors[field]) ? 0 : 1;
			await focusFirstError();
		}
	}
</script>

<PageHeader title="Apply for a loan" back={{ href: '/applications', label: 'Applications' }} />

<div class="max-w-2xl">
	<ol class="mb-6 flex flex-wrap gap-x-6 gap-y-2" aria-label="Steps">
		{#each steps as name, index (name)}
			<li
				class="flex items-center gap-2 font-medium {index === step ? 'text-ink' : 'text-muted'}"
				aria-current={index === step ? 'step' : undefined}
			>
				<span
					class="inline-flex size-6 items-center justify-center rounded-full border text-sm {index < step
						? 'border-accent bg-accent text-on-accent'
						: index === step
							? 'border-accent text-accent'
							: 'border-line-strong'}"
				>
					{#if index < step}<Check class="size-4" aria-label="Done" />{:else}{index + 1}{/if}
				</span>
				{name}
			</li>
		{/each}
	</ol>

	<h2 bind:this={heading} tabindex="-1" class="sr-only">Step {step + 1} of 3: {steps[step]}</h2>

	{#if step === 0}
		<Panel>
			<form class="space-y-5" novalidate onsubmit={next}>
				<Field label="Loan type" hint={product?.description} error={form.errors.loanType}>
					{#snippet children(control)}
						<select {...control} bind:value={draft.loanType} onchange={chooseType} class="control">
							<option value="" disabled>Choose a loan type</option>
							{#each data.products as option (option.loanType)}
								<option value={option.loanType}>{option.name}, {percent(option.annualRate)} a year</option>
							{/each}
						</select>
					{/snippet}
				</Field>
				<Field
					label="How much do you need?"
					hint={product && `From ${money(product.minAmount)} to ${money(product.maxAmount)}`}
					error={form.errors.amount}
				>
					{#snippet children(control)}
						<MoneyInput {...control} bind:value={draft.amount} oninput={() => form.clear('amount')} />
					{/snippet}
				</Field>
				<Field label="Time to repay" hint={product ? undefined : 'Choose a loan type first'} error={form.errors.termMonths}>
					{#snippet children(control)}
						<select
							{...control}
							bind:value={draft.termMonths}
							onchange={() => form.clear('termMonths')}
							disabled={!product}
							class="control"
						>
							<option value="" disabled>Choose a time</option>
							{#each terms as term (term)}<option value={String(term)}>{months(term)}</option>{/each}
						</select>
					{/snippet}
				</Field>
				<Field label="What is the loan for?" hint="One sentence is enough" error={form.errors.purpose}>
					{#snippet children(control)}
						<textarea
							{...control}
							bind:value={draft.purpose}
							oninput={() => form.clear('purpose')}
							rows="2"
							maxlength="200"
							class="control"
						></textarea>
					{/snippet}
				</Field>
				<Button type="submit">Continue</Button>
			</form>
		</Panel>
	{:else if step === 1}
		<Panel>
			<form class="space-y-5" novalidate onsubmit={next}>
				<Field label="Employment" error={form.errors.employmentStatus}>
					{#snippet children(control)}
						<select
							{...control}
							bind:value={draft.employmentStatus}
							onchange={() => form.clear('employmentStatus')}
							class="control"
						>
							<option value="" disabled>Choose one</option>
							{#each Object.entries(employmentLabels) as [value, label] (value)}<option {value}>{label}</option>{/each}
						</select>
					{/snippet}
				</Field>
				{#if hasEmployer(draft.employmentStatus)}
					<Field label="Employer" error={form.errors.employerName}>
						{#snippet children(control)}
							<input
								{...control}
								bind:value={draft.employerName}
								oninput={() => form.clear('employerName')}
								maxlength="100"
								autocomplete="organization"
								class="control"
							/>
						{/snippet}
					</Field>
				{/if}
				<Field label="Monthly take-home pay" hint="After tax and pension" error={form.errors.netMonthlyIncome}>
					{#snippet children(control)}
						<MoneyInput
							{...control}
							bind:value={draft.netMonthlyIncome}
							oninput={() => form.clear('netMonthlyIncome')}
						/>
					{/snippet}
				</Field>
				<Field label="Monthly expenses" hint="Rent, food, transport, school fees" error={form.errors.monthlyExpenses}>
					{#snippet children(control)}
						<MoneyInput {...control} bind:value={draft.monthlyExpenses} oninput={() => form.clear('monthlyExpenses')} />
					{/snippet}
				</Field>
				<Field
					label="Other loan repayments each month"
					hint="Enter 0 if you have none"
					error={form.errors.existingRepayments}
				>
					{#snippet children(control)}
						<MoneyInput
							{...control}
							bind:value={draft.existingRepayments}
							oninput={() => form.clear('existingRepayments')}
						/>
					{/snippet}
				</Field>
				<div class="flex flex-wrap gap-3">
					<Button variant="secondary" onclick={() => show(0)}>Back</Button>
					<Button type="submit" loading={form.sending}>Continue</Button>
				</div>
			</form>
		</Panel>
	{:else if quote && product && draft.employmentStatus}
		<div class="space-y-6">
			{#if form.problem}<Notice tone="danger">{form.problem}</Notice>{/if}
			<Panel title="Loan">
				{#snippet actions()}<Button variant="quiet" class="-mr-4" onclick={() => show(0)}>Change</Button>{/snippet}
				<Facts
					items={[
						{ label: 'Type', value: product.name },
						{ label: 'Purpose', value: draft.purpose },
						{ label: 'Amount', value: money(parseMoney(draft.amount) ?? 0) },
						{ label: 'Time to repay', value: months(Number(draft.termMonths)) },
						{ label: 'Yearly rate', value: percent(product.annualRate) },
						{ label: 'Monthly payment', value: moneyExact(quote.monthlyPayment) },
						{ label: 'Total interest', value: moneyExact(quote.totalInterest) },
						{ label: 'Total to repay', value: moneyExact(quote.totalPayable) }
					]}
				/>
			</Panel>
			<Panel title="Income">
				{#snippet actions()}<Button variant="quiet" class="-mr-4" onclick={() => show(1)}>Change</Button>{/snippet}
				<Facts
					items={[
						{ label: 'Employment', value: employmentLabels[draft.employmentStatus] },
						...(hasEmployer(draft.employmentStatus) ? [{ label: 'Employer', value: draft.employerName }] : []),
						{ label: 'Monthly take-home pay', value: money(parseMoney(draft.netMonthlyIncome) ?? 0) },
						{ label: 'Monthly expenses', value: money(parseMoney(draft.monthlyExpenses) ?? 0) },
						{ label: 'Other loan repayments', value: money(parseMoney(draft.existingRepayments) ?? 0) }
					]}
				/>
			</Panel>
			<div class="flex flex-wrap gap-3">
				<Button variant="secondary" onclick={() => show(1)}>Back</Button>
				<Button loading={form.sending} onclick={submit}>Send application</Button>
			</div>
		</div>
	{/if}
</div>
