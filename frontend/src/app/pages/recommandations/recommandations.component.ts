import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { ApiService, messageErreur } from '../../api.service';
import { Comparaison, Modele, Page, Parcelle, Recommandation } from '../../models';

@Component({
  selector: 'app-recommandations',
  imports: [DatePipe, DecimalPipe, FormsModule, RouterLink],
  templateUrl: './recommandations.component.html',
})
export class RecommandationsComponent {
  private readonly api = inject(ApiService);

  readonly parcelles = signal<Parcelle[] | null>(null);
  readonly modeles = signal<Modele[]>([]);
  readonly resultat = signal<Recommandation | null>(null);
  readonly comparaison = signal<Comparaison[]>([]);
  readonly historique = signal<Page<Recommandation> | null>(null);
  readonly enCours = signal(false);
  readonly erreur = signal('');
  parcelleId: number | null = Number(inject(ActivatedRoute).snapshot.queryParamMap.get('parcelle')) || null;
  versionModele = 'v2';

  constructor() {
    this.api.parcelles().subscribe({
      next: (parcelles) => {
        this.parcelles.set(parcelles);
        if (!parcelles.some((p) => p.id === this.parcelleId)) {
          this.parcelleId = parcelles[0]?.id ?? null;
        }
        this.changerParcelle();
      },
      error: (e) => this.echec(e),
    });
    this.api.modeles().subscribe({
      next: (modeles) => this.modeles.set(modeles),
      error: (e) => this.echec(e),
    });
  }

  changerParcelle(): void {
    this.resultat.set(null);
    this.comparaison.set([]);
    this.erreur.set('');
    this.chargerHistorique();
  }

  chargerHistorique(page = 0): void {
    if (this.parcelleId) {
      this.api.recommandations({ parcelleId: this.parcelleId, page, size: 5 }).subscribe({
        next: (historique) => this.historique.set(historique),
        error: (e) => this.echec(e),
      });
    }
  }

  generer(): void {
    this.demarrer();
    this.api.genererRecommandation(this.parcelleId!, this.versionModele).subscribe({
      next: (recommandation) => {
        this.enCours.set(false);
        this.resultat.set(recommandation);
        this.chargerHistorique();
      },
      error: (e) => this.echec(e),
    });
  }

  comparer(): void {
    this.demarrer();
    this.api.comparerModeles(this.parcelleId!).subscribe({
      next: (comparaison) => {
        this.enCours.set(false);
        this.comparaison.set(comparaison);
      },
      error: (e) => this.echec(e),
    });
  }

  /** Longueur de la barre, en % de la plus grande quantite. */
  largeur(quantite: number): number {
    const max = Math.max(...this.comparaison().map((c) => c.quantiteEau ?? 0));
    return max ? (quantite / max) * 100 : 0;
  }

  private demarrer(): void {
    this.enCours.set(true);
    this.erreur.set('');
    this.resultat.set(null);
    this.comparaison.set([]);
  }

  private echec(e: HttpErrorResponse): void {
    this.enCours.set(false);
    this.erreur.set(messageErreur(e));
  }
}
