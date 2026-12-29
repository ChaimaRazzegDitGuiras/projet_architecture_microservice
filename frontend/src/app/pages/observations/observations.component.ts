import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';

import { ApiService, messageErreur } from '../../api.service';
import { Capteur, Observation, Page, Parcelle, TYPES_CAPTEUR } from '../../models';

@Component({
  selector: 'app-observations',
  imports: [DatePipe, DecimalPipe, FormsModule],
  templateUrl: './observations.component.html',
})
export class ObservationsComponent {
  private readonly api = inject(ApiService);
  readonly types = TYPES_CAPTEUR;

  readonly observations = signal<Page<Observation> | null>(null);
  readonly capteurs = signal<Capteur[]>([]);
  readonly parcelles = signal<Parcelle[]>([]);
  readonly erreur = signal('');
  readonly succes = signal('');
  formulaire = { capteur: null as Capteur | null, valeur: null as number | null, date: '' };
  filtres = { parcelleId: null as number | null, capteurId: null as number | null, debut: '', fin: '' };

  constructor() {
    this.api.parcelles().subscribe({
      next: (parcelles) => this.parcelles.set(parcelles),
      error: (e) => this.echec(e),
    });
    this.api.capteurs().subscribe({
      next: (capteurs) => this.capteurs.set(capteurs),
      error: (e) => this.echec(e),
    });
    this.charger();
  }

  charger(page = 0): void {
    this.api.observations({
      parcelleId: this.filtres.parcelleId,
      capteurId: this.filtres.capteurId,
      debut: this.enUtc(this.filtres.debut, '00:00:00'),
      fin: this.enUtc(this.filtres.fin, '23:59:59'),
      page,
      size: 10,
    }).subscribe({
      next: (observations) => this.observations.set(observations),
      error: (e) => this.echec(e),
    });
  }

  ajouter(f: NgForm): void {
    const { capteur, valeur, date } = this.formulaire;
    this.api.ajouterObservation({
      capteurId: capteur!.id!,
      valeur: valeur!,
      date: date ? new Date(date).toISOString() : undefined,
    }).subscribe({
      next: (o) => {
        f.form.markAsUntouched();
        this.erreur.set('');
        this.succes.set(`Mesure de ${o.valeur} ${o.unite} enregistrée.`);
        this.formulaire = { capteur, valeur: null, date: '' };
        this.charger();
      },
      error: (e) => this.echec(e),
    });
  }

  nomParcelle(id: number | null): string {
    return this.parcelles().find((p) => p.id === id)?.nom ?? `Parcelle ${id}`;
  }

  nomCapteur(capteur: Capteur): string {
    return `${this.types[capteur.type].nom} – ${capteur.localisation} (${this.nomParcelle(capteur.parcelleId)})`;
  }

  /** L'utilisateur choisit un jour a l'heure locale, le backend attend une date UTC. */
  private enUtc(jour: string, heure: string): string {
    return jour ? new Date(`${jour}T${heure}`).toISOString() : '';
  }

  private echec(e: HttpErrorResponse): void {
    this.succes.set('');
    this.erreur.set(messageErreur(e));
  }
}
