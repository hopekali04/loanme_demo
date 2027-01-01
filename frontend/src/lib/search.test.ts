import { expect, test } from 'vitest';
import { searchFrom } from './search';

const from = (search: string) => searchFrom(new URL(`https://loanme.test/admin/applications${search}`), 'status', 'query');

test('keeps the filters it was asked for and drops the rest', () => {
	expect(from('?status=SUBMITTED&query=tamanda+c&size=5000')).toBe('?status=SUBMITTED&query=tamanda+c');
});

test('ignores a page that is not a whole positive number', () => {
	expect(from('?page=2')).toBe('?page=2');
	for (const page of ['0', '-1', '1.5', 'last', '']) expect(from(`?page=${page}`)).toBe('?');
});
