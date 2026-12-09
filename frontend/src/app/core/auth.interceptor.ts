import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthService } from './auth.service';

const AUTH_ENDPOINTS = `${environment.apiUrl}/api/auth/`;

/**
 * Attaches the JWT as a Bearer header to requests sent to our API (never to third parties), and
 * when the API answers 401 to an authenticated call (token expired, revoked by a logout elsewhere
 * or by a password reset) clears the session and sends the user back to the login page.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const isApiCall = req.url.startsWith(environment.apiUrl);
  const token = isApiCall ? auth.token : null;
  if (token && !req.headers.has('Authorization')) {
    req = req.clone({ setHeaders: { Authorization: `Bearer ${token}` } });
  }

  return next(req).pipe(
    catchError((err: unknown) => {
      if (
        err instanceof HttpErrorResponse &&
        err.status === 401 &&
        token &&
        !req.url.startsWith(AUTH_ENDPOINTS)
      ) {
        auth.clearSession();
        void router.navigate(['/login'], {
          queryParams: { redirect: router.url, expired: 1 },
        });
      }
      return throwError(() => err);
    }),
  );
};
