import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, catchError, map, of, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  AuthResponse,
  ForgotPasswordRequest,
  LoginRequest,
  RegisterRequest,
  ResetPasswordRequest,
  UserDto,
} from './models';

const TOKEN_KEY = 'ortho.token';
const USER_KEY = 'ortho.user';
const EXPIRES_AT_KEY = 'ortho.expiresAt';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/api/auth`;

  private readonly _user = signal<UserDto | null>(this.restoreSession());
  readonly currentUser = this._user.asReadonly();
  readonly isAuthenticated = computed(() => this._user() !== null);

  register(request: RegisterRequest): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.baseUrl}/register`, request)
      .pipe(tap((res) => this.persist(res)));
  }

  login(request: LoginRequest): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.baseUrl}/login`, request)
      .pipe(tap((res) => this.persist(res)));
  }

  /**
   * Signs the user out. The local session is cleared immediately so the UI reacts at once; the
   * token is then revoked server-side. The returned observable never errors: if the server call
   * fails, the token is gone from this browser anyway and simply expires on its own.
   */
  logout(): Observable<void> {
    const token = this.token;
    this.clearSession();
    if (!token) {
      return of(undefined);
    }
    return this.http
      .post<void>(`${this.baseUrl}/logout`, null, {
        headers: new HttpHeaders({ Authorization: `Bearer ${token}` }),
      })
      .pipe(
        map(() => undefined),
        catchError(() => of(undefined)),
      );
  }

  /** Asks the backend to e-mail a reset link. Succeeds whether or not the e-mail is registered. */
  forgotPassword(request: ForgotPasswordRequest): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/forgot-password`, request);
  }

  /** Sets a new password from the token received by e-mail. Fails with 400 if it is invalid. */
  resetPassword(request: ResetPasswordRequest): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/reset-password`, request);
  }

  /** Forgets the local session without calling the backend (e.g. after a 401). */
  clearSession(): void {
    this.clearStorage();
    this._user.set(null);
  }

  /** The stored access token, or null when there is none or it has expired. */
  get token(): string | null {
    const token = localStorage.getItem(TOKEN_KEY);
    if (!token) {
      return null;
    }
    if (this.isExpired()) {
      this.clearSession();
      return null;
    }
    return token;
  }

  private persist(res: AuthResponse): void {
    const expiresAt = Date.now() + res.expiresInMinutes * 60_000;
    localStorage.setItem(TOKEN_KEY, res.accessToken);
    localStorage.setItem(USER_KEY, JSON.stringify(res.user));
    localStorage.setItem(EXPIRES_AT_KEY, String(expiresAt));
    this._user.set(res.user);
  }

  private isExpired(): boolean {
    const raw = localStorage.getItem(EXPIRES_AT_KEY);
    // Sessions stored before expiry tracking existed are trusted until the backend says 401.
    return raw !== null && Number(raw) <= Date.now();
  }

  private restoreSession(): UserDto | null {
    const raw = localStorage.getItem(USER_KEY);
    if (!raw || !localStorage.getItem(TOKEN_KEY) || this.isExpired()) {
      this.clearStorage();
      return null;
    }
    try {
      return JSON.parse(raw) as UserDto;
    } catch {
      this.clearStorage();
      return null;
    }
  }

  private clearStorage(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    localStorage.removeItem(EXPIRES_AT_KEY);
  }
}
