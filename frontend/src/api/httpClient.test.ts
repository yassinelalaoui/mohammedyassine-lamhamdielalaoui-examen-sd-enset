import { describe, expect, it, vi } from 'vitest';
import { ApiError, GATEWAY_BASE_URL, SESSION_STORAGE_KEY, apiRequest } from './httpClient';

describe('httpClient', () => {
  it('cible exclusivement la passerelle API Gateway', () => {
    expect(GATEWAY_BASE_URL).toBe('http://localhost:8080');
  });

  it('envoie les en-têtes client et retourne le JSON', async () => {
    localStorage.setItem(
      SESSION_STORAGE_KEY,
      JSON.stringify({ clientId: 'client-1', displayName: 'Yassine', role: 'CLIENT' })
    );

    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      status: 200,
      json: async () => [{ id: 'b-1' }],
    });
    vi.stubGlobal('fetch', fetchMock);

    const data = await apiRequest<Array<{ id: string }>>('/api/beneficiaries');

    expect(data).toEqual([{ id: 'b-1' }]);
    const [url, init] = fetchMock.mock.calls[0] as [string, RequestInit];
    expect(url).toBe('http://localhost:8080/api/beneficiaries');
    const headers = init.headers as Headers;
    expect(headers.get('X-Client-Id')).toBe('client-1');
    expect(headers.get('X-Client-Role')).toBe('CLIENT');
  });

  it('lève ApiError avec le message serveur en cas de réponse HTTP en erreur', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        ok: false,
        status: 400,
        json: async () => ({ message: 'RIB invalide' }),
      })
    );

    await expect(apiRequest('/api/beneficiaries')).rejects.toEqual(
      new ApiError(400, 'RIB invalide')
    );
  });
});
