import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';

import { ApiService, messageErreur } from '../../api.service';
import { Capteur, Parcelle, TYPES_CAPTEUR, TypeCapteur } from '../../models';

const NOUVEAU_CAPTEUR: Capteur = { type: 'HUMIDITE_SOL', parcelleId: null, localisation: '' };

@Component({
  selector: 'app-capteurs',
  imports: [FormsModule],
  templateUrl: './capteurs.component.html',
})
export class CapteursComponent {
  private readonly api = inject(ApiService);
  readonly types = TYPES_CAPTEUR;
  readonly codesTypes = Object.keys(TYPES_CAPTEUR) as TypeCapteur[];

  readonly capteurs = signal<Capteur[] | null>(null);
  readonly parcelles = signal<Parcelle[]>([]);
  readonly erreur = signal('');
  readonly succes = signal('');
  formulaire: Capteur = { ...NOUVEAU_CAPTEUR };
  filtres = { type: '', parcelleId: null as number | null, recherche: '' };

  constructor() {
    this.api.parcelles().subscribe({
      next: (parcelles) => this.parcelles.set(parcelles),
      error: (e) => this.echec(e),
    });
    this.charger();
  }

  charger(): void {
    this.api.capteurs(this.filtres).subscribe({
      next: (capteurs) => this.capteurs.set(capteurs),
      error: (e) => this.echec(e),
    });
  }

  nomParcelle(id: number | null): string {
    return this.parcelles().find((p) => p.id === id)?.nom ?? `Parcelle ${id}`;
  }

  modifier(capteur: Capteur): void {
    this.formulaire = { ...capteur };
  }

  annuler(): void {
    this.formulaire = { ...NOUVEAU_CAPTEUR };
  }

  enregistrer(f: NgForm): void {
    this.api.enregistrerCapteur(this.formulaire).subscribe({
      next: (capteur) => {
        f.form.markAsUntouched();
        this.annuler();
        this.reussite(`Le capteur « ${capteur.localisation} » est enregistré.`);
      },
      error: (e) => this.echec(e),
    });
  }

  supprimer(capteur: Capteur): void {
    if (!confirm(`Supprimer le capteur « ${capteur.localisation} » ?`)) {
      return;
    }
    this.api.supprimerCapteur(capteur.id!).subscribe({
      next: () => this.reussite(`Le capteur « ${capteur.localisation} » est supprimé.`),
      error: (e) => this.echec(e),
    });
  }

  private reussite(message: string): void {
    this.erreur.set('');
    this.succes.set(message);
    this.charger();
  }

  private echec(e: HttpErrorResponse): void {
    this.succes.set('');
    this.erreur.set(messageErreur(e));
  }
}
