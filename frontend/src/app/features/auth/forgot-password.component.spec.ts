import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { ForgotPasswordComponent } from './forgot-password.component';
import { AuthService } from '../../core/auth.service';

describe('ForgotPasswordComponent', () => {
  let fixture: ComponentFixture<ForgotPasswordComponent>;
  let auth: jasmine.SpyObj<AuthService>;

  beforeEach(() => {
    auth = jasmine.createSpyObj<AuthService>('AuthService', ['forgotPassword']);
    TestBed.configureTestingModule({
      imports: [ForgotPasswordComponent],
      providers: [provideRouter([]), { provide: AuthService, useValue: auth }],
    });
    fixture = TestBed.createComponent(ForgotPasswordComponent);
    fixture.detectChanges();
  });

  function submit(email: string): void {
    const input: HTMLInputElement = fixture.nativeElement.querySelector('#email');
    input.value = email;
    input.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    fixture.nativeElement.querySelector('form').dispatchEvent(new Event('submit'));
    fixture.detectChanges();
  }

  it('keeps the button disabled until the email is valid', () => {
    const button: HTMLButtonElement = fixture.nativeElement.querySelector('button');
    expect(button.disabled).toBeTrue();
    submit('not-an-email');
    expect(button.disabled).toBeTrue();
    expect(auth.forgotPassword).not.toHaveBeenCalled();
  });

  it('shows the confirmation once the request is sent', () => {
    auth.forgotPassword.and.returnValue(of(undefined));
    submit('ada@ortho.local');

    expect(auth.forgotPassword).toHaveBeenCalledWith({ email: 'ada@ortho.local' });
    const sent: HTMLElement = fixture.nativeElement.querySelector('[data-testid="sent"]');
    expect(sent.textContent).toContain('ada@ortho.local');
    expect(fixture.nativeElement.querySelector('form')).toBeNull();
  });

  it('shows an error when the request fails', () => {
    auth.forgotPassword.and.returnValue(throwError(() => new Error('offline')));
    submit('ada@ortho.local');

    expect(fixture.nativeElement.querySelector('.error').textContent).toContain('échoué');
    expect(fixture.nativeElement.querySelector('form')).not.toBeNull();
  });
});
