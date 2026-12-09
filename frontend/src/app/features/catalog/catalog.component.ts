import { Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { CatalogService } from '../../core/catalog.service';
import { CourseDto, FormationDto } from '../../core/models';

type PriceFilter = 'ALL' | 'FREE' | 'PAID';

/** A course is free when it is PUBLIC or has no positive price (same rule as the backend). */
export function isFreeCourse(c: CourseDto): boolean {
  return c.accessType === 'PUBLIC' || !c.price || c.price <= 0;
}

@Component({
  selector: 'app-catalog',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <h1 class="section-title">Catalogue</h1>
    <p class="error" *ngIf="error()">{{ error() }}</p>

    <div class="catalog-head">
      <h2 class="section-title">Cours</h2>
      <div class="tabs">
        <button
          *ngFor="let f of filters"
          class="tab"
          [class.active]="filter() === f.value"
          (click)="filter.set(f.value)"
        >
          {{ f.label }}
        </button>
      </div>
    </div>
    <p class="muted" *ngIf="!loading() && visibleCourses().length === 0">Aucun cours publié.</p>
    <div class="grid">
      <a class="card course-card" *ngFor="let c of visibleCourses()" [routerLink]="['/courses', c.id]">
        <div class="thumb">
          <img *ngIf="c.thumbnailUrl; else noThumb" [src]="c.thumbnailUrl" [alt]="c.title" />
          <ng-template #noThumb><span>▶</span></ng-template>
        </div>
        <div class="course-card-body">
          <span class="badge" [class.paid]="!isFree(c)">{{ isFree(c) ? 'Gratuit' : 'Payant' }}</span>
          <h3>{{ c.title }}</h3>
          <p class="muted clamp">{{ c.description || 'Aucune description.' }}</p>
          <p *ngIf="!isFree(c)">
            <strong>{{ c.price }} {{ c.currency }}</strong>
          </p>
        </div>
      </a>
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

  protected readonly filters: { value: PriceFilter; label: string }[] = [
    { value: 'ALL', label: 'Tous' },
    { value: 'FREE', label: 'Gratuits' },
    { value: 'PAID', label: 'Payants' },
  ];

  protected readonly courses = signal<CourseDto[]>([]);
  protected readonly formations = signal<FormationDto[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly filter = signal<PriceFilter>('ALL');

  protected readonly visibleCourses = computed(() => {
    const f = this.filter();
    return this.courses().filter((c) =>
      f === 'ALL' ? true : f === 'FREE' ? isFreeCourse(c) : !isFreeCourse(c),
    );
  });

  protected readonly isFree = isFreeCourse;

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
