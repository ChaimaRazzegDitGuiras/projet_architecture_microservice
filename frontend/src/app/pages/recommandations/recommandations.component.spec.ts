import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { RecommandationsComponent } from './recommandations.component';

const PAGE_VIDE = { content: [], page: { size: 5, number: 0, totalElements: 0, totalPages: 0 } };

describe('RecommandationsComponent', () => {
  let page: ComponentFixture<RecommandationsComponent>;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [RecommandationsComponent],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    page = TestBed.createComponent(RecommandationsComponent);
    http.expectOne('/analyse/api/parcelles').flush([{ id: 7, nom: 'Sfax', surface: 2 }]);
    http.expectOne('/analyse/api/modeles').flush([]);
    http.expectOne((r) => r.url === '/analyse/api/recommandations').flush(PAGE_VIDE);
  });

  afterEach(() => http.verify());

  it('affiche la quantite et previent si la fiabilite est degradee', () => {
    page.componentInstance.generer();
    const appel = http.expectOne({ method: 'POST', url: '/analyse/api/recommandations' });
    expect(appel.request.body).toEqual({ parcelleId: 7, versionModele: 'v2' });
    appel.flush({ id: 1, quantiteEau: 242.2, fiabilite: 'DEGRADEE', justification: 'Copies locales' });
    http.expectOne((r) => r.method === 'GET').flush(PAGE_VIDE);
    page.detectChanges();

    const resultat = page.nativeElement.querySelector('.resultat').textContent;
    expect(resultat).toContain('242.2');
    expect(resultat).toContain('Fiabilité dégradée');
  });

  it('affiche l\'erreur du service et permet de recommencer', () => {
    page.componentInstance.generer();
    http.expectOne({ method: 'POST', url: '/analyse/api/recommandations' })
      .flush({ detail: "Aucune mesure d'ET0" }, { status: 422, statusText: 'Unprocessable Content' });
    page.detectChanges();

    expect(page.nativeElement.querySelector('.erreur').textContent).toContain('ET0');
    expect(page.componentInstance.enCours()).toBeFalse();
  });

  it('compare les modeles meme si l\'un est impossible', () => {
    page.componentInstance.comparer();
    http.expectOne('/analyse/api/recommandations/comparaison?parcelleId=7').flush([
      { versionModele: 'v1', quantiteEau: 455.6, message: 'ok' },
      { versionModele: 'v2', quantiteEau: null, message: 'Aucune humidité' },
    ]);
    page.detectChanges();

    expect(page.nativeElement.querySelectorAll('.barre').length).toBe(2);
    expect(page.nativeElement.querySelectorAll('.piste').length).toBe(1);
  });
});
