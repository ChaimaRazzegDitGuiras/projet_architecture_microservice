export type TypeCapteur = 'HUMIDITE_SOL' | 'PLUVIOMETRE' | 'STATION_ET0';
export type Fiabilite = 'NORMALE' | 'DEGRADEE';

/** Memes unites et limites que le service Collecte, qui reste le seul a decider. */
export const TYPES_CAPTEUR: Record<TypeCapteur, { nom: string; unite: string; max: number }> = {
  HUMIDITE_SOL: { nom: 'Humidité du sol', unite: '%', max: 100 },
  PLUVIOMETRE: { nom: 'Pluviomètre', unite: 'mm', max: 500 },
  STATION_ET0: { nom: 'Station ET0', unite: 'mm/jour', max: 20 },
};

export interface Parcelle {
  id?: number;
  nom: string;
  surface: number | null;
  kc?: number | null;
  profondeurRacines?: number | null;
  capaciteChamp?: number | null;
  pointFletrissement?: number | null;
  fractionEpuisement?: number | null;
  efficience?: number | null;
}

export interface Capteur {
  id?: number;
  type: TypeCapteur;
  parcelleId: number | null;
  localisation: string;
}

export interface Observation {
  id: number;
  capteurId: number;
  valeur: number;
  unite: string;
  date: string;
  typeCapteur: TypeCapteur;
  parcelleId: number;
}

export interface NouvelleObservation {
  capteurId: number;
  valeur: number;
  date?: string;
}

export interface Modele {
  id: number;
  type: string;
  version: string;
  dateApprentissage: string;
  precision: number | null;
}

export interface Recommandation {
  id: number;
  parcelleId: number;
  quantiteEau: number;
  justification: string;
  dateCalcul: string;
  versionModele: string;
  fiabilite: Fiabilite;
  parametresUtilises: string;
}

export interface Comparaison {
  versionModele: string;
  quantiteEau: number | null;
  besoinNet: number | null;
  fiabilite: Fiabilite | null;
  message: string;
}

export interface Page<T> {
  content: T[];
  page: { size: number; number: number; totalElements: number; totalPages: number };
}
