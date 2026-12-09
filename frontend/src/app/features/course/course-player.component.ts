import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AuthService } from '../../core/auth.service';
import { CatalogService } from '../../core/catalog.service';
import { CourseOutlineDto, LessonDto, SignedPlaybackToken } from '../../core/models';
import { isFreeCourse } from '../catalog/catalog.component';

/**
 * Course page laid out like a YouTube playlist: the selected lesson on the left (player, title,
 * description, "mark as watched"), and the ordered lesson list with watched marks and the
 * overall progress bar on the right.
 */
@Component({
  selector: 'app-course-player',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <p class="muted" *ngIf="loading()">Chargement…</p>
    <p class="error" *ngIf="error()">{{ error() }}</p>

    <ng-container *ngIf="outline() as o">
      <div class="player-layout">
        <section class="player-main">
          <ng-container *ngIf="current() as lesson; else courseIntro">
            <div class="player-frame">
              <ng-container *ngIf="lesson.accessible; else locked">
                <ng-container *ngIf="lesson.contentType === 'VIDEO'; else nonVideo">
                  <video
                    *ngIf="playback() as pb"
                    [src]="pb.manifestUrl"
                    controls
                    controlsList="nodownload"
                    (contextmenu)="$event.preventDefault()"
                    (ended)="setCompleted(lesson, true)"
                  ></video>
                  <p class="muted" *ngIf="playbackError()">{{ playbackError() }}</p>
                </ng-container>
                <ng-template #nonVideo>
                  <div class="player-placeholder">
                    {{ lesson.contentType === 'EXERCISE' ? 'Exercice' : 'Document' }}
                  </div>
                </ng-template>
              </ng-container>
              <ng-template #locked>
                <div class="player-placeholder">
                  🔒
                  <span *ngIf="!lesson.released">Disponible prochainement</span>
                  <span *ngIf="lesson.released">Inscrivez-vous pour accéder à cette leçon</span>
                </div>
              </ng-template>
            </div>

            <h1 class="lesson-title">{{ lesson.sequenceOrder }}. {{ lesson.title }}</h1>
            <div class="lesson-actions" *ngIf="auth.isAuthenticated() && lesson.accessible">
              <button
                class="btn"
                [class.secondary]="lesson.completed"
                [disabled]="saving()"
                (click)="setCompleted(lesson, !lesson.completed)"
              >
                {{ lesson.completed ? '✓ Vue — marquer comme non vue' : 'Marquer comme vue' }}
              </button>
              <button class="btn secondary" *ngIf="nextLesson() as n" (click)="select(n)">
                Leçon suivante ›
              </button>
            </div>
            <p class="description">{{ lesson.description || 'Aucune description.' }}</p>
          </ng-container>

          <ng-template #courseIntro>
            <div class="player-frame">
              <img *ngIf="o.course.thumbnailUrl" [src]="o.course.thumbnailUrl" [alt]="o.course.title" />
              <div class="player-placeholder" *ngIf="!o.course.thumbnailUrl">▶</div>
            </div>
            <p class="muted">Ce cours ne contient pas encore de leçon.</p>
          </ng-template>

          <div class="card course-about">
            <h2>{{ o.course.title }}</h2>
            <p class="muted">{{ o.course.description || 'Aucune description.' }}</p>
          </div>
        </section>

        <aside class="playlist card">
          <div class="playlist-head">
            <span class="badge" [class.paid]="!free()">{{ free() ? 'Gratuit' : 'Payant' }}</span>
            <h3>{{ o.course.title }}</h3>
            <p class="muted">{{ o.lessons.length }} leçon(s)</p>

            <ng-container *ngIf="o.progress as p">
              <div class="progress"><div class="progress-bar" [style.width.%]="p.percent"></div></div>
              <p class="muted">
                {{ p.completedLessons }}/{{ p.totalLessons }} vues · {{ p.percent }} %
                <strong class="ok" *ngIf="p.completed"> · Cours terminé 🎉</strong>
              </p>
            </ng-container>

            <ng-container *ngIf="!o.enrolled">
              <a
                *ngIf="!auth.isAuthenticated()"
                class="btn"
                [routerLink]="['/login']"
                [queryParams]="{ redirect: '/courses/' + o.course.id }"
                >Se connecter pour suivre ce cours</a
              >
              <ng-container *ngIf="auth.isAuthenticated()">
                <p class="muted" *ngIf="o.enrollmentStatus === 'PENDING'">
                  Inscription en attente de paiement.
                </p>
                <button
                  class="btn"
                  *ngIf="o.enrollmentStatus !== 'PENDING'"
                  [disabled]="saving()"
                  (click)="enroll()"
                >
                  {{ free() ? "S'inscrire gratuitement" : 'Acheter · ' + o.course.price + ' ' + (o.course.currency || '') }}
                </button>
              </ng-container>
            </ng-container>
          </div>

          <ol class="playlist-items">
            <li
              *ngFor="let l of o.lessons; let i = index"
              [class.active]="l.id === current()?.id"
              [class.locked]="!l.accessible"
              (click)="select(l)"
            >
              <span class="idx">
                <ng-container *ngIf="l.completed">✓</ng-container>
                <ng-container *ngIf="!l.completed && !l.accessible">🔒</ng-container>
                <ng-container *ngIf="!l.completed && l.accessible">{{ i + 1 }}</ng-container>
              </span>
              <span class="title">{{ l.title }}</span>
              <span class="muted dur" *ngIf="l.durationSeconds">{{ formatDuration(l.durationSeconds) }}</span>
            </li>
          </ol>
        </aside>
      </div>
    </ng-container>
  `,
})
export class CoursePlayerComponent {
  protected readonly auth = inject(AuthService);
  private readonly catalog = inject(CatalogService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly outline = signal<CourseOutlineDto | null>(null);
  protected readonly currentId = signal<string | null>(null);
  protected readonly playback = signal<SignedPlaybackToken | null>(null);
  protected readonly playbackError = signal<string | null>(null);
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly current = computed<LessonDto | null>(() => {
    const o = this.outline();
    if (!o || o.lessons.length === 0) {
      return null;
    }
    return o.lessons.find((l) => l.id === this.currentId()) ?? o.lessons[0];
  });

  protected readonly nextLesson = computed<LessonDto | null>(() => {
    const o = this.outline();
    const c = this.current();
    if (!o || !c) {
      return null;
    }
    const i = o.lessons.findIndex((l) => l.id === c.id);
    return o.lessons[i + 1] ?? null;
  });

  protected readonly free = computed(() => {
    const o = this.outline();
    return o ? isFreeCourse(o.course) : true;
  });

  private courseId = '';

  constructor() {
    this.route.paramMap.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((params) => {
      this.courseId = params.get('id') ?? '';
      this.load(this.route.snapshot.queryParamMap.get('lesson'));
    });
  }

  protected select(lesson: LessonDto): void {
    this.currentId.set(lesson.id);
    void this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { lesson: lesson.id },
      replaceUrl: true,
    });
    this.loadPlayback();
  }

  protected enroll(): void {
    this.saving.set(true);
    this.catalog.enrollInCourse(this.courseId).subscribe({
      next: (enrollment) => {
        this.saving.set(false);
        if (enrollment.status !== 'ACTIVE') {
          this.error.set(
            'Votre inscription est enregistrée ; le paiement en ligne sera bientôt disponible.',
          );
        }
        this.load(this.currentId());
      },
      error: () => {
        this.saving.set(false);
        this.error.set("Impossible de vous inscrire à ce cours.");
      },
    });
  }

  protected setCompleted(lesson: LessonDto, completed: boolean): void {
    if (!this.auth.isAuthenticated() || !lesson.accessible || lesson.completed === completed) {
      return;
    }
    this.saving.set(true);
    this.catalog.setLessonProgress(lesson.id, completed).subscribe({
      next: (res) => {
        this.saving.set(false);
        this.outline.update((o) =>
          o
            ? {
                ...o,
                progress: res.course,
                lessons: o.lessons.map((l) =>
                  l.id === lesson.id
                    ? { ...l, completed: res.completed, completedAt: res.completedAt }
                    : l,
                ),
              }
            : o,
        );
      },
      error: () => {
        this.saving.set(false);
        this.error.set("Impossible d'enregistrer votre progression.");
      },
    });
  }

  protected formatDuration(seconds: number): string {
    const m = Math.floor(seconds / 60);
    const s = seconds % 60;
    return `${m}:${s.toString().padStart(2, '0')}`;
  }

  private load(preferredLessonId: string | null): void {
    this.loading.set(true);
    this.catalog.courseOutline(this.courseId).subscribe({
      next: (o) => {
        this.outline.set(o);
        this.loading.set(false);
        const start =
          o.lessons.find((l) => l.id === preferredLessonId) ??
          o.lessons.find((l) => l.id === o.progress?.nextLessonId) ??
          o.lessons[0];
        this.currentId.set(start?.id ?? null);
        this.loadPlayback();
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Cours introuvable.');
      },
    });
  }

  private loadPlayback(): void {
    this.playback.set(null);
    this.playbackError.set(null);
    const lesson = this.current();
    if (!lesson || !lesson.accessible || lesson.contentType !== 'VIDEO') {
      return;
    }
    this.catalog.playback(lesson.id).subscribe({
      next: (pb) => this.playback.set(pb),
      error: () => this.playbackError.set('Vidéo indisponible pour le moment.'),
    });
  }
}
