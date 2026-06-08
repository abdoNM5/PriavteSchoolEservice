import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { tap, catchError } from 'rxjs/operators';
import { BehaviorSubject, of } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private userSubject = new BehaviorSubject<any>(null);
  public user$ = this.userSubject.asObservable();

  constructor(private http: HttpClient) {
    if (this.getToken()) {
      this.fetchMe().subscribe();
    }
  }

  login(credentials: any) {
    return this.http.post<any>(`${environment.apiUrl}/auth/login`, credentials).pipe(
      tap(res => {
        if (res && res.token) {
          localStorage.setItem('token', res.token);
          this.fetchMe().subscribe();
        }
      })
    );
  }

  fetchMe() {
    return this.http.get<any>(`${environment.apiUrl}/auth/me`).pipe(
      tap(user => this.userSubject.next(user)),
      catchError(() => {
        this.logout();
        return of(null);
      })
    );
  }

  logout() {
    localStorage.removeItem('token');
    this.userSubject.next(null);
  }

  getToken() {
    return localStorage.getItem('token');
  }

  get currentUser() {
    return this.userSubject.value;
  }
}
