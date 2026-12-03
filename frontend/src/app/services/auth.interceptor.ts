import { HttpInterceptorFn } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { TOKEN_KEY } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  if (!request.url.startsWith(environment.apiUrl + '/') ||
      request.url === environment.apiUrl + '/auth/login') {
    return next(request);
  }

  const token = sessionStorage.getItem(TOKEN_KEY);
  return next(token ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : request);
};
