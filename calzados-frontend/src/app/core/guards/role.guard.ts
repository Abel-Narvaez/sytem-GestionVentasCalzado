import { inject } from '@angular/core';
import { Router, CanActivateFn } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const roleGuard = (requiredRole: string): CanActivateFn => {
  return () => {
    const auth   = inject(AuthService);
    const router = inject(Router);
    return auth.hasRole(requiredRole)
      ? true
      : router.createUrlTree(['/dashboard']);
  };
};