import React, { useEffect, useState } from 'react';
import { ArrowLeftRight, CheckCircle2, Clock, Users } from 'lucide-react';
import { Link } from 'react-router-dom';
import { beneficiaryApi } from '../api/beneficiaryApi';
import { ApiError } from '../api/httpClient';
import { transferApi } from '../api/transferApi';
import { Beneficiary, Transfer } from '../types/banking';

export const DashboardPage: React.FC = () => {
  const [beneficiaries, setBeneficiaries] = useState<Beneficiary[]>([]);
  const [transfers, setTransfers] = useState<Transfer[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    const loadData = async () => {
      setLoading(true);
      setError('');
      try {
        const [benefList, transferList] = await Promise.all([
          beneficiaryApi.getAll(),
          transferApi.getAll(),
        ]);
        if (active) {
          setBeneficiaries(benefList);
          setTransfers(transferList);
        }
      } catch (err) {
        if (active) {
          setError(
            err instanceof ApiError
              ? err.message
              : 'Impossible de charger les données du tableau de bord.'
          );
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    };
    void loadData();
    return () => {
      active = false;
    };
  }, []);

  const executedCount = transfers.filter((t) => t.etat === 'EXECUTED').length;
  const pendingCount = transfers.filter((t) => t.etat === 'PENDING').length;
  const executedVolume = transfers
    .filter((t) => t.etat === 'EXECUTED')
    .reduce((sum, t) => sum + Number(t.montant || 0), 0);

  if (loading) {
    return (
      <div className="card" role="status">
        Chargement du tableau de bord...
      </div>
    );
  }

  return (
    <div>
      {error && (
        <div className="alert alert-error" role="alert">
          {error}
        </div>
      )}

      <div className="grid-stats">
        <div className="card stat-card">
          <div>
            <div className="stat-label">Bénéficiaires enregistrés</div>
            <div className="stat-value">{beneficiaries.length}</div>
          </div>
          <div className="stat-icon">
            <Users size={22} />
          </div>
        </div>

        <div className="card stat-card">
          <div>
            <div className="stat-label">Total virements</div>
            <div className="stat-value">{transfers.length}</div>
          </div>
          <div className="stat-icon">
            <ArrowLeftRight size={22} />
          </div>
        </div>

        <div className="card stat-card">
          <div>
            <div className="stat-label">Virements en attente</div>
            <div className="stat-value">{pendingCount}</div>
          </div>
          <div className="stat-icon">
            <Clock size={22} />
          </div>
        </div>

        <div className="card stat-card">
          <div>
            <div className="stat-label">Volume exécuté</div>
            <div className="stat-value">{executedVolume.toFixed(2)} DH</div>
          </div>
          <div className="stat-icon">
            <CheckCircle2 size={22} />
          </div>
        </div>
      </div>

      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
          <h2 style={{ margin: 0, fontSize: '1.05rem' }}>Derniers virements ({executedCount} exécutés)</h2>
          <Link to="/transfers" className="btn btn-outline">
            Voir tous les virements
          </Link>
        </div>

        {transfers.length === 0 ? (
          <p style={{ color: 'var(--text-muted)', margin: 0 }}>Aucun virement enregistré pour le moment.</p>
        ) : (
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>Description</th>
                  <th>Type</th>
                  <th>Montant</th>
                  <th>Statut</th>
                </tr>
              </thead>
              <tbody>
                {transfers.slice(0, 5).map((transfer) => (
                  <tr key={transfer.id}>
                    <td>{transfer.description || 'Virement'}</td>
                    <td>{transfer.type}</td>
                    <td>{Number(transfer.montant).toFixed(2)} DH</td>
                    <td>
                      <span className={`badge badge-${transfer.etat}`}>{transfer.etat}</span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};
