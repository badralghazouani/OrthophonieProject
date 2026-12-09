import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { ActivatedRoute, Router, convertToParamMap, provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { ResetPasswordComponent } from './reset-password.component';
import { AuthService } from '../../core/auth.service';

describe('ResetPasswordComponent', () => {
  let fixture: ComponentFixture<ResetPasswordComponent>;
  let auth: jasmine.SpyObj<AuthService>;
  let navigate: jasmine.Spy;

  function setup(token: string | null): void {
    auth = jasmine.createSpyObj<AuthService>('AuthService', ['resetPassword', 'clearSession']);
    TestBed.configureTestingModule({
      imports: [ResetPasswordComponent],
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: auth },
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { queryParamMap: convertToParamMap(token ? { token } : {}) } },
        },
      ],
    });
    navigate = spyOn(TestBed.inject(Router), 'navigate').and.resolveTo(true);
    fixture = TestBed.createComponent(ResetPasswordComponent);
    fixture.detectChanges();
  }

  function type(id: string, value: string): void {
    const input: HTMLInputElement = fixture.nativeElement.querySelector(`#${id}`);
    input.value = value;
    input.dispatchEvent(new Event('input'));
    fixture.detectChanges();
  }

  function submit(): void {
    fixture.nativeElement.querySelector('form').dispatchEvent(new Event('submit'));
    fixture.detectChanges();
  }

  it('explains when the link has no token', () => {
    setup(null);
    expect(fixture.nativeElement.querySelector('[data-testid="missing-token"]')).not.toBeNull();
    expect(fixture.nativeElement.querySelector('form')).toBeNull();
  });

  it('requires both passwords to match', () => {
    setup('t0k');
    type('newPassword', 'newPassword1');
    type('confirmPassword', 'different123');

    expect(fixture.nativeElement.textContent).toContain('ne correspondent pas');
    expect(fixture.nativeElement.querySelector('button').disabled).toBeTrue();
  });

  it('resets the password then sends the user to the login page', () => {
    setup('t0k');
    auth.resetPassword.and.returnValue(of(undefined));
    type('newPassword', 'newPassword1');
    type('confirmPassword', 'newPassword1');
    submit();

    expect(auth.resetPassword).toHaveBeenCalledWith({ token: 't0k', newPassword: 'newPassword1' });
    expect(auth.clearSession).toHaveBeenCalled();
    expect(navigate).toHaveBeenCalledWith(['/login'], { queryParams: { reset: 1 } });
  });

  it('offers a new link when the token is invalid or expired', () => {
    setup('expired');
    auth.resetPassword.and.returnValue(
      throwError(() => new HttpErrorResponse({ status: 400, statusText: 'Bad Request' })),
    );
    type('newPassword', 'newPassword1');
    type('confirmPassword', 'newPassword1');
    submit();

    const error: HTMLElement = fixture.nativeElement.querySelector('.error');
    expect(error.textContent).toContain('invalide ou a expiré');
    expect(error.querySelector('a')?.getAttribute('href')).toBe('/forgot-password');
    expect(navigate).not.toHaveBeenCalled();
  });
});
