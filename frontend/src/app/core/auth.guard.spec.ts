import { TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import {
  ActivatedRouteSnapshot,
  Router,
  RouterStateSnapshot,
  UrlTree,
  provideRouter,
} from '@angular/router';
import { authGuard, guestGuard } from './auth.guard';
import { AuthService } from './auth.service';

describe('auth guards', () => {
  const loggedIn = signal(false);
  const fakeAuth = {
    isAuthenticated: loggedIn.asReadonly(),
    get token() {
      return loggedIn() ? 'jwt-1' : null;
    },
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), { provide: AuthService, useValue: fakeAuth }],
    });
  });

  const run = (guard: typeof authGuard, url = '/my-enrollments') =>
    TestBed.runInInjectionContext(() =>
      guard({} as ActivatedRouteSnapshot, { url } as RouterStateSnapshot),
    );
  const serialize = (tree: unknown) => TestBed.inject(Router).serializeUrl(tree as UrlTree);

  it('authGuard lets a signed-in user through', () => {
    loggedIn.set(true);
    expect(run(authGuard)).toBeTrue();
  });

  it('authGuard sends a guest to /login with the requested url', () => {
    loggedIn.set(false);
    expect(serialize(run(authGuard))).toBe('/login?redirect=%2Fmy-enrollments');
  });

  it('guestGuard sends a signed-in user to the catalog', () => {
    loggedIn.set(true);
    expect(serialize(run(guestGuard, '/login'))).toBe('/catalog');
  });

  it('guestGuard lets a guest through', () => {
    loggedIn.set(false);
    expect(run(guestGuard, '/login')).toBeTrue();
  });
});
