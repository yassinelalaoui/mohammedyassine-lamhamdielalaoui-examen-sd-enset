import React, { useState } from 'react';
import { Landmark } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useNotification } from '../context/NotificationContext';
import { UserRole } from '../types/banking';

export const LoginPage: React.FC = () => {
  const { login } = useAuth();
  const { notify } = useNotification();
  const navigate = useNavigate();

  const [clientId, setClientId] = useState('client-1');
  const [displayName, setDisplayName] = useState('Yassine Alami');
  const [role, setRole] = useState<UserRole>('CLIENT');
  const [error, setError] = useState('');

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!clientId.trim()) {
      setError("L'identifiant client est obligatoire.");
      return;
    }
    if (!displayName.trim()) {
      setError('Le nom complet est obligatoire.');
      return;
    }
    setError('');
    login(clientId, displayName, role);
    notify(`Bienvenue ${displayName.trim()}`, 'success');
    navigate('/dashboard');
  };

  return (
    <div className="login-page">
      <div className="login-card">
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', marginBottom: '1.5rem' }}>
          <div className="brand-logo">
            <Landmark size={22} />
          </div>
          <div>
            <h1 style={{ margin: 0, fontSize: '1.3rem' }}>ENSET Bank</h1>
            <p style={{ margin: 0, fontSize: '0.85rem', color: 'var(--text-muted)' }}>
              Connexion à votre espace bancaire distribué
            </p>
          </div>
        </div>

        {error && (
          <div className="alert alert-error" role="alert">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} noValidate>
          <div className="form-group">
            <label htmlFor="clientId">Identifiant client</label>
            <input
              id="clientId"
              type="text"
              className="form-control"
              value={clientId}
              onChange={(e) => setClientId(e.target.value)}
              placeholder="ex: client-1"
            />
          </div>

          <div className="form-group">
            <label htmlFor="displayName">Nom complet</label>
            <input
              id="displayName"
              type="text"
              className="form-control"
              value={displayName}
              onChange={(e) => setDisplayName(e.target.value)}
              placeholder="ex: Yassine Alami"
            />
          </div>

          <div className="form-group">
            <label htmlFor="role">Profil</label>
            <select
              id="role"
              className="form-control"
              value={role}
              onChange={(e) => setRole(e.target.value as UserRole)}
            >
              <option value="CLIENT">CLIENT</option>
              <option value="ADMIN">ADMIN</option>
            </select>
          </div>

          <button type="submit" className="btn btn-primary" style={{ width: '100%', marginTop: '0.5rem' }}>
            Se connecter
          </button>
        </form>
      </div>
    </div>
  );
};
