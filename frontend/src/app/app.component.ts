import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <nav class="navbar">
      <div class="container">
        <a class="brand" routerLink="/catalog">Orthophonie&nbsp;LMS</a>
        <a routerLink="/catalog" routerLinkActive="active">Catalogue</a>
        <a
          *ngIf="auth.isAuthenticated()"
          routerLink="/my-enrollments"
          routerLinkActive="active"
          >Mes inscriptions</a
        >
        <span class="spacer"></span>
        <ng-container *ngIf="auth.currentUser() as user; else guest">
          <span class="muted">{{ user.firstName }} {{ user.lastName }}</span>
          <a href="#" (click)="logout($event)">Déconnexion</a>
        </ng-container>
        <ng-template #guest>
          <a routerLink="/login" routerLinkActive="active">Connexion</a>
          <a routerLink="/register" routerLinkActive="active">Inscription</a>
        </ng-template>
      </div>
    </nav>
    <main class="container">
      <router-outlet></router-outlet>
    </main>
  `,
})
export class AppComponent {
  protected readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  logout(event: Event): void {
    event.preventDefault();
    this.auth.logout().subscribe(() => void this.router.navigate(['/login']));
  }
}
