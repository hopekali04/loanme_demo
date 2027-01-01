<script lang="ts">
	import Banknote from '@lucide/svelte/icons/banknote';
	import Calculator from '@lucide/svelte/icons/calculator';
	import FileText from '@lucide/svelte/icons/file-text';
	import LayoutDashboard from '@lucide/svelte/icons/layout-dashboard';
	import LogOut from '@lucide/svelte/icons/log-out';
	import Menu from '@lucide/svelte/icons/menu';
	import ScrollText from '@lucide/svelte/icons/scroll-text';
	import UserRound from '@lucide/svelte/icons/user-round';
	import Users from '@lucide/svelte/icons/users';
	import X from '@lucide/svelte/icons/x';
	import { afterNavigate, goto } from '$app/navigation';
	import { page } from '$app/state';
	import { toast } from 'svelte-sonner';
	import { api, ApiError } from '#lib/api.ts';
	import Logo from '#lib/components/Logo.svelte';
	import ThemeToggle from '#lib/components/ThemeToggle.svelte';
	import { homeFor } from '#lib/navigation.ts';
	import { session } from '#lib/session.svelte.ts';

	let { children } = $props();
	let menu: HTMLDialogElement;

	const user = $derived(session.user);
	const account = { href: '/account', label: 'Account', icon: UserRound };
	const borrowerLinks = [
		{ href: '/overview', label: 'Overview', icon: LayoutDashboard },
		{ href: '/applications', label: 'Applications', icon: FileText },
		{ href: '/loan-calculator', label: 'Calculator', icon: Calculator },
		account
	];
	const adminLinks = [
		{ href: '/admin/applications', label: 'Applications', icon: FileText },
		{ href: '/admin/loans', label: 'Loans', icon: Banknote },
		{ href: '/admin/users', label: 'Users', icon: Users },
		{ href: '/admin/audit-log', label: 'Audit log', icon: ScrollText },
		account
	];
	const links = $derived(user?.admin ? adminLinks : borrowerLinks);

	const isActive = (href: string) => page.url.pathname === href || page.url.pathname.startsWith(`${href}/`);

	afterNavigate(() => menu?.close());

	async function signOut() {
		try {
			await api.post('/auth/logout');
		} catch (error) {
			toast.error(error instanceof ApiError ? error.message : 'You are still signed in. Try again.');
			return;
		}
		await goto('/login');
		session.set(null);
		toast.success('You are signed out');
	}
</script>

{#snippet navigation()}
	<nav aria-label="Portal" class="flex-1 space-y-0.5 p-3">
		{#each links as { href, label, icon: Icon } (href)}
			<a
				{href}
				aria-current={isActive(href) ? 'page' : undefined}
				class="flex min-h-10 items-center gap-3 rounded px-3 py-2 font-medium {isActive(href)
					? 'bg-accent-soft text-accent'
					: 'text-muted hover:bg-sunken hover:text-ink'}"
			>
				<Icon class="size-[18px]" aria-hidden="true" />{label}
			</a>
		{/each}
	</nav>
	{#if user}
		<div class="border-line border-t p-3">
			<div class="px-3 py-1.5">
				<p class="truncate font-medium">{user.firstName} {user.lastName}</p>
				<p class="text-muted truncate text-sm">{user.email}</p>
			</div>
			<button
				type="button"
				class="text-muted hover:bg-sunken hover:text-ink flex min-h-10 w-full items-center gap-3 rounded px-3 py-2 font-medium"
				onclick={signOut}
			>
				<LogOut class="size-[18px]" aria-hidden="true" />Sign out
			</button>
		</div>
	{/if}
{/snippet}

<div class="flex h-dvh flex-col">
	<a href="#content" class="bg-surface sr-only z-50 rounded px-4 py-2 focus:not-sr-only focus:absolute focus:m-2">
		Skip to content
	</a>
	<header class="bg-bar flex h-14 shrink-0 items-center justify-between px-2 text-white sm:px-4">
		<div class="flex items-center gap-1">
			<button
				type="button"
				class="inline-flex size-10 items-center justify-center rounded hover:bg-white/10 lg:hidden"
				aria-label="Open menu"
				onclick={() => menu.showModal()}
			>
				<Menu class="size-5" aria-hidden="true" />
			</button>
			<a href={user ? homeFor(user) : '/'} aria-label="LoanMe home" class="flex"><Logo /></a>
			{#if user?.admin}
				<span class="ml-3 border-l border-white/30 pl-3 text-sm text-white/85">Admin</span>
			{/if}
		</div>
		<ThemeToggle />
	</header>

	<div class="flex min-h-0 flex-1">
		<aside class="border-line bg-surface hidden w-60 shrink-0 flex-col border-r lg:flex">{@render navigation()}</aside>
		<main id="content" tabindex="-1" class="min-w-0 flex-1 overflow-y-auto focus:outline-none">
			<div class="mx-auto max-w-6xl px-4 py-6 sm:px-8 sm:py-8">{@render children()}</div>
		</main>
	</div>
</div>

<!-- A click on the dialog itself, rather than its contents, is a click on the backdrop. -->
<dialog
	bind:this={menu}
	aria-label="Menu"
	class="bg-surface text-ink m-0 h-dvh max-h-none w-72 max-w-[85vw] backdrop:bg-black/50"
	onclick={(event) => event.target === menu && menu.close()}
>
	<div class="flex h-full flex-col">
		<div class="border-line flex h-14 items-center justify-between border-b pr-2 pl-6 font-semibold">
			Menu
			<button
				type="button"
				class="hover:bg-sunken inline-flex size-10 items-center justify-center rounded"
				aria-label="Close menu"
				onclick={() => menu.close()}><X class="size-5" aria-hidden="true" /></button
			>
		</div>
		{@render navigation()}
	</div>
</dialog>
