import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Session } from './session';

/** Sends the visitor to the login page. The real protection is in the API */
export const sessionGuard: CanActivateFn = () =>
  inject(Session).username() !== null || inject(Router).createUrlTree(['/connexion']);
