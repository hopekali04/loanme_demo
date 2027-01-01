<script lang="ts">
	import { goto } from '$app/navigation';
	import { toast } from 'svelte-sonner';
	import { api } from '#lib/api.ts';
	import Button from '#lib/components/Button.svelte';
	import Field from '#lib/components/Field.svelte';
	import PasswordInput from '#lib/components/PasswordInput.svelte';
	import { Form } from '#lib/form.svelte.ts';
	import { homeFor } from '#lib/navigation.ts';
	import { session } from '#lib/session.svelte.ts';
	import type { User } from '#lib/types.ts';

	const form = new Form();
	const values = $state({ firstName: '', lastName: '', email: '', password: '' });

	async function submit(event: SubmitEvent) {
		event.preventDefault();
		await form.send(async () => {
			const user = await api.post<User>('/auth/register', values);
			session.set(user);
			toast.success('Your account is ready');
			await goto(homeFor(user));
		});
	}
</script>

<svelte:head><title>Create an account | LoanMe</title></svelte:head>

<div class="mx-auto max-w-md px-4 py-12 sm:py-16">
	<h1>Create an account</h1>
	<p class="text-muted mt-1">Use your name as it appears on your national ID.</p>
	<form class="mt-6 space-y-5" novalidate onsubmit={submit}>
		<div class="grid gap-5 sm:grid-cols-2">
			<Field label="First name" error={form.errors.firstName}>
				{#snippet children(control)}
					<input
						{...control}
						bind:value={values.firstName}
						oninput={() => form.clear('firstName')}
						autocomplete="given-name"
						class="control"
					/>
				{/snippet}
			</Field>
			<Field label="Last name" error={form.errors.lastName}>
				{#snippet children(control)}
					<input
						{...control}
						bind:value={values.lastName}
						oninput={() => form.clear('lastName')}
						autocomplete="family-name"
						class="control"
					/>
				{/snippet}
			</Field>
		</div>
		<Field label="Email" error={form.errors.email}>
			{#snippet children(control)}
				<input
					{...control}
					bind:value={values.email}
					oninput={() => form.clear('email')}
					type="email"
					autocomplete="email"
					class="control"
				/>
			{/snippet}
		</Field>
		<Field label="Password" hint="At least 8 characters" error={form.errors.password}>
			{#snippet children(control)}
				<PasswordInput
					{...control}
					bind:value={values.password}
					oninput={() => form.clear('password')}
					autocomplete="new-password"
				/>
			{/snippet}
		</Field>
		<Button type="submit" class="w-full" loading={form.sending}>Create account</Button>
	</form>
	<p class="text-muted mt-6">Already have an account? <a class="link" href="/login">Sign in</a></p>
</div>
