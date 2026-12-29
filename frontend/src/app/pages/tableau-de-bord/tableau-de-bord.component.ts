import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin, map, of, switchMap } from 'rxjs';

import { ApiService, messageErreur } from '../../api.service';
import { Observation, Page, Parcelle, Recommandation, TYPES_CAPTEUR } from '../../models';

interface Situation {
  parcelle: Parcelle;
  derniere?: Recommandation;
}

@Component({
  selector: 'app-tableau-de-bord',
  imports: [DatePipe, DecimalPipe, RouterLink],
  templateUrl: './tableau-de-bord.component.html',
})
export class TableauDeBordComponent {
  private readonly api = inject(ApiService);
  readonly types = TYPES_CAPTEUR;

  // Les deux services sont charges separement : si l'un est en panne, l'autre reste affiche
  readonly situations = signal<Situation[] | null>(null);
  readonly nombreCapteurs = signal<number | null>(null);
  readonly observations = signal<Page<Observation> | null>(null);
  readonly erreurAnalyse = signal('');
  readonly erreurCollecte = signal('');

  constructor() {
    this.api.parcelles().pipe(
      switchMap((parcelles) => parcelles.length
        ? forkJoin(parcelles.map((parcelle) => this.api.recommandations({ parcelleId: parcelle.id, size: 1 })
            .pipe(map((page): Situation => ({ parcelle, derniere: page.content[0] })))))
        : of([])),
    ).subscribe({
      next: (situations) => this.situations.set(situations),
      error: (e: HttpErrorResponse) => this.erreurAnalyse.set(messageErreur(e)),
    });
    forkJoin([this.api.capteurs(), this.api.observations({ size: 6 })]).subscribe({
      next: ([capteurs, observations]) => {
        this.nombreCapteurs.set(capteurs.length);
        this.observations.set(observations);
      },
      error: (e: HttpErrorResponse) => this.erreurCollecte.set(messageErreur(e)),
    });
  }

  nomParcelle(id: number): string {
    return this.situations()?.find((s) => s.parcelle.id === id)?.parcelle.nom ?? `Parcelle ${id}`;
  }
}
