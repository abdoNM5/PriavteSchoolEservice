import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { environment } from '../../environments/environment';

export interface Classroom {
  id: number;
  name: string;
  gradeLevel: string;
  capacity?: string;
}

export interface Person {
  id: number;
  firstName: string;
  lastName: string;
}

export interface Course {
  id: number;
  title: string;
  description?: string;
  fileUrl?: string;
  teacherName: string;
}

export interface MaterialSection {
  heading: string;
  body: string;
}

export interface CourseMaterial {
  courseId: number;
  sections: MaterialSection[];
  updatedAt: string;
}

export interface Assignment {
  id: number;
  title: string;
  description?: string;
  dueDate: string;
}

export interface Grade {
  id: number;
  subject: string;
  score: number;
  remarks?: string;
}

export interface Announcement {
  id: number;
  title: string;
  content: string;
}

export interface StudentSummary extends Person {
  studentNumber: string;
  classroomName?: string;
}

export interface SchoolNotification {
  id: string;
  studentId: number;
  kind: 'GRADE_POSTED' | 'ASSIGNMENT_POSTED';
  title: string;
  deliveredAt: string;
}

export interface Payment {
  id: number;
  month: string;
  amount: number;
  paid: boolean;
  studentName: string;
}

@Injectable({ providedIn: 'root' })
export class SchoolApi {
  private readonly http = inject(HttpClient);

  get<T>(path: string) {
    return this.http.get<T>(environment.apiUrl + path);
  }

  post<T>(path: string, body: unknown) {
    return this.http.post<T>(environment.apiUrl + path, body);
  }

  put<T>(path: string, body: unknown) {
    return this.http.put<T>(environment.apiUrl + path, body);
  }
}

export function requestError(error: unknown): string {
  if (!(error instanceof HttpErrorResponse)) return 'The request could not be completed.';
  if (error.status === 0) return 'The server is unavailable. Try again shortly.';
  if (error.status === 401) return 'Your session expired. Sign in again.';
  if (error.status === 403) return 'You do not have access to this action.';
  return error.error?.message || `The request failed (${error.status}).`;
}

export function personName(person: Person): string {
  return `${person.firstName} ${person.lastName}`;
}
