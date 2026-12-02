import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { OidcSecurityService } from 'angular-auth-oidc-client';
import { environment } from '../environments/environment';
import { switchMap } from 'rxjs';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  if (!request.url.startsWith(environment.apiUrl)) return next(request);
  if (environment.authMode === 'local') {
    const token = sessionStorage.getItem('pedidos360_local_token');
    return next(request.clone({ setHeaders: token ? { Authorization: `Bearer ${token}` } : {} }));
  }
  const oidc = inject(OidcSecurityService, { optional: true });
  if (!oidc) return next(request);
  return oidc.getAccessToken().pipe(switchMap(token => next(request.clone({
    setHeaders: token ? { Authorization: `Bearer ${token}` } : {}
  }))));
};
