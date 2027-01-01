<script lang="ts">
	import FileText from '@lucide/svelte/icons/file-text';
	import type { Snippet } from 'svelte';
	import { date, fileSize } from '../format';
	import { documentLabels } from '../labels';
	import type { LoanDocument } from '../types';

	interface Props {
		documents: LoanDocument[];
		/** API path of this application's documents. */
		path: string;
		actions?: Snippet<[LoanDocument]>;
	}

	let { documents, path, actions }: Props = $props();

	const states = {
		WAITING: { label: 'Waiting for a check', look: 'bg-info-soft text-info' },
		ACCEPTED: { label: 'Accepted', look: 'bg-accent-soft text-accent' },
		REJECTED: { label: 'Rejected', look: 'bg-danger-soft text-danger' }
	};
</script>

<ul class="divide-line divide-y">
	{#each documents as document (document.id)}
		<li class="flex flex-wrap items-center justify-between gap-x-4 gap-y-3 px-5 py-4">
			<div class="flex min-w-0 flex-1 basis-64 gap-3">
				<FileText class="text-muted mt-0.5 size-5 shrink-0" aria-hidden="true" />
				<div class="min-w-0">
					<p class="flex flex-wrap items-center gap-x-2.5 gap-y-1 font-medium">
						{documentLabels[document.type]}
						<span class="rounded px-2 py-0.5 text-sm {states[document.status].look}">{states[document.status].label}</span>
					</p>
					<p class="text-sm break-all">
						<a href="/api{path}/{document.id}/file" download class="link">{document.fileName}</a>
					</p>
					<p class="text-muted text-sm">{fileSize(document.sizeBytes)}, added {date(document.uploadedAt)}</p>
					{#if document.rejectReason}<p class="text-danger mt-1 text-sm break-words">{document.rejectReason}</p>{/if}
				</div>
			</div>
			{#if actions}<div class="flex gap-2 max-sm:pl-8 empty:hidden">{@render actions(document)}</div>{/if}
		</li>
	{/each}
</ul>
