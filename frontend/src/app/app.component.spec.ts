import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { AppComponent } from './app.component';

describe('AppComponent', () => {
  it('affiche le menu avec les cinq pages', () => {
    TestBed.configureTestingModule({ imports: [AppComponent], providers: [provideRouter([])] });
    const page = TestBed.createComponent(AppComponent);
    page.detectChanges();

    expect(page.nativeElement.querySelectorAll('nav a').length).toBe(5);
  });
});
