import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="auth-wrap card">
      <h2>Créer un compte</h2>
      <form [formGroup]="form" (ngSubmit)="submit()">
        <div class="field">
          <label for="firstName">Prénom</label>
          <input id="firstName" type="text" formControlName="firstName" />
        </div>
        <div class="field">
          <label for="lastName">Nom</label>
          <input id="lastName" type="text" formControlName="lastName" />
        </div>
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
            autocomplete="new-password"
          />
          <small class="muted">8 caractères minimum.</small>
        </div>
        <p class="error" *ngIf="error()">{{ error() }}</p>
        <button class="btn" type="submit" [disabled]="form.invalid || loading()">
          {{ loading() ? 'Création…' : 'Créer le compte' }}
        </button>
      </form>
      <p class="muted" style="margin-top:16px">
        Déjà inscrit ? <a routerLink="/login">Se connecter</a>
      </p>
    </div>
  `,
})
export class RegisterComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly form = this.fb.nonNullable.group({
    firstName: ['', [Validators.required]],
    lastName: ['', [Validators.required]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8)]],
  });

  submit(): void {
    if (this.form.invalid) {
      return;
    }
    this.loading.set(true);
    this.error.set(null);
    this.auth.register(this.form.getRawValue()).subscribe({
      next: () => void this.router.navigateByUrl('/catalog'),
      error: (err: HttpErrorResponse) => {
        this.error.set(
          err.status === 409
            ? 'Cet email est déjà utilisé.'
            : "Échec de l'inscription. Vérifiez les champs.",
        );
        this.loading.set(false);
      },
    });
  }
}
