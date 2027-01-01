<script lang="ts">
	import { invalidateAll } from '$app/navigation';
	import { page } from '$app/state';
	import { toast } from 'svelte-sonner';
	import { api } from '#lib/api.ts';
	import Button from '#lib/components/Button.svelte';
	import Dialog from '#lib/components/Dialog.svelte';
	import EmptyState from '#lib/components/EmptyState.svelte';
	import PageHeader from '#lib/components/PageHeader.svelte';
	import Pagination from '#lib/components/Pagination.svelte';
	import Panel from '#lib/components/Panel.svelte';
	import SearchBox from '#lib/components/SearchBox.svelte';
	import { Form } from '#lib/form.svelte.ts';
	import { date } from '#lib/format.ts';
	import { session } from '#lib/session.svelte.ts';
	import type { User } from '#lib/types.ts';

	let { data } = $props();

	const form = new Form();
	const query = $derived(page.url.searchParams.get('query') ?? '');
	let chosen = $state<User>();
	let confirming = $state(false);

	async function setStatus(user: User, status: User['status']) {
		await form.send(async () => {
			await api.put(`/admin/users/${user.id}/status`, { status });
			toast.success(`${user.firstName}'s account is ${status === 'ACTIVE' ? 'enabled' : 'disabled'}`);
			await invalidateAll();
		});
		confirming = false;
	}
</script>

{#snippet state(user: User)}
	{#if user.status === 'DISABLED'}
		<span class="bg-danger-soft text-danger rounded px-2 py-0.5 text-sm font-medium">Disabled</span>
	{:else}
		<span class="bg-accent-soft text-accent rounded px-2 py-0.5 text-sm font-medium">Active</span>
	{/if}
{/snippet}

{#snippet action(user: User)}
	{#if user.id === session.user?.id}
		<span class="text-muted text-sm">This is you</span>
	{:else if user.status === 'ACTIVE'}
		<Button
			variant="secondary"
			aria-label="Disable {user.firstName} {user.lastName}"
			onclick={() => {
				chosen = user;
				confirming = true;
			}}>Disable</Button
		>
	{:else}
		<Button
			variant="secondary"
			aria-label="Enable {user.firstName} {user.lastName}"
			onclick={() => setStatus(user, 'ACTIVE')}>Enable</Button
		>
	{/if}
{/snippet}

<PageHeader title="Users">
	{#snippet actions()}<SearchBox label="Name or email" />{/snippet}
</PageHeader>

<Panel flush>
	{#if data.users.items.length > 0}
		<div class="overflow-hidden rounded-t-md">
			<table class="w-full text-left max-md:hidden">
				<thead class="bg-sunken text-muted text-sm">
					<tr>
						<th class="px-5 py-2.5 font-medium">Name</th>
						<th class="px-5 py-2.5 font-medium">Role</th>
						<th class="px-5 py-2.5 font-medium max-lg:hidden">Joined</th>
						<th class="px-5 py-2.5 font-medium">Last sign-in</th>
						<th class="px-5 py-2.5 font-medium">Status</th>
						<th class="px-5 py-2.5"><span class="sr-only">Action</span></th>
					</tr>
				</thead>
				<tbody class="divide-line divide-y">
					{#each data.users.items as user (user.id)}
						<tr>
							<td class="px-5 py-3">
								<span class="font-medium">{user.firstName} {user.lastName}</span>
								<span class="text-muted block text-sm break-all">{user.email}</span>
							</td>
							<td class="px-5 py-3">{user.admin ? 'Admin' : 'Borrower'}</td>
							<td class="px-5 py-3 whitespace-nowrap max-lg:hidden">{date(user.createdAt)}</td>
							<td class="px-5 py-3 whitespace-nowrap">{user.lastLoginAt ? date(user.lastLoginAt) : 'Never'}</td>
							<td class="px-5 py-3">{@render state(user)}</td>
							<td class="px-5 py-3 text-right">{@render action(user)}</td>
						</tr>
					{/each}
				</tbody>
			</table>
			<ul class="divide-line divide-y md:hidden">
				{#each data.users.items as user (user.id)}
					<li class="flex items-center justify-between gap-4 px-4 py-3.5">
						<div class="min-w-0">
							<p class="flex flex-wrap items-center gap-2 font-medium">
								{user.firstName}
								{user.lastName}{@render state(user)}
							</p>
							<p class="text-muted text-sm break-all">{user.email}</p>
						</div>
						<div class="shrink-0">{@render action(user)}</div>
					</li>
				{/each}
			</ul>
		</div>
		<Pagination data={data.users} noun="users" />
	{:else}
		<EmptyState title="No matches for “{query}”" text="Check the spelling, or search by email.">
			<Button href="/admin/users" variant="secondary">Clear search</Button>
		</EmptyState>
	{/if}
</Panel>

<Dialog bind:open={confirming} title="Disable {chosen?.firstName} {chosen?.lastName}?">
	<p class="text-muted">They are signed out now and cannot sign in again until you enable the account.</p>
	<div class="mt-6 flex flex-wrap justify-end gap-3">
		<Button variant="secondary" onclick={() => (confirming = false)}>Cancel</Button>
		<Button variant="danger" loading={form.sending} onclick={() => chosen && setStatus(chosen, 'DISABLED')}>
			Disable account
		</Button>
	</div>
</Dialog>
