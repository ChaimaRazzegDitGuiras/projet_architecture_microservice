import { Routes } from '@angular/router';

import { CapteursComponent } from './pages/capteurs/capteurs.component';
import { ObservationsComponent } from './pages/observations/observations.component';
import { ParcellesComponent } from './pages/parcelles/parcelles.component';
import { RecommandationsComponent } from './pages/recommandations/recommandations.component';
import { TableauDeBordComponent } from './pages/tableau-de-bord/tableau-de-bord.component';

export const routes: Routes = [
  { path: '', component: TableauDeBordComponent, title: 'Tableau de bord' },
  { path: 'parcelles', component: ParcellesComponent, title: 'Parcelles' },
  { path: 'capteurs', component: CapteursComponent, title: 'Capteurs' },
  { path: 'observations', component: ObservationsComponent, title: 'Observations' },
  { path: 'recommandations', component: RecommandationsComponent, title: 'Recommandations' },
  { path: '**', redirectTo: '' },
];
