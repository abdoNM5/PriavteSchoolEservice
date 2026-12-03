import { Injectable, inject } from '@angular/core';
import { Classroom, Person, SchoolApi, StudentSummary } from './school-api';

interface AdminStats {
  totalStudents: number;
  totalTeachers: number;
  totalParents: number;
  totalClassrooms: number;
}

@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly api = inject(SchoolApi);

  getStats() { return this.api.get<AdminStats>('/admin/stats'); }
  getStudents() { return this.api.get<StudentSummary[]>('/admin/students'); }
  getTeachers() { return this.api.get<Person[]>('/admin/teachers'); }
  getParents() { return this.api.get<Person[]>('/admin/parents'); }
  getClassrooms() { return this.api.get<Classroom[]>('/admin/classrooms'); }

  createClassroom(data: { name: string; gradeLevel: string; capacity?: string }) {
    return this.api.post('/admin/classrooms', data);
  }

  createAccount(role: 'teachers' | 'students' | 'parents', data: {
    firstName: string; lastName: string; email: string; password: string; [field: string]: string;
  }) {
    return this.api.post(`/admin/${role}`, data);
  }

  assignTeacher(classroomId: number, teacherId: number) {
    return this.api.post(`/admin/classrooms/${classroomId}/teachers/${teacherId}`, {});
  }

  assignStudent(studentId: number, classroomId: number) {
    return this.api.post(`/admin/students/${studentId}/classroom/${classroomId}`, {});
  }

  linkParent(studentId: number, parentId: number) {
    return this.api.post(`/admin/students/${studentId}/parent/${parentId}`, {});
  }

  recordPayment(studentId: number, month: string, amount: number) {
    return this.api.post('/admin/payments', { studentId, month, amount });
  }
}
