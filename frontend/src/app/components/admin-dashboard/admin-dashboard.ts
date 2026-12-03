import { Component, DestroyRef, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { takeUntilDestroyed, toObservable, toSignal } from '@angular/core/rxjs-interop';
import { Observable, catchError, finalize, forkJoin, of, switchMap } from 'rxjs';
import { AdminService } from '../../services/admin.service';
import { personName, requestError } from '../../services/school-api';

@Component({
  selector: 'app-admin-dashboard',
  imports: [FormsModule],
  templateUrl: './admin-dashboard.html',
})
export class AdminDashboard {
  private readonly admin = inject(AdminService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly revision = signal(0);
  readonly loadError = signal('');
  readonly data = toSignal(toObservable(this.revision).pipe(
    switchMap(() => forkJoin({
      stats: this.admin.getStats(),
      classrooms: this.admin.getClassrooms(),
      teachers: this.admin.getTeachers(),
      students: this.admin.getStudents(),
      parents: this.admin.getParents(),
    }).pipe(catchError(error => {
      this.loadError.set(requestError(error));
      return of(null);
    }))),
  ));

  readonly name = personName;
  readonly extraFields = {
    teachers: { name: 'subjectSpecialty', label: 'Subject specialty', max: 100 },
    parents: { name: 'phoneNumber', label: 'Phone number', max: 20 },
    students: { name: 'studentNumber', label: 'Student number', max: 50 },
  };
  role: keyof typeof this.extraFields = 'teachers';
  account = { firstName: '', lastName: '', email: '', password: '', extra: '' };
  classroom = { name: '', gradeLevel: '', capacity: null as number | null };
  teacherLink = { classroom: null as number | null, teacher: null as number | null };
  studentLink = { classroom: null as number | null, student: null as number | null };
  familyLink = { parent: null as number | null, student: null as number | null };
  payment = { month: '', amount: null as number | null, student: null as number | null };
  busy = false;
  error = '';
  message = '';

  createClassroom() {
    const { capacity, ...body } = this.classroom;
    this.save(this.admin.createClassroom({ ...body, capacity: capacity?.toString() }), 'Classroom created.');
  }

  createAccount() {
    const { extra, ...details } = this.account;
    this.save(this.admin.createAccount(this.role, { ...details, [this.extraFields[this.role].name]: extra }),
      'Account created.');
  }

  assignTeacher() {
    const { classroom, teacher } = this.teacherLink;
    if (classroom !== null && teacher !== null) {
      this.save(this.admin.assignTeacher(classroom, teacher), 'Teacher assigned.');
    }
  }

  enrollStudent() {
    const { classroom, student } = this.studentLink;
    if (classroom !== null && student !== null) {
      this.save(this.admin.assignStudent(student, classroom), 'Student enrolled.');
    }
  }

  linkParent() {
    const { parent, student } = this.familyLink;
    if (parent !== null && student !== null) {
      this.save(this.admin.linkParent(student, parent), 'Parent linked.');
    }
  }

  recordPayment() {
    const { student, month, amount } = this.payment;
    if (student !== null && amount !== null) {
      this.save(this.admin.recordPayment(student, month, amount), 'Payment recorded.');
    }
  }

  private save(request: Observable<unknown>, message: string) {
    this.busy = true;
    this.message = '';
    this.error = '';
    request.pipe(takeUntilDestroyed(this.destroyRef), finalize(() => this.busy = false)).subscribe({
      next: () => {
        this.message = message;
        this.loadError.set('');
        this.revision.update(value => value + 1);
      },
      error: error => this.error = requestError(error),
    });
  }
}
