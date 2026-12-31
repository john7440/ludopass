import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { Session } from './session';

/** Goes back to the login page when the API has closed the session */
export const sessionExpired: HttpInterceptorFn = (request, next) => {
  const session = inject(Session);
  const router = inject(Router);

  return next(request).pipe(
    tap({
      error: (response: HttpErrorResponse) => {
        if (response.status === 401 && session.username() !== null) {
          session.forget();
          router.navigateByUrl('/connexion');
        }
      },
    }),
  );
};
