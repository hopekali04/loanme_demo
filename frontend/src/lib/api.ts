export class ApiError extends Error {
	constructor(
		readonly status: number,
		message: string,
		readonly fields: Record<string, string> = {}
	) {
		super(message);
	}
}

let onSignedOut = () => {};

/** Called when the server says the session has ended. */
export function handleSignedOut(callback: () => void) {
	onSignedOut = callback;
}

function csrfToken() {
	return document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]+)/)?.[1];
}

async function send<T>(method: string, path: string, body?: unknown): Promise<T> {
	const headers: Record<string, string> = { Accept: 'application/json' };
	if (method !== 'GET') {
		// The first write may happen before any response has set the token.
		if (!csrfToken()) await fetch('/api/loans/products');
		headers['X-XSRF-TOKEN'] = csrfToken() ?? '';
	}
	const isForm = body instanceof FormData;
	if (body !== undefined && !isForm) headers['Content-Type'] = 'application/json';

	let response: Response;
	try {
		response = await fetch(`/api${path}`, {
			method,
			headers,
			body: body === undefined ? undefined : isForm ? body : JSON.stringify(body)
		});
	} catch {
		throw new ApiError(0, 'We could not reach LoanMe. Check your connection and try again.');
	}

	if (!response.ok) {
		const problem = await response.json().catch(() => null);
		if (response.status === 401 && path !== '/auth/login') onSignedOut();
		throw new ApiError(
			response.status,
			problem?.detail ?? 'Something went wrong on our side. Try again in a moment.',
			problem?.errors
		);
	}
	const text = await response.text();
	return (text ? JSON.parse(text) : undefined) as T;
}

export const api = {
	get: <T>(path: string) => send<T>('GET', path),
	post: <T>(path: string, body?: unknown) => send<T>('POST', path, body),
	put: <T>(path: string, body?: unknown) => send<T>('PUT', path, body),
	delete: (path: string) => send<void>('DELETE', path)
};
