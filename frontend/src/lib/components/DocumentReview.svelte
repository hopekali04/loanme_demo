<script lang="ts">
	import { invalidateAll } from '$app/navigation';
	import { toast } from 'svelte-sonner';
	import { api } from '../api';
	import { Form } from '../form.svelte';
	import { documentLabels } from '../labels';
	import type { LoanDocument } from '../types';
	import Button from './Button.svelte';
	import Dialog from './Dialog.svelte';
	import DocumentList from './DocumentList.svelte';
	import EmptyState from './EmptyState.svelte';
	import Field from './Field.svelte';
	import Notice from './Notice.svelte';
	import Panel from './Panel.svelte';

	interface Props {
		documents: LoanDocument[];
		path: string;
		applicant: string;
		/** Documents can be checked only until the application is decided. */
		open: boolean;
	}

	let { documents, path, applicant, open }: Props = $props();

	const form = new Form();
	let chosen = $state<LoanDocument>();
	let rejecting = $state(false);
	let reason = $state('');

	const name = (document?: LoanDocument) => (document ? documentLabels[document.type] : '');

	async function accept(document: LoanDocument) {
		await form.send(async () => {
			await api.post(`${path}/${document.id}/accept`);
			toast.success(`${name(document)} is accepted`);
			await invalidateAll();
		});
	}

	async function reject(event: SubmitEvent) {
		event.preventDefault();
		await form.send(async () => {
			await api.post(`${path}/${chosen?.id}/reject`, { reason });
			rejecting = false;
			toast.success(`${name(chosen)} is rejected`);
			await invalidateAll();
		});
	}
</script>

<Panel title="Documents" flush>
	{#if documents.length > 0}
		<DocumentList {documents} {path}>
			{#snippet actions(document)}
				{#if open && document.status === 'WAITING'}
					<Button
						variant="secondary"
						aria-label="Reject {document.fileName}"
						onclick={() => {
							form.errors = {};
							form.problem = '';
							reason = '';
							chosen = document;
							rejecting = true;
						}}>Reject</Button
					>
					<Button
						variant="secondary"
						aria-label="Accept {document.fileName}"
						disabled={form.sending}
						onclick={() => accept(document)}>Accept</Button
					>
				{/if}
			{/snippet}
		</DocumentList>
	{:else}
		<EmptyState title="No documents" text="{applicant} has not uploaded anything for this application." />
	{/if}
</Panel>

<Dialog bind:open={rejecting} title="Reject {name(chosen).toLowerCase().replace('id', 'ID')}?">
	<form novalidate onsubmit={reject}>
		<p class="text-muted mb-4 break-all">{chosen?.fileName}</p>
		<Field label="Reason" hint="{applicant} reads this. Say what to send instead." error={form.errors.reason}>
			{#snippet children(control)}
				<textarea
					{...control}
					bind:value={reason}
					oninput={() => form.clear('reason')}
					rows="3"
					maxlength="500"
					class="control"
				></textarea>
			{/snippet}
		</Field>
		{#if form.problem}<div class="mt-4"><Notice tone="danger">{form.problem}</Notice></div>{/if}
		<div class="mt-6 flex flex-wrap justify-end gap-3">
			<Button variant="secondary" onclick={() => (rejecting = false)}>Cancel</Button>
			<Button type="submit" variant="danger" loading={form.sending}>Reject document</Button>
		</div>
	</form>
</Dialog>
