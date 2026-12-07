import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import { chatApi } from '../api/chatApi';
import { ApiError } from '../api/httpClient';
import { AuthProvider } from '../context/AuthContext';
import { NotificationProvider } from '../context/NotificationContext';
import { ChatPage } from './ChatPage';

function renderChat() {
  return render(
    <AuthProvider>
      <NotificationProvider>
        <ChatPage />
      </NotificationProvider>
    </AuthProvider>
  );
}

describe('ChatPage', () => {
  it('envoie une question et affiche la réponse avec les outils MCP utilisés', async () => {
    const user = userEvent.setup();
    vi.spyOn(chatApi, 'sendMessage').mockResolvedValue({
      reply: 'Vous avez 2 bénéficiaires enregistrés.',
      toolsUsed: ['getAllBeneficiaries'],
      provider: 'openai',
      model: 'gpt-4o-mini',
    });

    renderChat();

    await user.type(screen.getByLabelText('Votre question'), 'Quels sont mes bénéficiaires ?');
    await user.click(screen.getByRole('button', { name: /envoyer/i }));

    await waitFor(() => {
      expect(screen.getByText('Vous avez 2 bénéficiaires enregistrés.')).toBeInTheDocument();
    });
    expect(screen.getByText('getAllBeneficiaries')).toBeInTheDocument();
  });

  it('permet d’utiliser une suggestion rapide', async () => {
    const user = userEvent.setup();
    const sendSpy = vi.spyOn(chatApi, 'sendMessage').mockResolvedValue({
      reply: 'Aucun virement en attente.',
      toolsUsed: ['getTransfersByStatus'],
      provider: 'openai',
      model: 'gpt-4o-mini',
    });

    renderChat();

    await user.click(screen.getByRole('button', { name: /virements en attente/i }));

    await waitFor(() => {
      expect(sendSpy).toHaveBeenCalledWith({
        message: 'Quels sont mes virements en attente ?',
        clientId: undefined,
      });
      expect(screen.getByText('Aucun virement en attente.')).toBeInTheDocument();
    });
  });

  it('affiche une alerte si le service chatbot ou le LLM est indisponible', async () => {
    const user = userEvent.setup();
    vi.spyOn(chatApi, 'sendMessage').mockRejectedValue(
      new ApiError(503, 'Fournisseur LLM indisponible')
    );

    renderChat();

    await user.type(screen.getByLabelText('Votre question'), 'Bonjour');
    await user.click(screen.getByRole('button', { name: /envoyer/i }));

    await waitFor(() => {
      expect(screen.getByRole('alert')).toHaveTextContent('Fournisseur LLM indisponible');
    });
  });
});
