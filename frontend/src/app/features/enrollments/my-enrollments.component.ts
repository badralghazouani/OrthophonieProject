import { Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { CatalogService } from '../../core/catalog.service';
import { CourseProgressDto } from '../../core/models';

/** "Mes cours": the courses the user follows, with their progress, split in progress / completed. */
@Component({
  selector: 'app-my-enrollments',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <h1 class="section-title">Mes cours</h1>
    <p class="error" *ngIf="error()">{{ error() }}</p>
    <p class="muted" *ngIf="loading()">Chargement…</p>
    <p class="muted" *ngIf="!loading() && courses().length === 0">
      Vous ne suivez aucun cours pour le moment.
      <a routerLink="/catalog">Parcourir le catalogue</a>
    </p>

    <ng-container *ngIf="inProgress().length">
      <h2 class="section-title">En cours</h2>
      <div class="grid">
        <ng-container *ngFor="let p of inProgress()">
          <ng-container *ngTemplateOutlet="card; context: { $implicit: p }"></ng-container>
        </ng-container>
      </div>
    </ng-container>

    <ng-container *ngIf="completed().length">
      <h2 class="section-title">Terminés</h2>
      <div class="grid">
        <ng-container *ngFor="let p of completed()">
          <ng-container *ngTemplateOutlet="card; context: { $implicit: p }"></ng-container>
        </ng-container>
      </div>
    </ng-container>

    <ng-template #card let-p>
      <a
        class="card course-card"
        [routerLink]="['/courses', p.courseId]"
        [queryParams]="p.nextLessonId ? { lesson: p.nextLessonId } : {}"
      >
        <div class="thumb">
          <img *ngIf="p.thumbnailUrl; else noThumb" [src]="p.thumbnailUrl" [alt]="p.courseTitle" />
          <ng-template #noThumb><span>▶</span></ng-template>
        </div>
        <div class="course-card-body">
          <h3>{{ p.courseTitle }}</h3>
          <div class="progress"><div class="progress-bar" [style.width.%]="p.percent"></div></div>
          <p class="muted">
            {{ p.completedLessons }}/{{ p.totalLessons }} leçons vues · {{ p.percent }} %
          </p>
          <span class="badge" *ngIf="p.completed">Terminé ✓</span>
          <span class="muted" *ngIf="!p.completed">Reprendre ›</span>
        </div>
      </a>
    </ng-template>
  `,
})
export class MyEnrollmentsComponent {
  private readonly catalog = inject(CatalogService);

  protected readonly courses = signal<CourseProgressDto[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);

  protected readonly inProgress = computed(() => this.courses().filter((c) => !c.completed));
  protected readonly completed = computed(() => this.courses().filter((c) => c.completed));

  constructor() {
    this.catalog.myCourseProgress().subscribe({
      next: (data) => {
        this.courses.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Impossible de charger vos cours.');
        this.loading.set(false);
      },
    });
  }
}
