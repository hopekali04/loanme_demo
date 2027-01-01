import { api } from '#lib/api.ts';
import type { LoanProduct } from '#lib/types.ts';

export const load = async () => ({ products: await api.get<LoanProduct[]>('/loans/products') });
