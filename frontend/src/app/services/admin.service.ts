import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class AdminService {
  private baseUrl = `${environment.apiUrl}/admin`;

  constructor(private http: HttpClient) {}

  getStats() { return this.http.get<any>(`${this.baseUrl}/stats`); }
  getStudents() { return this.http.get<any[]>(`${this.baseUrl}/students`); }
  getTeachers() { return this.http.get<any[]>(`${this.baseUrl}/teachers`); }
  getParents() { return this.http.get<any[]>(`${this.baseUrl}/parents`); }
  getClassrooms() { return this.http.get<any[]>(`${this.baseUrl}/classrooms`); }

  createClassroom(data: any) { return this.http.post(`${this.baseUrl}/classrooms`, data); }
  createStudent(data: any) { return this.http.post(`${this.baseUrl}/students`, data); }
  createTeacher(data: any) { return this.http.post(`${this.baseUrl}/teachers`, data); }
  createParent(data: any) { return this.http.post(`${this.baseUrl}/parents`, data); }

  assignTeacher(classroomId: number, teacherId: number) {
    return this.http.post(`${this.baseUrl}/classrooms/${classroomId}/teachers/${teacherId}`, {});
  }
  assignStudent(studentId: number, classroomId: number) {
    return this.http.post(`${this.baseUrl}/students/${studentId}/classroom/${classroomId}`, {});
  }
}
