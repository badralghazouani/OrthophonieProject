import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { ActivatedRoute, Router, convertToParamMap, provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { LoginComponent } from './login.component';
import { AuthService } from '../../core/auth.service';
import { AuthResponse } from '../../core/models';

describe('LoginComponent', () => {
  let fixture: ComponentFixture<LoginComponent>;
  let auth: jasmine.SpyObj<AuthService>;
  let navigateByUrl: jasmine.Spy;

  function setup(params: Record<string, string> = {}): void {
    auth = jasmine.createSpyObj<AuthService>('AuthService', ['login']);
    TestBed.configureTestingModule({
      imports: [LoginComponent],
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: auth },
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { queryParamMap: convertToParamMap(params) } },
        },
      ],
    });
    navigateByUrl = spyOn(TestBed.inject(Router), 'navigateByUrl').and.resolveTo(true);
    fixture = TestBed.createComponent(LoginComponent);
    fixture.detectChanges();
  }

  function fillAndSubmit(): void {
    for (const [id, value] of [
      ['email', 'ada@ortho.local'],
      ['password', 'password123'],
    ]) {
      const input: HTMLInputElement = fixture.nativeElement.querySelector(`#${id}`);
      input.value = value;
      input.dispatchEvent(new Event('input'));
    }
    fixture.nativeElement.querySelector('form').dispatchEvent(new Event('submit'));
    fixture.detectChanges();
  }

  it('links to the forgot-password page', () => {
    setup();
    const link: HTMLAnchorElement = fixture.nativeElement.querySelector('.forgot a');
    expect(link.getAttribute('href')).toBe('/forgot-password');
  });

  it('confirms a successful password reset', () => {
    setup({ reset: '1' });
    expect(fixture.nativeElement.querySelector('.success').textContent).toContain('modifié');
  });

  it('explains an expired session', () => {
    setup({ expired: '1' });
    expect(fixture.nativeElement.textContent).toContain('session a expiré');
  });

  it('redirects to the requested page after login', () => {
    setup({ redirect: '/my-enrollments' });
    auth.login.and.returnValue(of({} as AuthResponse));
    fillAndSubmit();
    expect(navigateByUrl).toHaveBeenCalledWith('/my-enrollments');
  });

  it('shows invalid credentials on 401', () => {
    setup();
    auth.login.and.returnValue(
      throwError(() => new HttpErrorResponse({ status: 401, statusText: 'Unauthorized' })),
    );
    fillAndSubmit();
    expect(fixture.nativeElement.querySelector('.error').textContent).toContain('invalide');
  });
});
