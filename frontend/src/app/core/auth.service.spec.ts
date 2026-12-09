import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { AuthService } from './auth.service';
import { AuthResponse } from './models';
import { environment } from '../../environments/environment';

const API = `${environment.apiUrl}/api/auth`;

const response: AuthResponse = {
  accessToken: 'jwt-1',
  tokenType: 'Bearer',
  expiresInMinutes: 120,
  user: { id: 'u1', email: 'a@b.c', firstName: 'Ada', lastName: 'L', roles: ['MEMBER'] },
};

describe('AuthService', () => {
  let http: HttpTestingController;

  function create(): AuthService {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    return TestBed.inject(AuthService);
  }

  beforeEach(() => localStorage.clear());
  afterEach(() => {
    http.verify();
    localStorage.clear();
  });

  it('stores the session after login', () => {
    const auth = create();
    auth.login({ email: 'a@b.c', password: 'secret123' }).subscribe();
    http.expectOne(`${API}/login`).flush(response);

    expect(auth.isAuthenticated()).toBeTrue();
    expect(auth.currentUser()?.firstName).toBe('Ada');
    expect(auth.token).toBe('jwt-1');
  });

  it('logout clears the session at once and revokes the token server-side', () => {
    const auth = create();
    auth.login({ email: 'a@b.c', password: 'secret123' }).subscribe();
    http.expectOne(`${API}/login`).flush(response);

    let done = false;
    auth.logout().subscribe(() => (done = true));

    expect(auth.isAuthenticated()).toBeFalse();
    expect(auth.token).toBeNull();
    const req = http.expectOne(`${API}/logout`);
    expect(req.request.method).toBe('POST');
    expect(req.request.headers.get('Authorization')).toBe('Bearer jwt-1');
    req.flush(null, { status: 204, statusText: 'No Content' });
    expect(done).toBeTrue();
  });

  it('logout still completes when the server call fails', () => {
    const auth = create();
    auth.login({ email: 'a@b.c', password: 'secret123' }).subscribe();
    http.expectOne(`${API}/login`).flush(response);

    let done = false;
    auth.logout().subscribe({ next: () => (done = true), error: fail });
    http.expectOne(`${API}/logout`).error(new ProgressEvent('offline'));

    expect(done).toBeTrue();
    expect(auth.isAuthenticated()).toBeFalse();
  });

  it('logout without a session does not call the server', () => {
    const auth = create();
    let done = false;
    auth.logout().subscribe(() => (done = true));
    http.expectNone(`${API}/logout`);
    expect(done).toBeTrue();
  });

  it('restores a stored session that has not expired', () => {
    localStorage.setItem('ortho.token', 'jwt-1');
    localStorage.setItem('ortho.user', JSON.stringify(response.user));
    localStorage.setItem('ortho.expiresAt', String(Date.now() + 60_000));

    const auth = create();
    expect(auth.isAuthenticated()).toBeTrue();
  });

  it('drops a stored session whose token has expired', () => {
    localStorage.setItem('ortho.token', 'jwt-1');
    localStorage.setItem('ortho.user', JSON.stringify(response.user));
    localStorage.setItem('ortho.expiresAt', String(Date.now() - 1));

    const auth = create();
    expect(auth.isAuthenticated()).toBeFalse();
    expect(auth.token).toBeNull();
    expect(localStorage.getItem('ortho.token')).toBeNull();
  });

  it('sends forgot-password and reset-password requests', () => {
    const auth = create();
    auth.forgotPassword({ email: 'a@b.c' }).subscribe();
    const forgot = http.expectOne(`${API}/forgot-password`);
    expect(forgot.request.body).toEqual({ email: 'a@b.c' });
    forgot.flush(null, { status: 202, statusText: 'Accepted' });

    auth.resetPassword({ token: 't0k', newPassword: 'newPassword1' }).subscribe();
    const reset = http.expectOne(`${API}/reset-password`);
    expect(reset.request.body).toEqual({ token: 't0k', newPassword: 'newPassword1' });
    reset.flush(null, { status: 204, statusText: 'No Content' });
  });
});
