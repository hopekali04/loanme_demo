import { expect, test } from 'vitest';
import { fileProblem } from './files';
import { fileSize } from './format';

const file = (name: string, size = 100) => ({ name, size }) as File;

test('accepts the three file types whatever their case', () => {
	for (const name of ['id.pdf', 'ID.JPG', 'id.jpeg', 'scan.v2.png']) expect(fileProblem(file(name))).toBeUndefined();
});

test('explains why a file cannot be used', () => {
	expect(fileProblem(undefined)).toBe('Choose a file');
	expect(fileProblem(file('payslip.docx'))).toBe('Choose a PDF, JPG or PNG file');
	expect(fileProblem(file('id.pdf', 10 * 1024 * 1024 + 1))).toBe('Choose a file of 10 MB or less');
	expect(fileProblem(file('id.pdf', 0))).toMatch(/empty/);
});

test('writes file sizes people can read', () => {
	expect(fileSize(300)).toBe('1 KB');
	expect(fileSize(245_000)).toBe('239 KB');
	expect(fileSize(2_600_000)).toBe('2.5 MB');
});
