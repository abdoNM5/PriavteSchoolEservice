import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-layout',
  imports: [CommonModule, RouterModule],
  templateUrl: './layout.html',
})
export class Layout {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly currentUser = toSignal(this.auth.user$);

  get user() {
    return this.currentUser();
  }

  get userRole() {
    return this.user?.role;
  }

  constructor() {
    const target = this.router.currentNavigation()?.extractedUrl.toString() ?? this.router.url;
    if (target === '/' && this.user) {
      void this.router.navigate(['/', this.user.role.toLowerCase()], { replaceUrl: true });
    }
  }

  logout() {
    this.auth.logout();
    void this.router.navigate(['/login']);
  }
}
