import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-forgot-password',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="auth-wrap card">
      <h2>Mot de passe oublié</h2>
      <ng-container *ngIf="!sent(); else done">
        <p class="muted">
          Saisissez l'email de votre compte : nous vous enverrons un lien pour choisir un nouveau
          mot de passe.
        </p>
        <form [formGroup]="form" (ngSubmit)="submit()">
          <div class="field">
            <label for="email">Email</label>
            <input id="email" type="email" formControlName="email" autocomplete="username" />
          </div>
          <p class="error" *ngIf="error()">{{ error() }}</p>
          <button class="btn" type="submit" [disabled]="form.invalid || loading()">
            {{ loading() ? 'Envoi…' : 'Envoyer le lien' }}
          </button>
        </form>
      </ng-container>
      <ng-template #done>
        <p class="success" data-testid="sent">
          Si un compte existe pour {{ form.controls.email.value }}, un lien de réinitialisation
          vient d'être envoyé. Il est valable 30 minutes.
        </p>
      </ng-template>
      <p class="muted" style="margin-top:16px">
        <a routerLink="/login">Retour à la connexion</a>
      </p>
    </div>
  `,
})
export class ForgotPasswordComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);

  protected readonly loading = signal(false);
  protected readonly sent = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
  });

  submit(): void {
    if (this.form.invalid) {
      return;
    }
    this.loading.set(true);
    this.error.set(null);
    this.auth.forgotPassword(this.form.getRawValue()).subscribe({
      next: () => {
        this.sent.set(true);
        this.loading.set(false);
      },
      error: () => {
        this.error.set("L'envoi a échoué. Réessayez dans un instant.");
        this.loading.set(false);
      },
    });
  }
}
