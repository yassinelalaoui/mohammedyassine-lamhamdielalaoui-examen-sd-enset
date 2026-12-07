import { ChatRequestPayload, ChatResponsePayload } from '../types/banking';
import { apiRequest } from './httpClient';

export const chatApi = {
  sendMessage: (payload: ChatRequestPayload): Promise<ChatResponsePayload> =>
    apiRequest<ChatResponsePayload>('/api/chat', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
};
