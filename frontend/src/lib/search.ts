/** Passes on only the named filters, so stray parameters in the address never reach the API. */
export function searchFrom(url: URL, ...names: string[]) {
	const search = new URLSearchParams();
	for (const name of names) {
		const value = url.searchParams.get(name);
		if (value) search.set(name, value);
	}
	const page = Number(url.searchParams.get('page'));
	if (Number.isInteger(page) && page > 0) search.set('page', String(page));
	return `?${search}`;
}
