import { loadPage } from '#lib/load.ts';
import type { LoanProduct } from '#lib/types.ts';

export const load = async () => ({ products: await loadPage<LoanProduct[]>('/loans/products') });
