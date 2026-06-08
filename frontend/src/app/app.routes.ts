import { Routes } from '@angular/router';
import { Login } from './components/login/login';
import { Layout } from './components/layout/layout';
import { AdminDashboard } from './components/admin-dashboard/admin-dashboard';
import { TeacherDashboard } from './components/teacher-dashboard/teacher-dashboard';
import { StudentDashboard } from './components/student-dashboard/student-dashboard';
import { ParentDashboard } from './components/parent-dashboard/parent-dashboard';
import { authGuard } from './auth.guard';

export const routes: Routes = [
  { path: 'login', component: Login },
  {
    path: '',
    component: Layout,
    canActivate: [authGuard],
    children: [
      { path: 'admin', component: AdminDashboard },
      { path: 'teacher', component: TeacherDashboard },
      { path: 'student', component: StudentDashboard },
      { path: 'parent', component: ParentDashboard },
    ]
  },
  { path: '**', redirectTo: '/login' }
];
