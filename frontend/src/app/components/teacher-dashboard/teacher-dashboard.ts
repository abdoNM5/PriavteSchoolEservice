import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, effect, inject, signal } from '@angular/core';
import { takeUntilDestroyed, toObservable, toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { Observable, catchError, finalize, forkJoin, map, of, startWith, switchMap } from 'rxjs';
import {
  Classroom, Course, CourseMaterial, MaterialSection, SchoolApi, StudentSummary, personName, requestError,
} from '../../services/school-api';

const blankSection = () => ({ heading: '', body: '' });

@Component({
  selector: 'app-teacher-dashboard',
  imports: [FormsModule],
  templateUrl: './teacher-dashboard.html',
})
export class TeacherDashboard {
  private readonly api = inject(SchoolApi);
  private readonly destroyRef = inject(DestroyRef);

  readonly classroomId = signal<number | null>(null);
  readonly materialCourseId = signal<number | null>(null);
  readonly dashboardError = signal('');
  readonly classrooms = toSignal(this.api.get<Classroom[]>('/teacher/classrooms').pipe(
    catchError(error => {
      this.dashboardError.set(requestError(error));
      return of([]);
    }),
  ));

  private readonly selection = signal({ classroomId: null as number | null });
  readonly context = toSignal(toObservable(this.selection).pipe(
    switchMap(({ classroomId }) => classroomId === null ? of(null) : forkJoin({
      students: this.api.get<StudentSummary[]>(`/teacher/classrooms/${classroomId}/students`),
      courses: this.api.get<Course[]>(`/teacher/classrooms/${classroomId}/courses`),
    }).pipe(
      catchError(error => {
        this.dashboardError.set(requestError(error));
        return of(null);
      }),
      startWith(null),
    )),
  ));

  readonly material = toSignal(toObservable(this.materialCourseId).pipe(
    switchMap(courseId => courseId === null ? of(null) : this.api
      .get<CourseMaterial>(`/teacher/courses/${courseId}/material`)
      .pipe(
        map(data => ({ sections: data.sections, error: '' })),
        catchError((error: HttpErrorResponse) => of(error.status === 404
          ? { sections: [blankSection()], error: '' }
          : { sections: [], error: requestError(error) })),
        startWith(null),
      )),
  ));

  readonly name = personName;
  busy = false;
  message = '';
  error = '';
  sections: MaterialSection[] = [blankSection()];
  grade = { studentId: null as number | null, subject: '', score: null as number | null, remarks: '' };
  assignment = { title: '', description: '', dueDate: '' };
  course = { title: '', description: '', fileUrl: '' };
  announcement = { title: '', content: '' };

  constructor() {
    effect(() => {
      const material = this.material();
      this.sections = material?.sections.map(section => ({ ...section })) ?? [blankSection()];
    });
  }

  chooseClass(classroomId: number | null) {
    this.classroomId.set(classroomId);
    this.materialCourseId.set(null);
    this.grade.studentId = null;
    this.dashboardError.set('');
    this.selection.set({ classroomId });
  }

  postGrade() {
    const { studentId, ...body } = this.grade;
    if (studentId === null) return;
    this.submit(this.api.post(`/teacher/students/${studentId}/grades`, body), 'Grade posted.');
  }

  postAssignment() {
    const id = this.classroomId();
    if (id !== null) {
      this.submit(this.api.post(`/teacher/classrooms/${id}/assignments`, this.assignment), 'Assignment published.');
    }
  }

  postCourse() {
    const id = this.classroomId();
    if (id === null) return;
    const { fileUrl, ...course } = this.course;
    if (fileUrl && !/^https?:\/\//i.test(fileUrl)) {
      this.error = 'Use an HTTP or HTTPS address for the course link.';
      this.message = '';
      return;
    }
    this.submit(this.api.post<Course>('/teacher/courses', { ...course, fileUrl: fileUrl || null, classroomId: id }),
      'Course created.', created => {
        this.selection.set({ classroomId: id });
        this.materialCourseId.set(created.id);
      });
  }

  postAnnouncement() {
    const id = this.classroomId();
    if (id !== null) {
      this.submit(this.api.post(`/teacher/classrooms/${id}/announcements`, this.announcement), 'Announcement posted.');
    }
  }

  addSection() {
    this.sections = [...this.sections, blankSection()];
  }

  saveMaterial() {
    const id = this.materialCourseId();
    if (id !== null && this.material()?.sections.length) {
      this.submit(this.api.put<CourseMaterial>(`/teacher/courses/${id}/material`, { sections: this.sections }),
        'Materials saved.');
    }
  }

  private submit<T>(request: Observable<T>, message: string, after?: (result: T) => void) {
    this.busy = true;
    this.error = '';
    this.message = '';
    request.pipe(takeUntilDestroyed(this.destroyRef), finalize(() => this.busy = false)).subscribe({
      next: result => {
        this.message = message;
        after?.(result);
      },
      error: error => this.error = requestError(error),
    });
  }
}
