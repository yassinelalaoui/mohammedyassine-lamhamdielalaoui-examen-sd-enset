import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import { beneficiaryApi } from '../api/beneficiaryApi';
import { transferApi } from '../api/transferApi';
import { NotificationProvider } from '../context/NotificationContext';
import { TransfersPage } from './TransfersPage';

function renderPage() {
  return render(
    <NotificationProvider>
      <TransfersPage />
    </NotificationProvider>
  );
}

describe('TransfersPage', () => {
  it('valide que le montant est strictement supérieur à 100 DH', async () => {
    const user = userEvent.setup();
    vi.spyOn(beneficiaryApi, 'getAll').mockResolvedValue([
      { id: 'b-1', nom: 'Alami', prenom: 'Sara', rib: '007780000012345678901234', typePersonne: 'PHYSIQUE' },
    ]);
    vi.spyOn(transferApi, 'getAll').mockResolvedValue([]);

    renderPage();

    await waitFor(() => {
      expect(screen.getByRole('option', { name: /sara alami/i })).toBeInTheDocument();
    });

    await user.type(screen.getByLabelText(/montant/i), '80');
    await user.click(screen.getByRole('button', { name: /créer le virement/i }));

    expect(screen.getByText(/strictement supérieur à 100 DH/i)).toBeInTheDocument();
  });

  it('affiche les actions de transition uniquement pour PENDING et exécute un virement', async () => {
    const user = userEvent.setup();
    vi.spyOn(beneficiaryApi, 'getAll').mockResolvedValue([
      { id: 'b-1', nom: 'Alami', prenom: 'Sara', rib: '007780000012345678901234', typePersonne: 'PHYSIQUE' },
    ]);
    vi.spyOn(transferApi, 'getAll').mockResolvedValue([
      {
        id: 't-1',
        beneficiaryId: 'b-1',
        ribSource: '007780000099999999999999',
        montant: 500,
        description: 'Loyer',
        date: '2026-12-07T10:00:00',
        type: 'NORMAL',
        etat: 'PENDING',
      },
      {
        id: 't-2',
        beneficiaryId: 'b-1',
        ribSource: '007780000099999999999999',
        montant: 300,
        description: 'Facture',
        date: '2026-12-07T09:00:00',
        type: 'INSTANT',
        etat: 'EXECUTED',
      },
    ]);
    vi.spyOn(transferApi, 'execute').mockResolvedValue({ id: 't-1', etat: 'EXECUTED' });

    renderPage();

    await waitFor(() => {
      expect(screen.getByText('Loyer')).toBeInTheDocument();
    });

    // Un seul bouton Exécuter (uniquement pour t-1 qui est PENDING)
    const executeButtons = screen.getAllByRole('button', { name: /exécuter/i });
    expect(executeButtons).toHaveLength(1);

    await user.click(executeButtons[0]);

    await waitFor(() => {
      expect(screen.queryByRole('button', { name: /exécuter/i })).not.toBeInTheDocument();
    });
  });

  it('filtre les virements par statut', async () => {
    const user = userEvent.setup();
    vi.spyOn(beneficiaryApi, 'getAll').mockResolvedValue([]);
    vi.spyOn(transferApi, 'getAll').mockResolvedValue([]);
    const getByStatusSpy = vi.spyOn(transferApi, 'getByStatus').mockResolvedValue([
      {
        id: 't-3',
        beneficiaryId: 'b-1',
        ribSource: '007780000099999999999999',
        montant: 900,
        description: 'Fournisseur',
        date: '2026-12-07T10:00:00',
        type: 'NORMAL',
        etat: 'REJECTED',
      },
    ]);

    renderPage();

    await waitFor(() => {
      expect(screen.getByLabelText(/statut/i)).toBeInTheDocument();
    });

    await user.selectOptions(screen.getByLabelText(/statut/i), 'REJECTED');

    await waitFor(() => {
      expect(getByStatusSpy).toHaveBeenCalledWith('REJECTED');
      expect(screen.getByText('Fournisseur')).toBeInTheDocument();
    });
  });
});
