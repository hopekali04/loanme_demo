<script lang="ts">
	import { statusLabels } from '../labels';
	import type { ApplicationStatus } from '../types';

	let { status }: { status: ApplicationStatus } = $props();

	const looks: Record<ApplicationStatus, string> = {
		SUBMITTED: 'bg-info-soft text-info',
		UNDER_REVIEW: 'bg-warning-soft text-warning',
		APPROVED: 'bg-accent-soft text-accent',
		REJECTED: 'bg-danger-soft text-danger',
		WITHDRAWN: 'bg-sunken text-muted',
		PAID_OUT: 'bg-accent text-on-accent',
		REPAID: 'bg-sunken text-ink'
	};
</script>

<span class="inline-block rounded px-2 py-0.5 text-sm font-medium whitespace-nowrap {looks[status]}">
	{statusLabels[status]}
</span>
