import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { describe, expect, it, vi } from 'vitest';
import { beneficiaryApi } from '../api/beneficiaryApi';
import { ApiError } from '../api/httpClient';
import { transferApi } from '../api/transferApi';
import { DashboardPage } from './DashboardPage';

describe('DashboardPage', () => {
  it('affiche les statistiques et les derniers virements', async () => {
    vi.spyOn(beneficiaryApi, 'getAll').mockResolvedValue([
      { id: 'b-1', nom: 'Alami', prenom: 'Sara', rib: '007780000012345678901234', typePersonne: 'PHYSIQUE' },
    ]);
    vi.spyOn(transferApi, 'getAll').mockResolvedValue([
      {
        id: 't-1',
        beneficiaryId: 'b-1',
        ribSource: '007780000099999999999999',
        montant: 1500,
        description: 'Loyer',
        date: '2026-12-07T10:00:00',
        type: 'NORMAL',
        etat: 'EXECUTED',
      },
    ]);

    render(
      <MemoryRouter>
        <DashboardPage />
      </MemoryRouter>
    );

    await waitFor(() => {
      expect(screen.getByText('1500.00 DH')).toBeInTheDocument();
    });
    expect(screen.getByText('Loyer')).toBeInTheDocument();
    expect(screen.getByText('EXECUTED')).toBeInTheDocument();
  });

  it('affiche un message d’erreur si l’API Gateway est indisponible', async () => {
    vi.spyOn(beneficiaryApi, 'getAll').mockRejectedValue(
      new ApiError(503, 'Passerelle indisponible')
    );
    vi.spyOn(transferApi, 'getAll').mockResolvedValue([]);

    render(
      <MemoryRouter>
        <DashboardPage />
      </MemoryRouter>
    );

    await waitFor(() => {
      expect(screen.getByRole('alert')).toHaveTextContent('Passerelle indisponible');
    });
  });
});
