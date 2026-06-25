import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { CourseDto, EnrollmentDto, FormationDto } from './models';

@Injectable({ providedIn: 'root' })
export class CatalogService {
  private readonly http = inject(HttpClient);
  private readonly api = `${environment.apiUrl}/api`;

  listCourses(): Observable<CourseDto[]> {
    return this.http.get<CourseDto[]>(`${this.api}/courses`);
  }

  listFormations(): Observable<FormationDto[]> {
    return this.http.get<FormationDto[]>(`${this.api}/formations`);
  }

  myEnrollments(): Observable<EnrollmentDto[]> {
    return this.http.get<EnrollmentDto[]>(`${this.api}/enrollments/me`);
  }
}
