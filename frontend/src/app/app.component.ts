import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  templateUrl: './app.component.html',
})
export class AppComponent {
  readonly liens = [
    { chemin: '/', nom: 'Tableau de bord' },
    { chemin: '/parcelles', nom: 'Parcelles' },
    { chemin: '/capteurs', nom: 'Capteurs' },
    { chemin: '/observations', nom: 'Observations' },
    { chemin: '/recommandations', nom: 'Recommandations' },
  ];
}
