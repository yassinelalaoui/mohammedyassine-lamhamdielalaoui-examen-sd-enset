import React, { useEffect, useState } from 'react';
import { ArrowLeftRight, Check, Eye, Plus, X, Ban } from 'lucide-react';
import { beneficiaryApi } from '../api/beneficiaryApi';
import { ApiError } from '../api/httpClient';
import { transferApi } from '../api/transferApi';
import { useNotification } from '../context/NotificationContext';
import { Beneficiary, Transfer, TransferStatus, TransferType } from '../types/banking';

const RIB_REGEX = /^\d{24}$/;

export const TransfersPage: React.FC = () => {
  const { notify } = useNotification();

  const [transfers, setTransfers] = useState<Transfer[]>([]);
  const [beneficiaries, setBeneficiaries] = useState<Beneficiary[]>([]);
  const [selected, setSelected] = useState<Transfer | null>(null);
  const [statusFilter, setStatusFilter] = useState<'ALL' | TransferStatus>('ALL');
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const [beneficiaryId, setBeneficiaryId] = useState('');
  const [ribSource, setRibSource] = useState('007780000099999999999999');
  const [montant, setMontant] = useState('');
  const [type, setType] = useState<TransferType>('NORMAL');
  const [description, setDescription] = useState('');
  const [rejectReasons, setRejectReasons] = useState<Record<string, string>>({});
  const [formErrors, setFormErrors] = useState<Record<string, string>>({});

  const loadInitialData = async () => {
    setLoading(true);
    setError('');
    try {
      const [transferList, beneficiaryList] = await Promise.all([
        transferApi.getAll(),
        beneficiaryApi.getAll(),
      ]);
      setTransfers(transferList);
      setBeneficiaries(beneficiaryList);
      if (beneficiaryList.length > 0 && !beneficiaryId) {
        setBeneficiaryId(beneficiaryList[0].id);
      }
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Erreur lors du chargement des virements.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadInitialData();
  }, []);

  const handleFilterChange = async (nextStatus: 'ALL' | TransferStatus) => {
    setStatusFilter(nextStatus);
    setLoading(true);
    setError('');
    try {
      const data =
        nextStatus === 'ALL'
          ? await transferApi.getAll()
          : await transferApi.getByStatus(nextStatus);
      setTransfers(data);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Erreur lors du filtrage des virements.');
    } finally {
      setLoading(false);
    }
  };

  const validate = (): boolean => {
    const errors: Record<string, string> = {};
    const parsedAmount = Number(montant);
    const cleanRib = ribSource.replace(/\s+/g, '');

    if (!beneficiaryId) {
      errors.beneficiaryId = 'Veuillez sélectionner un bénéficiaire.';
    }
    if (!RIB_REGEX.test(cleanRib)) {
      errors.ribSource = 'Le RIB source doit contenir exactement 24 chiffres.';
    }
    if (!Number.isFinite(parsedAmount) || parsedAmount <= 100) {
      errors.montant = 'Le montant doit être strictement supérieur à 100 DH.';
    }

    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!validate()) return;

    setSubmitting(true);
    setError('');
    try {
      const created = await transferApi.create({
        beneficiaryId,
        ribSource: ribSource.replace(/\s+/g, ''),
        montant: Number(montant),
        description: description.trim(),
        type,
      });
      setTransfers((prev) => [created, ...prev]);
      setSelected(created);
      setMontant('');
      setDescription('');
      setFormErrors({});
      notify('Virement créé en état PENDING.', 'success');
    } catch (err) {
      const msg = err instanceof ApiError ? err.message : 'Impossible de créer le virement.';
      setError(msg);
      notify(msg, 'error');
    } finally {
      setSubmitting(false);
    }
  };

  const handleTransition = async (id: string, action: 'execute' | 'reject' | 'cancel') => {
    setError('');
    try {
      let result: { id: string; etat: TransferStatus };
      if (action === 'execute') {
        result = await transferApi.execute(id);
        notify('Virement exécuté avec succès.', 'success');
      } else if (action === 'reject') {
        const reason = rejectReasons[id] || 'Rejeté par l’opérateur';
        result = await transferApi.reject(id, reason);
        notify('Virement rejeté.', 'info');
      } else {
        result = await transferApi.cancel(id);
        notify('Virement annulé.', 'info');
      }

      setTransfers((prev) =>
        prev.map((t) => (t.id === id ? { ...t, etat: result.etat } : t))
      );
      if (selected?.id === id) {
        setSelected({ ...selected, etat: result.etat });
      }
    } catch (err) {
      const msg = err instanceof ApiError ? err.message : 'Transition non autorisée.';
      setError(msg);
      notify(msg, 'error');
    }
  };

  const handleInspect = async (id: string) => {
    try {
      const detail = await transferApi.getById(id);
      setSelected(detail);
    } catch (err) {
      const msg = err instanceof ApiError ? err.message : 'Impossible de consulter ce virement.';
      notify(msg, 'error');
    }
  };

  return (
    <div style={{ display: 'grid', gap: '1.25rem' }}>
      {error && (
        <div className="alert alert-error" role="alert">
          {error}
        </div>
      )}

      <div className="card">
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1rem' }}>
          <Plus size={18} />
          <h2 style={{ margin: 0, fontSize: '1.05rem' }}>Créer un virement</h2>
        </div>

        <form onSubmit={handleCreate} noValidate>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(210px, 1fr))', gap: '1rem' }}>
            <div className="form-group">
              <label htmlFor="trf-beneficiary">Bénéficiaire</label>
              <select
                id="trf-beneficiary"
                className="form-control"
                value={beneficiaryId}
                onChange={(e) => setBeneficiaryId(e.target.value)}
              >
                <option value="">-- Sélectionner --</option>
                {beneficiaries.map((b) => (
                  <option key={b.id} value={b.id}>
                    {b.prenom} {b.nom} ({b.rib.slice(-6)})
                  </option>
                ))}
              </select>
              {formErrors.beneficiaryId && <span className="field-error">{formErrors.beneficiaryId}</span>}
            </div>

            <div className="form-group">
              <label htmlFor="trf-rib-source">RIB source (24 chiffres)</label>
              <input
                id="trf-rib-source"
                type="text"
                className="form-control"
                value={ribSource}
                onChange={(e) => setRibSource(e.target.value)}
              />
              {formErrors.ribSource && <span className="field-error">{formErrors.ribSource}</span>}
            </div>

            <div className="form-group">
              <label htmlFor="trf-montant">Montant (DH, &gt; 100)</label>
              <input
                id="trf-montant"
                type="number"
                step="0.01"
                className="form-control"
                value={montant}
                onChange={(e) => setMontant(e.target.value)}
                placeholder="ex: 500"
              />
              {formErrors.montant && <span className="field-error">{formErrors.montant}</span>}
            </div>

            <div className="form-group">
              <label htmlFor="trf-type">Type de virement</label>
              <select
                id="trf-type"
                className="form-control"
                value={type}
                onChange={(e) => setType(e.target.value as TransferType)}
              >
                <option value="NORMAL">NORMAL</option>
                <option value="INSTANT">INSTANT</option>
              </select>
            </div>

            <div className="form-group">
              <label htmlFor="trf-description">Motif / Description</label>
              <input
                id="trf-description"
                type="text"
                className="form-control"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                placeholder="ex: Loyer décembre"
              />
            </div>
          </div>

          <button type="submit" className="btn btn-primary" disabled={submitting}>
            {submitting ? 'Création...' : 'Créer le virement'}
          </button>
        </form>
      </div>

      {selected && (
        <div className="card" aria-label="Détails du virement">
          <h3 style={{ marginTop: 0, fontSize: '1rem' }}>Détails du virement</h3>
          <p style={{ margin: '0.25rem 0' }}>
            <strong>Montant :</strong> {Number(selected.montant).toFixed(2)} DH ({selected.type})
          </p>
          <p style={{ margin: '0.25rem 0' }}>
            <strong>Statut :</strong> <span className={`badge badge-${selected.etat}`}>{selected.etat}</span>
          </p>
          <p style={{ margin: '0.25rem 0' }}>
            <strong>Description :</strong> {selected.description || '—'}
          </p>
          <p style={{ margin: '0.25rem 0', color: 'var(--text-muted)', fontSize: '0.85rem' }}>
            <strong>ID :</strong> {selected.id} • <strong>Bénéficiaire :</strong> {selected.beneficiaryId}
          </p>
        </div>
      )}

      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.75rem', marginBottom: '1rem' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <ArrowLeftRight size={18} />
            <h2 style={{ margin: 0, fontSize: '1.05rem' }}>Liste des virements ({transfers.length})</h2>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <label htmlFor="trf-filter" style={{ fontSize: '0.85rem', fontWeight: 600 }}>
              Statut :
            </label>
            <select
              id="trf-filter"
              className="form-control"
              value={statusFilter}
              onChange={(e) => void handleFilterChange(e.target.value as 'ALL' | TransferStatus)}
            >
              <option value="ALL">Tous</option>
              <option value="PENDING">PENDING</option>
              <option value="EXECUTED">EXECUTED</option>
              <option value="REJECTED">REJECTED</option>
              <option value="CANCELED">CANCELED</option>
            </select>
          </div>
        </div>

        {loading ? (
          <p role="status">Chargement des virements...</p>
        ) : transfers.length === 0 ? (
          <p style={{ color: 'var(--text-muted)', margin: 0 }}>Aucun virement trouvé.</p>
        ) : (
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>Description</th>
                  <th>Montant</th>
                  <th>Type</th>
                  <th>Statut</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {transfers.map((t) => (
                  <tr key={t.id}>
                    <td>{t.description || 'Virement'}</td>
                    <td>{Number(t.montant).toFixed(2)} DH</td>
                    <td>{t.type}</td>
                    <td>
                      <span className={`badge badge-${t.etat}`}>{t.etat}</span>
                    </td>
                    <td>
                      <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.4rem', alignItems: 'center' }}>
                        <button
                          type="button"
                          className="btn btn-outline"
                          onClick={() => void handleInspect(t.id)}
                        >
                          <Eye size={14} />
                          <span>Détails</span>
                        </button>
                        {t.etat === 'PENDING' && (
                          <>
                            <button
                              type="button"
                              className="btn btn-primary"
                              onClick={() => void handleTransition(t.id, 'execute')}
                            >
                              <Check size={14} />
                              <span>Exécuter</span>
                            </button>
                            <input
                              type="text"
                              className="form-control"
                              style={{ width: '130px', padding: '0.35rem 0.5rem', fontSize: '0.8rem' }}
                              placeholder="Motif rejet"
                              aria-label={`Motif rejet ${t.id}`}
                              value={rejectReasons[t.id] || ''}
                              onChange={(e) =>
                                setRejectReasons((prev) => ({ ...prev, [t.id]: e.target.value }))
                              }
                            />
                            <button
                              type="button"
                              className="btn btn-outline"
                              onClick={() => void handleTransition(t.id, 'reject')}
                            >
                              <X size={14} />
                              <span>Rejeter</span>
                            </button>
                            <button
                              type="button"
                              className="btn btn-outline"
                              onClick={() => void handleTransition(t.id, 'cancel')}
                            >
                              <Ban size={14} />
                              <span>Annuler</span>
                            </button>
                          </>
                        )}
                      </div>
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
