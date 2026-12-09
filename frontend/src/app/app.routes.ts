import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'catalog' },
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login.component').then((m) => m.LoginComponent),
  },
  {
    path: 'register',
    loadComponent: () =>
      import('./features/auth/register.component').then((m) => m.RegisterComponent),
  },
  {
    path: 'catalog',
    loadComponent: () =>
      import('./features/catalog/catalog.component').then((m) => m.CatalogComponent),
  },
  {
    path: 'courses/:id',
    loadComponent: () =>
      import('./features/course/course-player.component').then((m) => m.CoursePlayerComponent),
  },
  {
    path: 'my-enrollments',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/enrollments/my-enrollments.component').then(
        (m) => m.MyEnrollmentsComponent,
      ),
  },
  { path: '**', redirectTo: 'catalog' },
];
