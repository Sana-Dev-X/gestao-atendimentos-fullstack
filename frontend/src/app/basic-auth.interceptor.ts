import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from './auth.service';

export const basicAuthInterceptor: HttpInterceptorFn = (request, next) => {
  const authorization = inject(AuthService).authorization();
  return next(authorization ? request.clone({ setHeaders: { Authorization: authorization } }) : request);
};
