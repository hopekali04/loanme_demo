import { describe, expect, it } from 'vitest';
import { safeNext } from './navigation';

describe('safeNext', () => {
	it('keeps paths inside the site', () => {
		expect(safeNext('/applications/12?tab=history')).toBe('/applications/12?tab=history');
	});

	it.each([null, '', 'https://example.com', '//example.com', '/\\example.com', 'javascript:alert(1)'])(
		'refuses %s',
		(next) => expect(safeNext(next)).toBeNull()
	);
});
