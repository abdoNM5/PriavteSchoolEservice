import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { catchError, exhaustMap, forkJoin, of, startWith, switchMap, tap, timer } from 'rxjs';
import {
  Assignment, Grade, Payment, SchoolApi, SchoolNotification, StudentSummary, personName, requestError,
} from '../../services/school-api';

@Component({
  selector: 'app-parent-dashboard',
  imports: [CurrencyPipe, DatePipe, FormsModule],
  templateUrl: './parent-dashboard.html',
})
export class ParentDashboard {
  private readonly api = inject(SchoolApi);
  readonly childId = signal<number | null>(null);
  readonly childError = signal('');
  readonly schoolworkError = signal('');
  readonly inboxError = signal('');
  readonly paymentError = signal('');
  readonly name = personName;

  readonly children = toSignal(this.api.get<StudentSummary[]>('/parent/children').pipe(
    tap(children => this.childId.set(children[0]?.id ?? null)),
    catchError(error => {
      this.childError.set(requestError(error));
      return of([]);
    }),
  ));

  readonly schoolwork = toSignal(toObservable(this.childId).pipe(
    switchMap(id => {
      this.schoolworkError.set('');
      if (id === null) return of(null);
      return forkJoin({
        grades: this.api.get<Grade[]>(`/parent/children/${id}/grades`),
        assignments: this.api.get<Assignment[]>(`/parent/children/${id}/assignments`),
      }).pipe(
        catchError(error => {
          this.schoolworkError.set(requestError(error));
          return of(null);
        }),
        startWith(null),
      );
    }),
  ));

  readonly notifications = toSignal(timer(0, 5000).pipe(
    exhaustMap(() => this.api.get<SchoolNotification[]>('/parent/notifications').pipe(
      tap(() => this.inboxError.set('')),
      catchError(error => {
        this.inboxError.set(requestError(error));
        return of([]);
      }),
    )),
  ));

  readonly payments = toSignal(this.api.get<Payment[]>('/parent/payments').pipe(
    catchError(error => {
      this.paymentError.set(requestError(error));
      return of([]);
    }),
  ));

  childName(id: number) {
    const child = this.children()?.find(item => item.id === id);
    return child ? personName(child) : '';
  }
}
