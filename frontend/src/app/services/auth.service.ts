import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { BehaviorSubject, tap } from 'rxjs';
import { environment } from '../../environments/environment';

export type Role = 'ADMIN' | 'TEACHER' | 'PARENT' | 'STUDENT';
export const TOKEN_KEY = 'eschool.accessToken';

export interface User {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: Role;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly userSubject = new BehaviorSubject<User | null | undefined>(undefined);
  readonly user$ = this.userSubject.asObservable();

  constructor() {
    const token = sessionStorage.getItem(TOKEN_KEY);
    if (!token) {
      this.userSubject.next(null);
      return;
    }

    this.http.get<User>(environment.apiUrl + '/auth/me').subscribe({
      next: user => {
        if (sessionStorage.getItem(TOKEN_KEY) === token) this.userSubject.next(user);
      },
      error: () => {
        if (sessionStorage.getItem(TOKEN_KEY) === token) this.logout();
      },
    });
  }

  login(credentials: { email: string; password: string }) {
    return this.http.post<User & { token: string }>(environment.apiUrl + '/auth/login', credentials)
      .pipe(tap(({ token, ...user }) => {
        sessionStorage.setItem(TOKEN_KEY, token);
        this.userSubject.next(user);
      }));
  }

  logout() {
    sessionStorage.removeItem(TOKEN_KEY);
    this.userSubject.next(null);
  }
}
