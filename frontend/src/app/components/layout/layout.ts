import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-layout',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './layout.html'
})
export class Layout implements OnInit {
  user: any;

  constructor(private authService: AuthService, private router: Router) {}

  ngOnInit() {
    this.authService.user$.subscribe(user => {
      if (user) {
        this.user = user;
        this.redirectBasedOnRole();
      }
    });
  }

  get userRole() {
    return this.user?.role;
  }

  redirectBasedOnRole() {
    if (this.router.url === '/') {
      switch (this.userRole) {
        case 'ADMIN': this.router.navigate(['/admin']); break;
        case 'TEACHER': this.router.navigate(['/teacher']); break;
        case 'STUDENT': this.router.navigate(['/student']); break;
        case 'PARENT': this.router.navigate(['/parent']); break;
      }
    }
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
