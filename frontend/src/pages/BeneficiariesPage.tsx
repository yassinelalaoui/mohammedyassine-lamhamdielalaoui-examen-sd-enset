import React, { useEffect, useState } from 'react';
import { Eye, Plus, Users } from 'lucide-react';
import { beneficiaryApi } from '../api/beneficiaryApi';
import { ApiError } from '../api/httpClient';
import { useNotification } from '../context/NotificationContext';
import { Beneficiary, BeneficiaryType } from '../types/banking';

const RIB_REGEX = /^\d{24}$/;

export const BeneficiariesPage: React.FC = () => {
  const { notify } = useNotification();

  const [beneficiaries, setBeneficiaries] = useState<Beneficiary[]>([]);
  const [selected, setSelected] = useState<Beneficiary | null>(null);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const [nom, setNom] = useState('');
  const [prenom, setPrenom] = useState('');
  const [rib, setRib] = useState('');
  const [typePersonne, setTypePersonne] = useState<BeneficiaryType>('PHYSIQUE');
  const [formErrors, setFormErrors] = useState<Record<string, string>>({});

  const loadBeneficiaries = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await beneficiaryApi.getAll();
      setBeneficiaries(data);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Erreur lors du chargement des bénéficiaires.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadBeneficiaries();
  }, []);

  const validate = (): boolean => {
    const errors: Record<string, string> = {};
    const cleanRib = rib.replace(/\s+/g, '');

    if (!nom.trim()) {
      errors.nom = 'Le nom est obligatoire.';
    }
    if (typePersonne === 'PHYSIQUE' && !prenom.trim()) {
      errors.prenom = 'Le prénom est obligatoire pour une personne physique.';
    }
    if (!RIB_REGEX.test(cleanRib)) {
      errors.rib = 'Le RIB marocain doit contenir exactement 24 chiffres.';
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
      const created = await beneficiaryApi.create({
        nom: nom.trim(),
        prenom: prenom.trim(),
        rib: rib.replace(/\s+/g, ''),
        typePersonne,
      });
      setBeneficiaries((prev) => [created, ...prev]);
      setSelected(created);
      setNom('');
      setPrenom('');
      setRib('');
      setFormErrors({});
      notify('Bénéficiaire ajouté avec succès.', 'success');
    } catch (err) {
      const msg = err instanceof ApiError ? err.message : "Impossible d'ajouter le bénéficiaire.";
      setError(msg);
      notify(msg, 'error');
    } finally {
      setSubmitting(false);
    }
  };

  const handleInspect = async (id: string) => {
    try {
      const detail = await beneficiaryApi.getById(id);
      setSelected(detail);
    } catch (err) {
      const msg = err instanceof ApiError ? err.message : 'Impossible de consulter ce bénéficiaire.';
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
          <h2 style={{ margin: 0, fontSize: '1.05rem' }}>Ajouter un bénéficiaire</h2>
        </div>

        <form onSubmit={handleCreate} noValidate>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(210px, 1fr))', gap: '1rem' }}>
            <div className="form-group">
              <label htmlFor="ben-type">Type de personne</label>
              <select
                id="ben-type"
                className="form-control"
                value={typePersonne}
                onChange={(e) => setTypePersonne(e.target.value as BeneficiaryType)}
              >
                <option value="PHYSIQUE">PHYSIQUE</option>
                <option value="MORALE">MORALE</option>
              </select>
            </div>

            <div className="form-group">
              <label htmlFor="ben-nom">Nom / Raison sociale</label>
              <input
                id="ben-nom"
                type="text"
                className="form-control"
                value={nom}
                onChange={(e) => setNom(e.target.value)}
                placeholder="ex: Alami"
              />
              {formErrors.nom && <span className="field-error">{formErrors.nom}</span>}
            </div>

            <div className="form-group">
              <label htmlFor="ben-prenom">Prénom</label>
              <input
                id="ben-prenom"
                type="text"
                className="form-control"
                value={prenom}
                onChange={(e) => setPrenom(e.target.value)}
                placeholder="ex: Sara"
              />
              {formErrors.prenom && <span className="field-error">{formErrors.prenom}</span>}
            </div>

            <div className="form-group">
              <label htmlFor="ben-rib">RIB (24 chiffres)</label>
              <input
                id="ben-rib"
                type="text"
                className="form-control"
                value={rib}
                onChange={(e) => setRib(e.target.value)}
                placeholder="007780000012345678901234"
              />
              {formErrors.rib && <span className="field-error">{formErrors.rib}</span>}
            </div>
          </div>

          <button type="submit" className="btn btn-primary" disabled={submitting}>
            {submitting ? 'Enregistrement...' : 'Ajouter le bénéficiaire'}
          </button>
        </form>
      </div>

      {selected && (
        <div className="card" aria-label="Détails du bénéficiaire">
          <h3 style={{ marginTop: 0, fontSize: '1rem' }}>Détails du bénéficiaire</h3>
          <p style={{ margin: '0.25rem 0' }}>
            <strong>Nom complet :</strong> {selected.prenom} {selected.nom} ({selected.typePersonne})
          </p>
          <p style={{ margin: '0.25rem 0' }}>
            <strong>RIB :</strong> <code>{selected.rib}</code>
          </p>
          <p style={{ margin: '0.25rem 0', color: 'var(--text-muted)', fontSize: '0.85rem' }}>
            <strong>Identifiant :</strong> {selected.id}
          </p>
        </div>
      )}

      <div className="card">
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1rem' }}>
          <Users size={18} />
          <h2 style={{ margin: 0, fontSize: '1.05rem' }}>Liste des bénéficiaires ({beneficiaries.length})</h2>
        </div>

        {loading ? (
          <p role="status">Chargement des bénéficiaires...</p>
        ) : beneficiaries.length === 0 ? (
          <p style={{ color: 'var(--text-muted)', margin: 0 }}>Aucun bénéficiaire enregistré.</p>
        ) : (
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>Nom</th>
                  <th>Prénom</th>
                  <th>Type</th>
                  <th>RIB</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {beneficiaries.map((b) => (
                  <tr key={b.id}>
                    <td>{b.nom}</td>
                    <td>{b.prenom || '—'}</td>
                    <td>{b.typePersonne}</td>
                    <td>
                      <code>{b.rib}</code>
                    </td>
                    <td>
                      <button
                        type="button"
                        className="btn btn-outline"
                        onClick={() => void handleInspect(b.id)}
                      >
                        <Eye size={15} />
                        <span>Consulter</span>
                      </button>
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
