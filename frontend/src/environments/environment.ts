export const environment = {
  apiUrl: '/api',
  authMode: 'local' as 'local' | 'oidc',
  oidc: { authority: 'https://TU_IDAAS', clientId: 'TU_CLIENT_ID', redirectUrl: 'http://localhost:4200', scope: 'openid profile email' }
};
