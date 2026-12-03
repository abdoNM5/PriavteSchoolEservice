import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, CanActivateChildFn, Router } from '@angular/router';
import { filter, map, take } from 'rxjs';
import { AuthService, Role } from './services/auth.service';

function checkRoute(route: ActivatedRouteSnapshot) {
  const auth = inject(AuthService);
  const router = inject(Router);
  const required = route.data['role'] as Role | undefined;

  return auth.user$.pipe(
    filter(user => user !== undefined),
    take(1),
    map(user => {
      if (!user) return router.createUrlTree(['/login']);
      if (required && user.role !== required) return router.createUrlTree(['/', user.role.toLowerCase()]);
      return true;
    }),
  );
}

export const authGuard = checkRoute;
export const roleGuard: CanActivateChildFn = checkRoute;
