import { Routes } from '@angular/router';
import { Home } from './pages/home/home';
import { NotFound } from './pages/not-found/not-found';

export const routes: Routes = [
  { path: '', component: Home, title: 'LudoPass' },
  {
    path: 'jeux/ajouter',
    loadComponent: () => import('./pages/game-add/game-add').then((file) => file.GameAdd),
    title: 'Ajouter un jeu - LudoPass',
  },
  { path: '**', component: NotFound, title: 'Page introuvable - LudoPass' },
];
