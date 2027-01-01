import { redirect } from '@sveltejs/kit';
import { homeFor } from '#lib/navigation.ts';
import { session } from '#lib/session.svelte.ts';

export const load = async ({ url }) => {
	const user = await session.load();
	if (!user) redirect(307, `/login?next=${encodeURIComponent(url.pathname)}`);

	// The server enforces this too. Here it only keeps people out of pages that would fail for them.
	const shared = url.pathname.startsWith('/account');
	if (!shared && url.pathname.startsWith('/admin') !== user.admin) redirect(307, homeFor(user));
};
