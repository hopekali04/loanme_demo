import { describe, expect, it } from 'vitest';
import { date, money, moneyExact, months, parseMoney, percent } from './format';

describe('money', () => {
	it('groups thousands', () => {
		expect(money(1500000)).toBe('MK1,500,000');
		expect(moneyExact(100462.09)).toBe('MK100,462.09');
	});
});

describe('parseMoney', () => {
	it.each([
		['1,500,000', 1500000],
		['MK 250000', 250000],
		['1 500 000.50', 1500000.5],
		['0', 0]
	])('reads %s', (text, expected) => expect(parseMoney(text)).toBe(expected));

	it.each(['', 'abc', '-5', '1.234', '12k'])('refuses "%s"', (text) => expect(parseMoney(text)).toBeNull());
});

it('shows long terms in years', () => {
	expect(months(18)).toBe('18 months');
	expect(months(120)).toBe('10 years');
});

it('drops trailing zeros from rates', () => {
	expect(percent(36)).toBe('36%');
	expect(percent(33.5)).toBe('33.5%');
});

it('a calendar day stays the same in every time zone', () => {
	expect(date('2027-01-06')).toBe('6 Jan 2027');
});
