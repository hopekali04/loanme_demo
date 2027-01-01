<script lang="ts">
	import { invalidateAll } from '$app/navigation';
	import { toast } from 'svelte-sonner';
	import { api } from '../api';
	import { fileProblem } from '../files';
	import { focusFirstError, Form } from '../form.svelte';
	import { documentLabels } from '../labels';
	import type { DocumentType } from '../types';
	import Button from './Button.svelte';
	import Field from './Field.svelte';
	import Notice from './Notice.svelte';

	let { path }: { path: string } = $props();

	const form = new Form();
	let type = $state<DocumentType | ''>('');
	let files = $state<FileList>();

	async function upload(event: SubmitEvent) {
		event.preventDefault();
		const file = files?.[0];
		const errors: Record<string, string> = {};
		if (!type) errors.type = 'Choose what the document is';
		const problem = fileProblem(file);
		if (problem) errors.file = problem;
		form.errors = errors;
		if (!file || !type || problem) return focusFirstError();

		const body = new FormData();
		body.set('type', type);
		body.set('file', file);
		await form.send(async () => {
			await api.post(path, body);
			toast.success(`${file.name} is uploaded`);
			type = '';
			files = new DataTransfer().files;
			await invalidateAll();
		});
	}
</script>

<form class="space-y-4 p-5" novalidate onsubmit={upload}>
	{#if form.problem}<Notice tone="danger">{form.problem}</Notice>{/if}
	<div class="grid gap-4 sm:grid-cols-2">
		<Field label="Document" hint="What the file shows" error={form.errors.type}>
			{#snippet children(control)}
				<select {...control} bind:value={type} onchange={() => form.clear('type')} class="control">
					<option value="" disabled>Choose one</option>
					{#each Object.entries(documentLabels) as [value, label] (value)}<option {value}>{label}</option>{/each}
				</select>
			{/snippet}
		</Field>
		<Field label="File" hint="PDF, JPG or PNG, up to 10 MB" error={form.errors.file}>
			{#snippet children(control)}
				<input
					{...control}
					type="file"
					accept=".pdf,.jpg,.jpeg,.png"
					bind:files
					onchange={() => form.clear('file')}
					class="control file:text-accent py-1.5 file:mr-3 file:border-0 file:bg-transparent file:p-0 file:leading-7 file:font-medium"
				/>
			{/snippet}
		</Field>
	</div>
	<Button type="submit" variant="secondary" loading={form.sending}>Upload</Button>
</form>
