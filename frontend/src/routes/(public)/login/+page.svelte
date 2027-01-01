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
	import { homeFor, safeNext } from '#lib/navigation.ts';
	import { session } from '#lib/session.svelte.ts';
	import type { User } from '#lib/types.ts';

	const form = new Form();
	let email = $state('');
	let password = $state('');

	async function submit(event: SubmitEvent) {
		event.preventDefault();
		await form.send(async () => {
			const user = await api.post<User>('/auth/login', { email, password });
			session.set(user);
			toast.success(`Signed in as ${user.firstName}`);
			await goto(safeNext(page.url.searchParams.get('next')) ?? homeFor(user));
		});
	}
</script>

<svelte:head><title>Sign in | LoanMe</title></svelte:head>

<div class="mx-auto max-w-sm px-4 py-12 sm:py-16">
	<h1>Sign in</h1>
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
		<Field label="Password" error={form.errors.password}>
			{#snippet children(control)}
				<PasswordInput
					{...control}
					bind:value={password}
					oninput={() => form.clear('password')}
					autocomplete="current-password"
				/>
			{/snippet}
		</Field>
		<Button type="submit" class="w-full" loading={form.sending}>Sign in</Button>
	</form>
	<p class="mt-6"><a class="link" href="/forgot-password">Forgot your password?</a></p>
	<p class="text-muted mt-2">New to LoanMe? <a class="link" href="/register">Create an account</a></p>
</div>
