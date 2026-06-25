import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CatalogService } from '../../core/catalog.service';
import { EnrollmentDto } from '../../core/models';

@Component({
  selector: 'app-my-enrollments',
  standalone: true,
  imports: [CommonModule],
  template: `
    <h1 class="section-title">Mes inscriptions</h1>
    <p class="error" *ngIf="error()">{{ error() }}</p>
    <p class="muted" *ngIf="loading()">Chargement…</p>
    <p class="muted" *ngIf="!loading() && enrollments().length === 0">
      Vous n'avez aucune inscription pour le moment.
    </p>

    <div class="grid">
      <div class="card" *ngFor="let e of enrollments()">
        <span class="badge" [class.paid]="e.status !== 'ACTIVE'">{{ e.status }}</span>
        <h3>{{ e.targetType }}</h3>
        <p class="muted">Référence : {{ e.targetId }}</p>
        <p *ngIf="e.enrolledAt" class="muted">Inscrit le {{ e.enrolledAt | date: 'medium' }}</p>
        <p *ngIf="e.payment">
          Paiement : <strong>{{ e.payment.amount }} {{ e.payment.currency }}</strong>
          — {{ e.payment.status }}
        </p>
      </div>
    </div>
  `,
})
export class MyEnrollmentsComponent {
  private readonly catalog = inject(CatalogService);

  protected readonly enrollments = signal<EnrollmentDto[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);

  constructor() {
    this.catalog.myEnrollments().subscribe({
      next: (data) => {
        this.enrollments.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Impossible de charger vos inscriptions.');
        this.loading.set(false);
      },
    });
  }
}
