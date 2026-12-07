export type BeneficiaryType = 'PHYSIQUE' | 'MORALE';

export interface Beneficiary {
  id: string;
  nom: string;
  prenom: string;
  rib: string;
  typePersonne: BeneficiaryType;
}

export interface CreateBeneficiaryPayload {
  nom: string;
  prenom: string;
  rib: string;
  typePersonne: BeneficiaryType;
}

export type TransferType = 'NORMAL' | 'INSTANT';
export type TransferStatus = 'PENDING' | 'EXECUTED' | 'REJECTED' | 'CANCELED';

export interface Transfer {
  id: string;
  beneficiaryId: string;
  ribSource: string;
  montant: number;
  description: string;
  date: string;
  type: TransferType;
  etat: TransferStatus;
}

export interface CreateTransferPayload {
  beneficiaryId: string;
  ribSource: string;
  montant: number;
  description: string;
  type: TransferType;
}

export interface ChatRequestPayload {
  message: string;
  clientId?: string;
}

export interface ChatResponsePayload {
  reply: string;
  toolsUsed: string[];
  provider: string;
  model: string;
}

export type UserRole = 'CLIENT' | 'ADMIN';

export interface UserSession {
  clientId: string;
  displayName: string;
  role: UserRole;
}
