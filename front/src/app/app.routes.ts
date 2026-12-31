import { Routes } from '@angular/router';
import { Home } from './pages/home/home';
import { NotFound } from './pages/not-found/not-found';
import { sessionGuard } from './account/session-guard';

export const routes: Routes = [
  { path: '', component: Home, title: 'LudoPass', canActivate: [sessionGuard] },
  {
    path: 'jeux/ajouter',
    loadComponent: () => import('./pages/game-add/game-add').then((file) => file.GameAdd),
    title: 'Ajouter un jeu - LudoPass',
    canActivate: [sessionGuard],
  },
  {
    path: 'connexion',
    loadComponent: () => import('./pages/login/login').then((file) => file.Login),
    title: 'Se connecter - LudoPass',
  },
  {
    path: 'inscription',
    loadComponent: () => import('./pages/register/register').then((file) => file.Register),
    title: 'Créer un compte - LudoPass',
  },
  { path: '**', component: NotFound, title: 'Page introuvable - LudoPass' },
];
