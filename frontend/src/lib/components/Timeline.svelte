<script lang="ts">
	import { dateTime } from '../format';
	import { statusLabels } from '../labels';
	import type { ApplicationDetail } from '../types';

	let { history }: { history: ApplicationDetail['history'] } = $props();

	const newestFirst = $derived([...history].reverse());
</script>

<ol>
	{#each newestFirst as entry, index (entry.changedAt + entry.status)}
		<li class="relative pb-5 pl-6 last:pb-0">
			{#if index < newestFirst.length - 1}
				<span class="bg-line absolute top-3 bottom-[-6px] left-[5px] w-px" aria-hidden="true"></span>
			{/if}
			<span
				class="absolute top-1.5 left-0 size-[11px] rounded-full border-2 {index === 0
					? 'border-accent bg-accent'
					: 'border-line-strong bg-surface'}"
				aria-hidden="true"
			></span>
			<p class="font-medium">{statusLabels[entry.status]}</p>
			<p class="text-muted text-sm">{dateTime(entry.changedAt)} by {entry.changedBy === 'You' ? 'you' : entry.changedBy}</p>
			{#if entry.note}<p class="mt-1 text-sm break-words">{entry.note}</p>{/if}
		</li>
	{/each}
</ol>
