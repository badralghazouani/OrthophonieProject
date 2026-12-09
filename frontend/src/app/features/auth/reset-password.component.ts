import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../core/auth.service';

const passwordsMatch: ValidatorFn = (group: AbstractControl): ValidationErrors | null => {
  const password = group.get('newPassword')?.value;
  const confirm = group.get('confirmPassword')?.value;
  return password && confirm && password !== confirm ? { mismatch: true } : null;
};

@Component({
  selector: 'app-reset-password',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="auth-wrap card">
      <h2>Nouveau mot de passe</h2>
      <ng-container *ngIf="token; else missing">
        <form [formGroup]="form" (ngSubmit)="submit()">
          <div class="field">
            <label for="newPassword">Nouveau mot de passe</label>
            <input
              id="newPassword"
              type="password"
              formControlName="newPassword"
              autocomplete="new-password"
            />
            <small class="muted">8 caractères minimum.</small>
          </div>
          <div class="field">
            <label for="confirmPassword">Confirmer le mot de passe</label>
            <input
              id="confirmPassword"
              type="password"
              formControlName="confirmPassword"
              autocomplete="new-password"
            />
          </div>
          <p
            class="error"
            *ngIf="form.hasError('mismatch') && form.controls.confirmPassword.dirty"
          >
            Les deux mots de passe ne correspondent pas.
          </p>
          <p class="error" *ngIf="error()">
            {{ error() }}
            <a *ngIf="invalidLink()" routerLink="/forgot-password">Demander un nouveau lien</a>
          </p>
          <button class="btn" type="submit" [disabled]="form.invalid || loading()">
            {{ loading() ? 'Enregistrement…' : 'Changer le mot de passe' }}
          </button>
        </form>
      </ng-container>
      <ng-template #missing>
        <p class="error" data-testid="missing-token">
          Ce lien de réinitialisation est incomplet.
          <a routerLink="/forgot-password">Demander un nouveau lien</a>
        </p>
      </ng-template>
    </div>
  `,
})
export class ResetPasswordComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  protected readonly token = this.route.snapshot.queryParamMap.get('token');
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly invalidLink = signal(false);

  protected readonly form = this.fb.nonNullable.group(
    {
      newPassword: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(100)]],
      confirmPassword: ['', [Validators.required]],
    },
    { validators: passwordsMatch },
  );

  submit(): void {
    if (this.form.invalid || !this.token) {
      return;
    }
    this.loading.set(true);
    this.error.set(null);
    this.invalidLink.set(false);
    this.auth
      .resetPassword({ token: this.token, newPassword: this.form.controls.newPassword.value })
      .subscribe({
        next: () => {
          // Every existing session of this account was revoked by the reset, including ours.
          this.auth.clearSession();
          void this.router.navigate(['/login'], { queryParams: { reset: 1 } });
        },
        error: (err: HttpErrorResponse) => {
          if (err.status === 400) {
            this.invalidLink.set(true);
            this.error.set('Ce lien est invalide ou a expiré.');
          } else {
            this.error.set('La modification a échoué. Réessayez dans un instant.');
          }
          this.loading.set(false);
        },
      });
  }
}
