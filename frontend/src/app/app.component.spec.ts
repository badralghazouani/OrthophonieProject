import { TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import { Router, provideRouter } from '@angular/router';
import { Subject } from 'rxjs';
import { AppComponent } from './app.component';
import { AuthService } from './core/auth.service';
import { UserDto } from './core/models';

describe('AppComponent', () => {
  it('logs out from the navbar and returns to the login page', () => {
    const user = signal<UserDto | null>({
      id: 'u1',
      email: 'ada@ortho.local',
      firstName: 'Ada',
      lastName: 'Lovelace',
      roles: ['MEMBER'],
    });
    const logout$ = new Subject<void>();
    const auth = {
      currentUser: user.asReadonly(),
      isAuthenticated: () => user() !== null,
      logout: jasmine.createSpy('logout').and.callFake(() => {
        user.set(null);
        return logout$;
      }),
    };

    TestBed.configureTestingModule({
      imports: [AppComponent],
      providers: [provideRouter([]), { provide: AuthService, useValue: auth }],
    });
    const navigate = spyOn(TestBed.inject(Router), 'navigate').and.resolveTo(true);
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();

    const logoutLink = Array.from<HTMLAnchorElement>(
      fixture.nativeElement.querySelectorAll('nav a'),
    ).find((a) => a.textContent?.includes('Déconnexion'));
    expect(logoutLink).toBeDefined();
    logoutLink!.click();
    fixture.detectChanges();

    expect(auth.logout).toHaveBeenCalled();
    expect(fixture.nativeElement.textContent).toContain('Connexion');
    expect(navigate).not.toHaveBeenCalled();

    logout$.next();
    logout$.complete();
    expect(navigate).toHaveBeenCalledWith(['/login']);
  });
});
