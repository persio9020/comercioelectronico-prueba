import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const session = inject(AuthService).session();
  if (!session?.token || request.url.includes('/api/v1/auth/login')) return next(request);
  return next(request.clone({ setHeaders: { Authorization: `Bearer ${session.token}` } }));
};
