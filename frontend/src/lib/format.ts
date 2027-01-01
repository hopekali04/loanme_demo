const whole = new Intl.NumberFormat('en-GB', { maximumFractionDigits: 0 });
const exact = new Intl.NumberFormat('en-GB', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
const day = new Intl.DateTimeFormat('en-GB', { day: 'numeric', month: 'short', year: 'numeric' });
const dayAndTime = new Intl.DateTimeFormat('en-GB', {
	day: 'numeric',
	month: 'short',
	year: 'numeric',
	hour: '2-digit',
	minute: '2-digit'
});

export const money = (amount: number) => `MK${whole.format(amount)}`;
export const moneyExact = (amount: number) => `MK${exact.format(amount)}`;
export const date = (iso: string) => day.format(new Date(iso));
export const dateTime = (iso: string) => dayAndTime.format(new Date(iso));
export const percent = (value: number) => `${Number(value.toFixed(2))}%`;

export function months(count: number) {
	if (count % 12 !== 0 || count < 24) return `${count} months`;
	return `${count / 12} years`;
}

/** Reads what people type into a money field: "1,500,000", "MK 1500000" or "1 500 000". */
export function parseMoney(text: string) {
	const digits = text.replace(/^\s*mk/i, '').replace(/[\s,]/g, '');
	return /^\d+(\.\d{1,2})?$/.test(digits) ? Number(digits) : null;
}

export function fileSize(bytes: number) {
	const kilobytes = Math.max(1, Math.round(bytes / 1024));
	return kilobytes < 1024 ? `${kilobytes} KB` : `${(bytes / 1024 / 1024).toFixed(1)} MB`;
}
