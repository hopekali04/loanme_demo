<script lang="ts">
	import { toast } from 'svelte-sonner';
	import { api } from '#lib/api.ts';
	import Button from '#lib/components/Button.svelte';
	import Field from '#lib/components/Field.svelte';
	import Panel from '#lib/components/Panel.svelte';
	import PasswordInput from '#lib/components/PasswordInput.svelte';
	import { Form } from '#lib/form.svelte.ts';
	import { session } from '#lib/session.svelte.ts';
	import { theme, type ThemeChoice } from '#lib/theme.svelte.ts';
	import type { User } from '#lib/types.ts';

	const profileForm = new Form();
	const passwordForm = new Form();
	const profile = $state({
		firstName: session.user?.firstName ?? '',
		lastName: session.user?.lastName ?? '',
		phoneNumber: session.user?.phoneNumber ?? ''
	});
	const passwords = $state({ currentPassword: '', newPassword: '' });
	const themes: { value: ThemeChoice; label: string }[] = [
		{ value: 'system', label: 'Match my device' },
		{ value: 'light', label: 'Light' },
		{ value: 'dark', label: 'Dark' }
	];

	function saveProfile(event: SubmitEvent) {
		event.preventDefault();
		return profileForm.send(async () => {
			session.set(await api.put<User>('/account', profile));
			toast.success('Your details are saved');
		});
	}

	function changePassword(event: SubmitEvent) {
		event.preventDefault();
		return passwordForm.send(async () => {
			await api.put('/account/password', passwords);
			passwords.currentPassword = '';
			passwords.newPassword = '';
			toast.success('Password changed. Other devices are signed out.');
		});
	}
</script>

<svelte:head><title>Account | LoanMe</title></svelte:head>

<h1 class="mb-6">Account</h1>

<div class="max-w-2xl space-y-6">
	<Panel title="Your details">
		<form class="space-y-5" novalidate onsubmit={saveProfile}>
			<div class="grid gap-5 sm:grid-cols-2">
				<Field label="First name" error={profileForm.errors.firstName}>
					{#snippet children(control)}
						<input
							{...control}
							bind:value={profile.firstName}
							oninput={() => profileForm.clear('firstName')}
							autocomplete="given-name"
							class="control"
						/>
					{/snippet}
				</Field>
				<Field label="Last name" error={profileForm.errors.lastName}>
					{#snippet children(control)}
						<input
							{...control}
							bind:value={profile.lastName}
							oninput={() => profileForm.clear('lastName')}
							autocomplete="family-name"
							class="control"
						/>
					{/snippet}
				</Field>
			</div>
			<Field label="Email" hint="You sign in with this address. It cannot be changed here.">
				{#snippet children(control)}
					<input {...control} value={session.user?.email} disabled class="control" />
				{/snippet}
			</Field>
			<Field label="Phone number" optional hint="For example +265991234567" error={profileForm.errors.phoneNumber}>
				{#snippet children(control)}
					<input
						{...control}
						bind:value={profile.phoneNumber}
						oninput={() => profileForm.clear('phoneNumber')}
						type="tel"
						autocomplete="tel"
						class="control"
					/>
				{/snippet}
			</Field>
			<Button type="submit" loading={profileForm.sending}>Save details</Button>
		</form>
	</Panel>

	<Panel title="Password" description="Changing it signs you out on every other device.">
		<form class="space-y-5" novalidate onsubmit={changePassword}>
			<Field label="Current password" error={passwordForm.errors.currentPassword}>
				{#snippet children(control)}
					<PasswordInput
						{...control}
						bind:value={passwords.currentPassword}
						oninput={() => passwordForm.clear('currentPassword')}
						autocomplete="current-password"
					/>
				{/snippet}
			</Field>
			<Field label="New password" hint="At least 8 characters" error={passwordForm.errors.newPassword}>
				{#snippet children(control)}
					<PasswordInput
						{...control}
						bind:value={passwords.newPassword}
						oninput={() => passwordForm.clear('newPassword')}
						autocomplete="new-password"
					/>
				{/snippet}
			</Field>
			<Button type="submit" loading={passwordForm.sending}>Change password</Button>
		</form>
	</Panel>

	<Panel title="Appearance">
		<fieldset>
			<legend class="sr-only">Colour theme</legend>
			<div class="flex flex-wrap gap-x-6 gap-y-3">
				{#each themes as option (option.value)}
					<label class="flex min-h-8 items-center gap-2.5">
						<input
							type="radio"
							name="theme"
							class="accent-accent size-4"
							checked={theme.choice === option.value}
							onchange={() => theme.set(option.value)}
						/>
						{option.label}
					</label>
				{/each}
			</div>
		</fieldset>
	</Panel>
</div>
