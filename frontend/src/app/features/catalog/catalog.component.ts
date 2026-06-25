import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CatalogService } from '../../core/catalog.service';
import { CourseDto, FormationDto } from '../../core/models';

@Component({
  selector: 'app-catalog',
  standalone: true,
  imports: [CommonModule],
  template: `
    <h1 class="section-title">Catalogue</h1>
    <p class="error" *ngIf="error()">{{ error() }}</p>

    <h2 class="section-title">Cours</h2>
    <p class="muted" *ngIf="!loading() && courses().length === 0">Aucun cours publié.</p>
    <div class="grid">
      <div class="card" *ngFor="let c of courses()">
        <span class="badge" [class.paid]="c.accessType !== 'PUBLIC'">{{ c.accessType }}</span>
        <h3>{{ c.title }}</h3>
        <p class="muted">{{ c.description || 'Aucune description.' }}</p>
        <p *ngIf="c.price">
          <strong>{{ c.price }} {{ c.currency }}</strong>
        </p>
      </div>
    </div>

    <h2 class="section-title">Formations</h2>
    <p class="muted" *ngIf="!loading() && formations().length === 0">Aucune formation publiée.</p>
    <div class="grid">
      <div class="card" *ngFor="let f of formations()">
        <span class="badge" [class.paid]="f.accessType !== 'PUBLIC'">{{ f.accessType }}</span>
        <h3>{{ f.title }}</h3>
        <p class="muted">{{ f.description || 'Aucune description.' }}</p>
        <p *ngIf="f.basePrice">
          <strong>{{ f.basePrice }} {{ f.currency }}</strong>
        </p>
      </div>
    </div>

    <p class="muted" *ngIf="loading()">Chargement…</p>
  `,
})
export class CatalogComponent {
  private readonly catalog = inject(CatalogService);

  protected readonly courses = signal<CourseDto[]>([]);
  protected readonly formations = signal<FormationDto[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);

  constructor() {
    this.catalog.listCourses().subscribe({
      next: (data) => this.courses.set(data),
      error: () => this.error.set('Impossible de charger le catalogue.'),
    });
    this.catalog.listFormations().subscribe({
      next: (data) => {
        this.formations.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Impossible de charger le catalogue.');
        this.loading.set(false);
      },
    });
  }
}
