import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { MatSnackBar } from '@angular/material/snack-bar';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const auth  = inject(AuthService);
  const snack = inject(MatSnackBar);

  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      if (err.status === 401) {
        auth.logout();
      }
      const mensaje = err.error?.mensaje ?? 'Error de comunicación con el servidor';
      snack.open(mensaje, 'Cerrar', {
        duration: 4000,
        panelClass: ['snack-error']
      });
      return throwError(() => err);
    })
  );
};