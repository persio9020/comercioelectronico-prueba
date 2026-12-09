import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { LoginComponent } from './login.component';
import { AuthService } from '../../core/services/auth.service';

describe('LoginComponent', () => {
  let auth: { login: ReturnType<typeof vi.fn> };
  let router: Router;

  beforeEach(async () => {
    auth = { login: vi.fn() };
    await TestBed.configureTestingModule({
      imports: [LoginComponent],
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: auth },
      ],
    }).compileComponents();
    router = TestBed.inject(Router);
  });

  it('crea el formulario con campos requeridos', () => {
    const fixture = TestBed.createComponent(LoginComponent);
    const component = fixture.componentInstance;
    expect(component.form.invalid).toBe(true);
    expect(component.form.controls.correoElectronico.hasError('required')).toBe(true);
    expect(component.form.controls.contrasena.hasError('required')).toBe(true);
  });

  it('no llama al servicio cuando el formulario es inválido', () => {
    const component = TestBed.createComponent(LoginComponent).componentInstance;
    component.submit();
    expect(auth.login).not.toHaveBeenCalled();
  });

  it('inicia sesión y navega al dashboard', async () => {
    const navigate = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    auth.login.mockReturnValue(of({ token: 'abc' }));
    const component = TestBed.createComponent(LoginComponent).componentInstance;
    component.form.setValue({ correoElectronico: 'cliente@prueba.com', contrasena: 'Clave123' });

    component.submit();

    expect(auth.login).toHaveBeenCalledWith({
      correoElectronico: 'cliente@prueba.com', contrasena: 'Clave123',
    });
    expect(navigate).toHaveBeenCalledWith(['/dashboard']);
    expect(component.loading()).toBe(false);
  });

  it('muestra el mensaje de error si falla la autenticación', () => {
    auth.login.mockReturnValue(throwError(() => ({ error: { message: 'Credenciales inválidas' } })));
    const component = TestBed.createComponent(LoginComponent).componentInstance;
    component.form.setValue({ correoElectronico: 'cliente@prueba.com', contrasena: 'incorrecta' });

    component.submit();

    expect(component.error()).toContain('Credenciales inválidas');
    expect(component.loading()).toBe(false);
  });
});
