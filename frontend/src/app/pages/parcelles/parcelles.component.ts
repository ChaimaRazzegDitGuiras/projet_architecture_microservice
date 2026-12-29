import { DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';

import { ApiService, messageErreur } from '../../api.service';
import { Parcelle } from '../../models';

/** Valeurs par defaut du service Analyse : olivier irrigue, sol sablo-limoneux, goutte-a-goutte. */
const NOUVELLE_PARCELLE: Parcelle = {
  nom: '', surface: null, kc: 0.7, profondeurRacines: 1.2, capaciteChamp: 23, pointFletrissement: 11,
  fractionEpuisement: 0.65, efficience: 0.9,
};

@Component({
  selector: 'app-parcelles',
  imports: [DecimalPipe, FormsModule],
  templateUrl: './parcelles.component.html',
})
export class ParcellesComponent {
  private readonly api = inject(ApiService);

  readonly parcelles = signal<Parcelle[] | null>(null);
  readonly erreur = signal('');
  readonly succes = signal('');
  formulaire: Parcelle = { ...NOUVELLE_PARCELLE };

  constructor() {
    this.charger();
  }

  charger(): void {
    this.api.parcelles().subscribe({
      next: (parcelles) => this.parcelles.set(parcelles),
      error: (e) => this.echec(e),
    });
  }

  modifier(parcelle: Parcelle): void {
    this.formulaire = { ...parcelle };
  }

  annuler(): void {
    this.formulaire = { ...NOUVELLE_PARCELLE };
  }

  enregistrer(f: NgForm): void {
    this.api.enregistrerParcelle(this.formulaire).subscribe({
      next: (parcelle) => {
        f.form.markAsUntouched();
        this.annuler();
        this.reussite(`« ${parcelle.nom} » est enregistrée.`);
      },
      error: (e) => this.echec(e),
    });
  }

  supprimer(parcelle: Parcelle): void {
    if (!confirm(`Supprimer la parcelle « ${parcelle.nom} » ?`)) {
      return;
    }
    this.api.supprimerParcelle(parcelle.id!).subscribe({
      next: () => this.reussite(`« ${parcelle.nom} » est supprimée.`),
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
