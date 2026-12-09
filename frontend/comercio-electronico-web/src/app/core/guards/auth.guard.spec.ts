import { TestBed } from '@angular/core/testing';
import { Router, UrlTree } from '@angular/router';
import { authGuard, adminGuard } from './auth.guard';
import { AuthService } from '../services/auth.service';

describe('Auth guards', () => {
  let auth: { isAuthenticated: ReturnType<typeof vi.fn>; isAdministrator: ReturnType<typeof vi.fn> };
  let router: Router;

  beforeEach(() => {
    auth = { isAuthenticated: vi.fn(), isAdministrator: vi.fn() };
    TestBed.configureTestingModule({
      providers: [
        { provide: AuthService, useValue: auth },
        { provide: Router, useValue: { createUrlTree: vi.fn((path: string[]) => ({ path }) as unknown as UrlTree) } },
      ],
    });
    router = TestBed.inject(Router);
  });

  it('permite acceder cuando existe sesión', () => {
    auth.isAuthenticated.mockReturnValue(true);
    expect(TestBed.runInInjectionContext(() => authGuard({} as never, {} as never))).toBe(true);
  });

  it('redirige a login cuando no existe sesión', () => {
    auth.isAuthenticated.mockReturnValue(false);
    const result = TestBed.runInInjectionContext(() => authGuard({} as never, {} as never));
    expect(result).toBeTruthy();
    expect(router.createUrlTree).toHaveBeenCalledWith(['/login']);
  });

  it('permite el acceso de administrador', () => {
    auth.isAuthenticated.mockReturnValue(true);
    auth.isAdministrator.mockReturnValue(true);
    expect(TestBed.runInInjectionContext(() => adminGuard({} as never, {} as never))).toBe(true);
  });

  it('redirige al dashboard a usuarios sin rol administrador', () => {
    auth.isAuthenticated.mockReturnValue(true);
    auth.isAdministrator.mockReturnValue(false);
    const result = TestBed.runInInjectionContext(() => adminGuard({} as never, {} as never));
    expect(result).toBeTruthy();
    expect(router.createUrlTree).toHaveBeenCalledWith(['/dashboard']);
  });
});
