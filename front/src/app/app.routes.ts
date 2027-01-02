import { Routes } from '@angular/router';
import { Library } from './pages/library/library';
import { NotFound } from './pages/not-found/not-found';
import { sessionGuard } from './account/session-guard';

export const routes: Routes = [
  { path: '', component: Library, title: 'LudoPass', canActivate: [sessionGuard] },
  {
    path: 'tableau-de-bord',
    loadComponent: () => import('./pages/dashboard/dashboard').then((file) => file.Dashboard),
    title: 'Tableau de bord - LudoPass',
    canActivate: [sessionGuard],
  },
  {
    path: 'catalogue',
    loadComponent: () => import('./pages/catalog/catalog').then((file) => file.Catalog),
    title: 'Catalogue - LudoPass',
    canActivate: [sessionGuard],
  },
  {
    path: 'catalogue/:gameId/ranger',
    loadComponent: () => import('./pages/library-add/library-add').then((file) => file.LibraryAdd),
    title: 'Ajouter à ma collection - LudoPass',
    canActivate: [sessionGuard],
  },
  {
    path: 'catalogue/rechercher',
    loadComponent: () => import('./pages/game-search/game-search').then((file) => file.GameSearch),
    title: 'Rechercher un jeu - LudoPass',
    canActivate: [sessionGuard],
  },
  {
    path: 'catalogue/ajouter',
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
