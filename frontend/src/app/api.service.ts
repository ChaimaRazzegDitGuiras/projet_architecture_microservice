import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import {
  Capteur, Comparaison, Modele, NouvelleObservation, Observation, Page, Parcelle, Recommandation,
} from './models';

type Filtres = Record<string, string | number | null | undefined>;

/** Tous les appels passent par la Gateway, qui choisit le microservice selon le debut du chemin. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly collecte = '/collecte/api';
  private readonly analyse = '/analyse/api';

  parcelles(): Observable<Parcelle[]> {
    return this.http.get<Parcelle[]>(`${this.analyse}/parcelles`);
  }

  enregistrerParcelle(parcelle: Parcelle): Observable<Parcelle> {
    const url = `${this.analyse}/parcelles`;
    return parcelle.id
      ? this.http.put<Parcelle>(`${url}/${parcelle.id}`, parcelle)
      : this.http.post<Parcelle>(url, parcelle);
  }

  supprimerParcelle(id: number): Observable<void> {
    return this.http.delete<void>(`${this.analyse}/parcelles/${id}`);
  }

  capteurs(filtres: Filtres = {}): Observable<Capteur[]> {
    return this.http.get<Capteur[]>(`${this.collecte}/capteurs`, { params: this.params(filtres) });
  }

  enregistrerCapteur(capteur: Capteur): Observable<Capteur> {
    const url = `${this.collecte}/capteurs`;
    return capteur.id
      ? this.http.put<Capteur>(`${url}/${capteur.id}`, capteur)
      : this.http.post<Capteur>(url, capteur);
  }

  supprimerCapteur(id: number): Observable<void> {
    return this.http.delete<void>(`${this.collecte}/capteurs/${id}`);
  }

  observations(filtres: Filtres = {}): Observable<Page<Observation>> {
    return this.http.get<Page<Observation>>(`${this.collecte}/observations`, { params: this.params(filtres) });
  }

  ajouterObservation(observation: NouvelleObservation): Observable<Observation> {
    return this.http.post<Observation>(`${this.collecte}/observations`, observation);
  }

  modeles(): Observable<Modele[]> {
    return this.http.get<Modele[]>(`${this.analyse}/modeles`);
  }

  recommandations(filtres: Filtres = {}): Observable<Page<Recommandation>> {
    return this.http.get<Page<Recommandation>>(`${this.analyse}/recommandations`, { params: this.params(filtres) });
  }

  genererRecommandation(parcelleId: number, versionModele: string): Observable<Recommandation> {
    return this.http.post<Recommandation>(`${this.analyse}/recommandations`, { parcelleId, versionModele });
  }

  comparerModeles(parcelleId: number): Observable<Comparaison[]> {
    return this.http.get<Comparaison[]>(`${this.analyse}/recommandations/comparaison`, { params: { parcelleId } });
  }

  /** Les filtres vides ne sont pas envoyes. */
  private params(filtres: Filtres): Record<string, string | number> {
    return Object.fromEntries(
      Object.entries(filtres).filter(([, valeur]) => valeur !== null && valeur !== undefined && valeur !== ''),
    ) as Record<string, string | number>;
  }
}

/** Message a afficher : celui du microservice s'il en donne un, sinon un message general. */
export function messageErreur(erreur: HttpErrorResponse): string {
  if (erreur.error?.detail) {
    return erreur.error.detail;
  }
  return erreur.status === 0 || erreur.status >= 500
    ? 'Le service est indisponible pour le moment. Réessayez dans quelques instants.'
    : `La demande a échoué (erreur ${erreur.status}).`;
}
