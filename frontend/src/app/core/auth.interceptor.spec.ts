import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Router } from '@angular/router';
import { authInterceptor } from './auth.interceptor';
import { AuthService } from './auth.service';
import { environment } from '../../environments/environment';

describe('authInterceptor', () => {
  let http: HttpClient;
  let backend: HttpTestingController;
  let auth: jasmine.SpyObj<AuthService>;
  let router: jasmine.SpyObj<Router>;
  let token: string | null;

  beforeEach(() => {
    token = 'jwt-1';
    auth = jasmine.createSpyObj<AuthService>('AuthService', ['clearSession']);
    Object.defineProperty(auth, 'token', { get: () => token });
    router = jasmine.createSpyObj<Router>('Router', ['navigate'], { url: '/my-enrollments' });
    router.navigate.and.resolveTo(true);

    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        { provide: AuthService, useValue: auth },
        { provide: Router, useValue: router },
      ],
    });
    http = TestBed.inject(HttpClient);
    backend = TestBed.inject(HttpTestingController);
  });

  afterEach(() => backend.verify());

  it('adds the bearer token to API calls', () => {
    http.get(`${environment.apiUrl}/api/users/me`).subscribe();
    const req = backend.expectOne(`${environment.apiUrl}/api/users/me`);
    expect(req.request.headers.get('Authorization')).toBe('Bearer jwt-1');
    req.flush({});
  });

  it('never sends the token to other hosts', () => {
    http.get('https://cdn.example.com/file.json').subscribe();
    const req = backend.expectOne('https://cdn.example.com/file.json');
    expect(req.request.headers.has('Authorization')).toBeFalse();
    req.flush({});
  });

  it('clears the session and redirects to login on a 401', () => {
    let status = 0;
    http.get(`${environment.apiUrl}/api/enrollments/me`).subscribe({
      error: (e) => (status = e.status),
    });
    backend
      .expectOne(`${environment.apiUrl}/api/enrollments/me`)
      .flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(status).toBe(401);
    expect(auth.clearSession).toHaveBeenCalled();
    expect(router.navigate).toHaveBeenCalledWith(['/login'], {
      queryParams: { redirect: '/my-enrollments', expired: 1 },
    });
  });

  it('leaves a failed login alone', () => {
    token = null;
    http.post(`${environment.apiUrl}/api/auth/login`, {}).subscribe({ error: () => undefined });
    backend
      .expectOne(`${environment.apiUrl}/api/auth/login`)
      .flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(auth.clearSession).not.toHaveBeenCalled();
    expect(router.navigate).not.toHaveBeenCalled();
  });
});
