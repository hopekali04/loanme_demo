import { tick } from 'svelte';
import { toast } from 'svelte-sonner';
import { ApiError } from './api';

/** Tracks one form: whether it is being sent, and what is wrong with each field. */
export class Form {
	errors = $state<Record<string, string>>({});
	sending = $state(false);
	/** A problem with the whole form, for failures that belong to no single field. */
	problem = $state('');

	/** Returns whether the action succeeded. Failures are always shown to the user. */
	async send(action: () => Promise<void>) {
		if (this.sending) return false;
		this.sending = true;
		this.errors = {};
		this.problem = '';
		try {
			await action();
			return true;
		} catch (error) {
			if (!(error instanceof ApiError)) throw error;
			this.errors = error.fields;
			if (Object.keys(error.fields).length === 0) this.problem = error.message;
			toast.error(error.message);
			await focusFirstError();
			return false;
		} finally {
			this.sending = false;
		}
	}

	clear(field: string) {
		if (this.errors[field]) delete this.errors[field];
	}
}

export async function focusFirstError() {
	await tick();
	document.querySelector<HTMLElement>('[aria-invalid="true"]')?.focus();
}
