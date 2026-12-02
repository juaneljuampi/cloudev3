import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideAuth, withAppInitializerAuthCheck } from 'angular-auth-oidc-client';
import { AppComponent } from './app/app.component';
import { environment } from './environments/environment';
import { authInterceptor } from './app/auth.interceptor';

const providers = [provideHttpClient(withInterceptors([authInterceptor]))];

if (environment.authMode === 'oidc') {
  providers.push(provideAuth({ config: {
    authority: environment.oidc.authority,
    clientId: environment.oidc.clientId,
    redirectUrl: environment.oidc.redirectUrl,
    postLogoutRedirectUri: environment.oidc.redirectUrl,
    scope: environment.oidc.scope,
    responseType: 'code',
    silentRenew: true,
    useRefreshToken: true,
    ignoreNonceAfterRefresh: true
  }}, withAppInitializerAuthCheck()));
}

bootstrapApplication(AppComponent, { providers }).catch(err => console.error(err));
