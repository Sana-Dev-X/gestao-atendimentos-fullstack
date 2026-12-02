import { computed, Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly credential = signal(sessionStorage.getItem('clara-demo-auth'));
  readonly autenticado = computed(() => !!this.credential());

  login(usuario: string, senha: string): void {
    const value = btoa(`${usuario}:${senha}`);
    sessionStorage.setItem('clara-demo-auth', value);
    this.credential.set(value);
  }

  logout(): void {
    sessionStorage.removeItem('clara-demo-auth');
    this.credential.set(null);
  }

  authorization(): string | null {
    const value = this.credential();
    return value ? `Basic ${value}` : null;
  }
}
