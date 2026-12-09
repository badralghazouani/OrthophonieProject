import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  CourseDto,
  CourseOutlineDto,
  CourseProgressDto,
  EnrollmentDto,
  FormationDto,
  LessonProgressDto,
  SignedPlaybackToken,
} from './models';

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

  /** Course page: course + ordered lessons (+ enrollment and progress when logged in). */
  courseOutline(courseId: string): Observable<CourseOutlineDto> {
    return this.http.get<CourseOutlineDto>(`${this.api}/courses/${courseId}/outline`);
  }

  enrollInCourse(courseId: string): Observable<EnrollmentDto> {
    return this.http.post<EnrollmentDto>(`${this.api}/enrollments`, {
      targetType: 'COURSE',
      targetId: courseId,
    });
  }

  playback(lessonId: string): Observable<SignedPlaybackToken> {
    return this.http.get<SignedPlaybackToken>(`${this.api}/content/${lessonId}/playback`);
  }

  setLessonProgress(
    lessonId: string,
    completed: boolean,
    lastPositionSeconds?: number,
  ): Observable<LessonProgressDto> {
    return this.http.put<LessonProgressDto>(`${this.api}/progress/lessons/${lessonId}`, {
      completed,
      lastPositionSeconds: lastPositionSeconds ?? null,
    });
  }

  myCourseProgress(): Observable<CourseProgressDto[]> {
    return this.http.get<CourseProgressDto[]>(`${this.api}/progress/courses`);
  }
}
