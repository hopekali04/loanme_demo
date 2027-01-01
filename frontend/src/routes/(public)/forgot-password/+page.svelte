<script lang="ts">
	import { toast } from 'svelte-sonner';
	import { api } from '#lib/api.ts';
	import Button from '#lib/components/Button.svelte';
	import Field from '#lib/components/Field.svelte';
	import Notice from '#lib/components/Notice.svelte';
	import { Form } from '#lib/form.svelte.ts';

	const form = new Form();
	let email = $state('');
	let sentTo = $state('');

	async function submit(event: SubmitEvent) {
		event.preventDefault();
		await form.send(async () => {
			await api.post('/auth/forgot-password', { email });
			sentTo = email;
			toast.success('Check your email');
		});
	}
</script>

<svelte:head><title>Reset your password | LoanMe</title></svelte:head>

<div class="mx-auto max-w-sm px-4 py-12 sm:py-16">
	{#if sentTo}
		<h1>Check your email</h1>
		<p class="mt-3">
			If <strong class="font-medium break-all">{sentTo}</strong> has an account, a reset link is on its way. It works for 30
			minutes.
		</p>
		<p class="text-muted mt-3">Nothing after a few minutes? Look in your spam folder, or try again.</p>
		<div class="mt-6"><Button variant="secondary" onclick={() => (sentTo = '')}>Try again</Button></div>
	{:else}
		<h1>Reset your password</h1>
		<p class="text-muted mt-2">We will email you a link to choose a new one.</p>
		<form class="mt-6 space-y-5" novalidate onsubmit={submit}>
			{#if form.problem}<Notice tone="danger">{form.problem}</Notice>{/if}
			<Field label="Email" error={form.errors.email}>
				{#snippet children(control)}
					<input
						{...control}
						bind:value={email}
						oninput={() => form.clear('email')}
						type="email"
						autocomplete="email"
						class="control"
					/>
				{/snippet}
			</Field>
			<Button type="submit" class="w-full" loading={form.sending}>Email me a link</Button>
		</form>
	{/if}
	<p class="mt-6"><a class="link" href="/login">Back to sign in</a></p>
</div>
