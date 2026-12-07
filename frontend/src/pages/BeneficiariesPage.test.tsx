import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import { beneficiaryApi } from '../api/beneficiaryApi';
import { NotificationProvider } from '../context/NotificationContext';
import { BeneficiariesPage } from './BeneficiariesPage';

function renderPage() {
  return render(
    <NotificationProvider>
      <BeneficiariesPage />
    </NotificationProvider>
  );
}

describe('BeneficiariesPage', () => {
  it('affiche la liste des bénéficiaires et permet la consultation', async () => {
    const user = userEvent.setup();
    vi.spyOn(beneficiaryApi, 'getAll').mockResolvedValue([
      { id: 'b-1', nom: 'Alami', prenom: 'Sara', rib: '007780000012345678901234', typePersonne: 'PHYSIQUE' },
    ]);
    vi.spyOn(beneficiaryApi, 'getById').mockResolvedValue({
      id: 'b-1',
      nom: 'Alami',
      prenom: 'Sara',
      rib: '007780000012345678901234',
      typePersonne: 'PHYSIQUE',
    });

    renderPage();

    await waitFor(() => {
      expect(screen.getByText('Alami')).toBeInTheDocument();
    });

    await user.click(screen.getByRole('button', { name: /consulter/i }));

    await waitFor(() => {
      expect(screen.getByLabelText('Détails du bénéficiaire')).toHaveTextContent('Sara Alami');
    });
  });

  it('valide le format du RIB marocain (24 chiffres)', async () => {
    const user = userEvent.setup();
    vi.spyOn(beneficiaryApi, 'getAll').mockResolvedValue([]);

    renderPage();

    await user.type(screen.getByLabelText(/nom \/ raison sociale/i), 'Bennani');
    await user.type(screen.getByLabelText(/prénom/i), 'Karim');
    await user.type(screen.getByLabelText(/rib/i), '12345');
    await user.click(screen.getByRole('button', { name: /ajouter le bénéficiaire/i }));

    expect(screen.getByText(/exactement 24 chiffres/i)).toBeInTheDocument();
  });

  it('crée un bénéficiaire valide via l’API Gateway', async () => {
    const user = userEvent.setup();
    vi.spyOn(beneficiaryApi, 'getAll').mockResolvedValue([]);
    vi.spyOn(beneficiaryApi, 'create').mockResolvedValue({
      id: 'b-2',
      nom: 'Bennani',
      prenom: 'Karim',
      rib: '007780000012345678901234',
      typePersonne: 'PHYSIQUE',
    });

    renderPage();

    await user.type(screen.getByLabelText(/nom \/ raison sociale/i), 'Bennani');
    await user.type(screen.getByLabelText(/prénom/i), 'Karim');
    await user.type(screen.getByLabelText(/rib/i), '007780000012345678901234');
    await user.click(screen.getByRole('button', { name: /ajouter le bénéficiaire/i }));

    await waitFor(() => {
      expect(screen.getByText('Bennani')).toBeInTheDocument();
    });
  });
});
