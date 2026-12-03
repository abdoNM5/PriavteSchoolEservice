import { HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { catchError, forkJoin, map, of, startWith, switchMap } from 'rxjs';
import { Announcement, Assignment, Course, CourseMaterial, Grade, SchoolApi, requestError } from '../../services/school-api';

@Component({
  selector: 'app-student-dashboard',
  imports: [DatePipe],
  templateUrl: './student-dashboard.html',
})
export class StudentDashboard {
  private readonly api = inject(SchoolApi);
  readonly error = signal('');
  readonly courseId = signal<number | null>(null);
  readonly overview = toSignal(forkJoin({
    courses: this.api.get<Course[]>('/student/courses'),
    assignments: this.api.get<Assignment[]>('/student/assignments'),
    grades: this.api.get<Grade[]>('/student/grades'),
    announcements: this.api.get<Announcement[]>('/student/announcements'),
  }).pipe(
    catchError(error => {
      this.error.set(requestError(error));
      return of(null);
    }),
  ));

  readonly material = toSignal(toObservable(this.courseId).pipe(
    switchMap(id => id === null ? of(null) : this.api.get<CourseMaterial>(`/student/courses/${id}/material`).pipe(
      map(data => ({ data, error: '' })),
      catchError((error: HttpErrorResponse) => of({
        data: null,
        error: error.status === 404 ? 'No materials have been published for this course.' : requestError(error),
      })),
      startWith(null),
    )),
  ));

  resourceLink(url?: string) {
    return url && /^https?:\/\//i.test(url) ? url : null;
  }
}
