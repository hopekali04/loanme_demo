import { error } from '@sveltejs/kit';
import { api, ApiError } from './api';

/** Fetches data for a page and sends failures to the error page with the server's wording. */
export async function loadPage<T>(path: string) {
	try {
		return await api.get<T>(path);
	} catch (problem) {
		if (problem instanceof ApiError) error(problem.status || 503, problem.message);
		throw problem;
	}
}
