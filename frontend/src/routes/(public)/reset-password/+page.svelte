<script lang="ts">
	import { goto } from '$app/navigation';
	import { page } from '$app/state';
	import { toast } from 'svelte-sonner';
	import { api } from '#lib/api.ts';
	import Button from '#lib/components/Button.svelte';
	import Field from '#lib/components/Field.svelte';
	import Notice from '#lib/components/Notice.svelte';
	import PasswordInput from '#lib/components/PasswordInput.svelte';
	import { Form } from '#lib/form.svelte.ts';
	import { session } from '#lib/session.svelte.ts';

	const form = new Form();
	const token = $derived(page.url.hash.slice(1));
	let newPassword = $state('');

	async function submit(event: SubmitEvent) {
		event.preventDefault();
		await form.send(async () => {
			await api.post('/auth/reset-password', { token, newPassword });
			session.set(null);
			toast.success('Your password is changed. Sign in with the new one');
			await goto('/login', { replaceState: true });
		});
	}
</script>

<svelte:head><title>Choose a new password | LoanMe</title></svelte:head>

<div class="mx-auto max-w-sm px-4 py-12 sm:py-16">
	<h1>Choose a new password</h1>
	{#if token}
		<p class="text-muted mt-2">This signs you out on every device.</p>
		<form class="mt-6 space-y-5" novalidate onsubmit={submit}>
			{#if form.problem}<Notice tone="danger">{form.problem}</Notice>{/if}
			<Field label="New password" hint="At least 8 characters" error={form.errors.newPassword}>
				{#snippet children(control)}
					<PasswordInput
						{...control}
						bind:value={newPassword}
						oninput={() => form.clear('newPassword')}
						autocomplete="new-password"
					/>
				{/snippet}
			</Field>
			<Button type="submit" class="w-full" loading={form.sending}>Change password</Button>
		</form>
	{:else}
		<p class="mt-3">This link is not complete. Open it again from your email, or ask for a new one.</p>
	{/if}
	<p class="mt-6"><a class="link" href="/forgot-password">Ask for a new link</a></p>
</div>
