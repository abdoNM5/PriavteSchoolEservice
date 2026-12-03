import { Routes } from '@angular/router';
import { Login } from './components/login/login';
import { Layout } from './components/layout/layout';
import { AdminDashboard } from './components/admin-dashboard/admin-dashboard';
import { TeacherDashboard } from './components/teacher-dashboard/teacher-dashboard';
import { StudentDashboard } from './components/student-dashboard/student-dashboard';
import { ParentDashboard } from './components/parent-dashboard/parent-dashboard';
import { authGuard, roleGuard } from './auth.guard';

export const routes: Routes = [
  { path: 'login', component: Login },
  {
    path: '',
    component: Layout,
    canActivate: [authGuard],
    canActivateChild: [roleGuard],
    children: [
      { path: 'admin', component: AdminDashboard, data: { role: 'ADMIN' } },
      { path: 'teacher', component: TeacherDashboard, data: { role: 'TEACHER' } },
      { path: 'student', component: StudentDashboard, data: { role: 'STUDENT' } },
      { path: 'parent', component: ParentDashboard, data: { role: 'PARENT' } },
    ]
  },
  { path: '**', redirectTo: '/login' }
];
