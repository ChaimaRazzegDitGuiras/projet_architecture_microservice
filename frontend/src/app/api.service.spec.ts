import { HttpErrorResponse, provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { ApiService, messageErreur } from './api.service';

describe('ApiService', () => {
  let api: ApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    api = TestBed.inject(ApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it("n'envoie pas les filtres vides", () => {
    api.capteurs({ type: '', parcelleId: null, recherche: 'rang' }).subscribe();

    http.expectOne('/collecte/api/capteurs?recherche=rang').flush([]);
  });

  it('cree un nouveau capteur et modifie un capteur existant', () => {
    api.enregistrerCapteur({ type: 'PLUVIOMETRE', parcelleId: 1, localisation: 'Entrée' }).subscribe();
    api.enregistrerCapteur({ id: 4, type: 'PLUVIOMETRE', parcelleId: 1, localisation: 'Portail' }).subscribe();

    expect(http.expectOne('/collecte/api/capteurs').request.method).toBe('POST');
    expect(http.expectOne('/collecte/api/capteurs/4').request.method).toBe('PUT');
  });

  it('affiche le message du service, ou un message general en cas de panne', () => {
    expect(messageErreur(new HttpErrorResponse({ status: 400, error: { detail: 'Valeur hors limites' } })))
      .toBe('Valeur hors limites');
    expect(messageErreur(new HttpErrorResponse({ status: 503, error: null }))).toContain('indisponible');
  });
});
