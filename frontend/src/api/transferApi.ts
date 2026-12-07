import { CreateTransferPayload, Transfer, TransferStatus } from '../types/banking';
import { apiRequest } from './httpClient';

export const transferApi = {
  getAll: (): Promise<Transfer[]> => apiRequest<Transfer[]>('/api/transfers'),

  getById: (id: string): Promise<Transfer> =>
    apiRequest<Transfer>(`/api/transfers/${encodeURIComponent(id)}`),

  getByStatus: (status: TransferStatus): Promise<Transfer[]> =>
    apiRequest<Transfer[]>(`/api/transfers/status/${encodeURIComponent(status)}`),

  getByBeneficiary: (beneficiaryId: string): Promise<Transfer[]> =>
    apiRequest<Transfer[]>(`/api/transfers/beneficiary/${encodeURIComponent(beneficiaryId)}`),

  create: (payload: CreateTransferPayload): Promise<Transfer> =>
    apiRequest<Transfer>('/api/transfers', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  execute: (id: string): Promise<{ id: string; etat: TransferStatus }> =>
    apiRequest<{ id: string; etat: TransferStatus }>(`/api/transfers/${encodeURIComponent(id)}/execute`, {
      method: 'PATCH',
    }),

  reject: (id: string, reason: string): Promise<{ id: string; etat: TransferStatus }> =>
    apiRequest<{ id: string; etat: TransferStatus }>(`/api/transfers/${encodeURIComponent(id)}/reject`, {
      method: 'PATCH',
      body: JSON.stringify({ reason }),
    }),

  cancel: (id: string): Promise<{ id: string; etat: TransferStatus }> =>
    apiRequest<{ id: string; etat: TransferStatus }>(`/api/transfers/${encodeURIComponent(id)}/cancel`, {
      method: 'PATCH',
    }),
};
