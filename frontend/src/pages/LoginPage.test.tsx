import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { describe, expect, it } from 'vitest';
import { AuthProvider } from '../context/AuthContext';
import { NotificationProvider } from '../context/NotificationContext';
import { LoginPage } from './LoginPage';

function renderLogin() {
  return render(
    <AuthProvider>
      <NotificationProvider>
        <MemoryRouter initialEntries={['/login']}>
          <Routes>
            <Route path="/login" element={<LoginPage />} />
            <Route path="/dashboard" element={<div>Tableau de bord OK</div>} />
          </Routes>
        </MemoryRouter>
      </NotificationProvider>
    </AuthProvider>
  );
}

describe('LoginPage', () => {
  it('affiche une erreur si l’identifiant client est vide', async () => {
    const user = userEvent.setup();
    renderLogin();

    const input = screen.getByLabelText('Identifiant client');
    await user.clear(input);
    await user.click(screen.getByRole('button', { name: /se connecter/i }));

    expect(screen.getByRole('alert')).toHaveTextContent("L'identifiant client est obligatoire.");
  });

  it('connecte l’utilisateur et redirige vers le tableau de bord', async () => {
    const user = userEvent.setup();
    renderLogin();

    await user.click(screen.getByRole('button', { name: /se connecter/i }));

    expect(screen.getByText('Tableau de bord OK')).toBeInTheDocument();
  });
});
