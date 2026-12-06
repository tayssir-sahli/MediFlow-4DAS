import { Gravite, TypeDocument } from './dossier.models';
import { TypeNotification } from './notification.models';

export const LIBELLE_GRAVITE: Record<Gravite, string> = {
  LEGERE: 'Légère',
  MODEREE: 'Modérée',
  GRAVE: 'Grave',
};

/** Classes Bootstrap 4 de la pastille de gravité */
export const CLASSE_GRAVITE: Record<Gravite, string> = {
  LEGERE: 'badge-success',
  MODEREE: 'badge-warning',
  GRAVE: 'badge-danger',
};

export const LIBELLE_TYPE_DOCUMENT: Record<TypeDocument, string> = {
  ANALYSE: 'Analyse',
  RADIO: 'Radiographie',
  COMPTE_RENDU: 'Compte rendu',
  AUTRE: 'Autre',
};

export const LIBELLE_TYPE_NOTIFICATION: Record<TypeNotification, string> = {
  INSCRIPTION: 'Inscription',
  RDV_CONFIRME: 'Rendez-vous',
  RDV_ANNULE: 'Annulation',
  RAPPEL_RDV: 'Rappel',
  CONSULTATION_TERMINEE: 'Consultation',
  ORDONNANCE_EMISE: 'Ordonnance',
  MEDICAMENT_DELIVRE: 'Pharmacie',
  STOCK_FAIBLE: 'Stock',
  FACTURE_CREEE: 'Facture',
  PAIEMENT_CONFIRME: 'Paiement',
};

/** Classes Bootstrap 4 de la pastille du type de notification */
export const CLASSE_TYPE_NOTIFICATION: Record<TypeNotification, string> = {
  INSCRIPTION: 'badge-primary',
  RDV_CONFIRME: 'badge-primary',
  RDV_ANNULE: 'badge-danger',
  RAPPEL_RDV: 'badge-warning',
  CONSULTATION_TERMINEE: 'badge-info',
  ORDONNANCE_EMISE: 'badge-success',
  MEDICAMENT_DELIVRE: 'badge-success',
  STOCK_FAIBLE: 'badge-danger',
  FACTURE_CREEE: 'badge-secondary',
  PAIEMENT_CONFIRME: 'badge-success',
};
