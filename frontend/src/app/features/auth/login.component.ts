import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="auth-wrap card">
      <h2>Connexion</h2>
      <p class="success" *ngIf="notice() === 'reset'">
        Votre mot de passe a été modifié. Connectez-vous avec le nouveau.
      </p>
      <p class="muted" *ngIf="notice() === 'expired'">
        Votre session a expiré. Merci de vous reconnecter.
      </p>
      <form [formGroup]="form" (ngSubmit)="submit()">
        <div class="field">
          <label for="email">Email</label>
          <input id="email" type="email" formControlName="email" autocomplete="username" />
        </div>
        <div class="field">
          <label for="password">Mot de passe</label>
          <input
            id="password"
            type="password"
            formControlName="password"
            autocomplete="current-password"
          />
        </div>
        <p class="forgot">
          <a routerLink="/forgot-password">Mot de passe oublié ?</a>
        </p>
        <p class="error" *ngIf="error()">{{ error() }}</p>
        <button class="btn" type="submit" [disabled]="form.invalid || loading()">
          {{ loading() ? 'Connexion…' : 'Se connecter' }}
        </button>
      </form>
      <p class="muted" style="margin-top:16px">
        Pas de compte ? <a routerLink="/register">Créer un compte</a>
      </p>
    </div>
  `,
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly notice = signal<'reset' | 'expired' | null>(this.readNotice());

  protected readonly form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required]],
  });

  private readNotice(): 'reset' | 'expired' | null {
    const params = this.route.snapshot.queryParamMap;
    if (params.has('reset')) {
      return 'reset';
    }
    return params.has('expired') ? 'expired' : null;
  }

  submit(): void {
    if (this.form.invalid) {
      return;
    }
    this.loading.set(true);
    this.error.set(null);
    this.auth.login(this.form.getRawValue()).subscribe({
      next: () => {
        const redirect = this.route.snapshot.queryParamMap.get('redirect') ?? '/catalog';
        void this.router.navigateByUrl(redirect);
      },
      error: (err: HttpErrorResponse) => {
        this.error.set(
          err.status === 401 ? 'Email ou mot de passe invalide.' : 'Échec de la connexion.',
        );
        this.loading.set(false);
      },
    });
  }
}
