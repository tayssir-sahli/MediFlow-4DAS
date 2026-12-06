export type TypeNotification =
  | 'INSCRIPTION'
  | 'RDV_CONFIRME'
  | 'RDV_ANNULE'
  | 'RAPPEL_RDV'
  | 'CONSULTATION_TERMINEE'
  | 'ORDONNANCE_EMISE'
  | 'MEDICAMENT_DELIVRE'
  | 'STOCK_FAIBLE'
  | 'FACTURE_CREEE'
  | 'PAIEMENT_CONFIRME';

export type Canal = 'EMAIL' | 'APP';

export type TypeStatistique = 'RDV_PAR_JOUR' | 'ORDONNANCES_EMISES' | 'MEDICAMENTS_DELIVRES' | 'ALERTES_STOCK';

// ---------- Réponses du backend (notification-service) ----------

export interface Notification {
  id: string;
  userId: number;
  type: TypeNotification;
  titre: string;
  message: string;
  canal: Canal;
  lue: boolean;
  dateEnvoi: string;
}

export interface Compteur {
  nonLues: number;
}

export interface MiseAJour {
  modifiees: number;
}

export interface Statistique {
  type: TypeStatistique;
  periode: string;
  valeur: number;
}
