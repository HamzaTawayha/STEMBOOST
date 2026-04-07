import { inject } from '@angular/core';
import { Router, CanActivateFn } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const roleGuard = (requiredRole: string): CanActivateFn => {
  return (route, state) => {
    const authService = inject(AuthService);
    const router = inject(Router);

    const user = authService.currentUser();

    if (!user) {
      router.navigate(['/login'], { queryParams: { returnUrl: state.url } });
      return false;
    }

    if (user.roles && user.roles.includes(requiredRole)) {
      return true;
    }

    router.navigate(['/login']);
    return false;
  };
};

export const learnerGuard: CanActivateFn = roleGuard('ROLE_LEARNER');
export const adminGuard: CanActivateFn = roleGuard('ROLE_ADMIN');
