import type { User } from './types';

export function homeFor(user: User) {
	return user.admin ? '/admin/applications' : '/overview';
}

/** Only follows paths inside this site, so a crafted link cannot send people elsewhere after sign-in. */
export function safeNext(next: string | null) {
	return next && /^\/(?![/\\])/.test(next) ? next : null;
}
