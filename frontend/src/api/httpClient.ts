import { UserSession } from '../types/banking';

export const GATEWAY_BASE_URL =
  import.meta.env.VITE_API_GATEWAY_URL?.replace(/\/+$/, '') || 'http://localhost:8080';

export const SESSION_STORAGE_KEY = 'enset_bank_session';

export class ApiError extends Error {
  public readonly status: number;

  constructor(status: number, message: string) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
  }
}

export function getStoredSession(): UserSession | null {
  try {
    const raw = localStorage.getItem(SESSION_STORAGE_KEY);
    if (!raw) return null;
    return JSON.parse(raw) as UserSession;
  } catch {
    return null;
  }
}

async function parseErrorMessage(response: Response): Promise<string> {
  try {
    const data = (await response.json()) as { message?: string; error?: string };
    if (data.message) return data.message;
    if (data.error) return data.error;
  } catch {
    // Fallback to HTTP status text
  }
  return `Erreur serveur (${response.status})`;
}

export async function apiRequest<T>(path: string, options: RequestInit = {}): Promise<T> {
  const session = getStoredSession();
  const headers = new Headers(options.headers);

  if (options.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }

  if (session) {
    headers.set('X-Client-Id', session.clientId);
    headers.set('X-Client-Role', session.role);
  }

  let response: Response;
  try {
    response = await fetch(`${GATEWAY_BASE_URL}${path}`, {
      ...options,
      headers,
    });
  } catch {
    throw new ApiError(503, 'Impossible de joindre la passerelle API Gateway.');
  }

  if (!response.ok) {
    const message = await parseErrorMessage(response);
    throw new ApiError(response.status, message);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return (await response.json()) as T;
}
