import { Beneficiary, CreateBeneficiaryPayload } from '../types/banking';
import { apiRequest } from './httpClient';

export const beneficiaryApi = {
  getAll: (): Promise<Beneficiary[]> => apiRequest<Beneficiary[]>('/api/beneficiaries'),

  getById: (id: string): Promise<Beneficiary> =>
    apiRequest<Beneficiary>(`/api/beneficiaries/${encodeURIComponent(id)}`),

  create: (payload: CreateBeneficiaryPayload): Promise<Beneficiary> =>
    apiRequest<Beneficiary>('/api/beneficiaries', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
};
