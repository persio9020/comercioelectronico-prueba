import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule, registerLocaleData } from '@angular/common';
import localeEsCo from '@angular/common/locales/es-CO';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { UsuarioService } from '../../core/services/usuario.service';
import {
  ActualizacionUsuarioSolicitud,
  RegistroUsuarioSolicitud,
  Usuario,
} from '../../core/models/usuario.model';

registerLocaleData(localeEsCo);

@Component({
  selector: 'app-usuarios',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './usuarios.component.html',
  styleUrl: './usuarios.component.css',
})
export class UsuariosComponent implements OnInit {
  readonly auth = inject(AuthService);
  private readonly service = inject(UsuarioService);
  private readonly cdr = inject(ChangeDetectorRef);

  usuarios: Usuario[] = [];
  seleccionado: Usuario | null = null;
  cargando = false;
  guardando = false;
  error = '';
  mensaje = '';
  texto = '';
  estado = '';
  pagina = 0;
  readonly tamano = 10;
  totalElementos = 0;
  mostrarFormulario = false;
  modo: 'crear' | 'editar' = 'crear';
  usuarioId: number | null = null;
  formulario: RegistroUsuarioSolicitud & ActualizacionUsuarioSolicitud = {
    nombre: '',
    apellido: '',
    correoElectronico: '',
    contrasena: '',
  };
  rolNuevo = 'CLIENTE';

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.totalElementos / this.tamano));
  }
  get desde(): number {
    return this.totalElementos ? this.pagina * this.tamano + 1 : 0;
  }
  get hasta(): number {
    return Math.min((this.pagina + 1) * this.tamano, this.totalElementos);
  }
  get iniciales(): string {
    return (this.auth.session()?.nombre ?? 'A')
      .split(' ')
      .slice(0, 2)
      .map((x) => x[0])
      .join('')
      .toUpperCase();
  }

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando = true;
    this.error = '';
    this.service.listar(this.texto, this.estado, this.pagina, this.tamano).subscribe({
      next: (r) => {
        this.usuarios = r.contenido;
        this.totalElementos = r.totalElementos;
        this.pagina = r.pagina;
        this.cargando = false;
        this.cdr.markForCheck();
      },
      error: (e) => {
        this.error =
          e?.error?.mensaje ?? e?.error?.message ?? 'No fue posible consultar los usuarios.';
        this.cargando = false;
        this.cdr.markForCheck();
      },
    });
  }

  buscar(): void {
    this.pagina = 0;
    this.cargar();
  }
  limpiar(): void {
    this.texto = '';
    this.estado = '';
    this.buscar();
  }
  cambiarPagina(delta: number): void {
    this.pagina += delta;
    this.cargar();
  }

  abrirCrear(): void {
    this.modo = 'crear';
    this.usuarioId = null;
    this.formulario = { nombre: '', apellido: '', correoElectronico: '', contrasena: '' };
    this.error = '';
    this.mostrarFormulario = true;
  }
  abrirEditar(u: Usuario): void {
    this.modo = 'editar';
    this.usuarioId = u.id;
    this.formulario = {
      nombre: u.nombre,
      apellido: u.apellido,
      correoElectronico: u.correoElectronico,
      contrasena: '',
    };
    this.error = '';
    this.mostrarFormulario = true;
  }
  guardar(): void {
    this.guardando = true;
    this.error = '';
    this.mensaje = '';
    if (this.modo === 'crear') {
      const solicitud: RegistroUsuarioSolicitud = {
        nombre: this.formulario.nombre.trim(),
        apellido: this.formulario.apellido.trim(),
        correoElectronico: this.formulario.correoElectronico.trim(),
        contrasena: this.formulario.contrasena,
      };
      this.service.registrar(solicitud).subscribe({
        next: (u) => {
          this.guardando = false;
          this.mostrarFormulario = false;
          this.mensaje = `Usuario ${u.nombre} ${u.apellido} creado correctamente con rol CLIENTE.`;
          this.pagina = 0;
          this.cargar();
          this.cdr.markForCheck();
        },
        error: (e) => {
          this.guardando = false;
          this.error =
            e?.error?.mensaje ?? e?.error?.message ?? 'No fue posible registrar el usuario.';
          this.cdr.markForCheck();
        },
      });
    } else if (this.usuarioId !== null) {
      const solicitud: ActualizacionUsuarioSolicitud = {
        nombre: this.formulario.nombre.trim(),
        apellido: this.formulario.apellido.trim(),
        correoElectronico: this.formulario.correoElectronico.trim(),
      };
      this.service.actualizar(this.usuarioId, solicitud).subscribe({
        next: () => {
          this.guardando = false;
          this.mostrarFormulario = false;
          this.mensaje = 'Los datos del usuario fueron actualizados.';
          this.cargar();
          this.cdr.markForCheck();
        },
        error: (e) => {
          this.guardando = false;
          this.error =
            e?.error?.mensaje ?? e?.error?.message ?? 'No fue posible actualizar el usuario.';
          this.cdr.markForCheck();
        },
      });
    }
  }

  cambiarEstado(u: Usuario): void {
    const nuevo = u.codigoEstado === 'ACTIVO' ? 'INACTIVO' : 'ACTIVO';
    if (!confirm(`¿Deseas cambiar el estado de ${u.nombre} ${u.apellido} a ${nuevo}?`)) return;
    this.service.cambiarEstado(u.id, nuevo).subscribe({
      next: () => {
        this.mensaje = `Estado actualizado a ${nuevo}.`;
        this.cargar();
      },
      error: (e) => {
        this.error = e?.error?.mensaje ?? e?.error?.message ?? 'No fue posible cambiar el estado.';
        this.cdr.markForCheck();
      },
    });
  }

  desactivar(u: Usuario): void {
    if (!confirm(`¿Confirmas la desactivación de ${u.nombre} ${u.apellido}?`)) return;
    this.service.desactivar(u.id).subscribe({
      next: () => {
        this.mensaje = 'Usuario desactivado correctamente.';
        this.cargar();
      },
      error: (e) => {
        this.error =
          e?.error?.mensaje ?? e?.error?.message ?? 'No fue posible desactivar el usuario.';
        this.cdr.markForCheck();
      },
    });
  }

  asignarRol(u: Usuario): void {
    if (u.roles.includes(this.rolNuevo)) {
      this.error = 'El usuario ya tiene asignado ese rol.';
      return;
    }
    if (!confirm(`¿Asignar el rol ${this.rolNuevo} a ${u.nombre} ${u.apellido}?`)) return;
    this.service.asignarRol(u.id, this.rolNuevo).subscribe({
      next: () => {
        this.mensaje = `Rol ${this.rolNuevo} asignado correctamente.`;
        this.cargar();
      },
      error: (e) => {
        this.error = e?.error?.mensaje ?? e?.error?.message ?? 'No fue posible asignar el rol.';
        this.cdr.markForCheck();
      },
    });
  }

  verDetalle(u: Usuario): void {
    this.service.consultar(u.id).subscribe({
      next: (r) => {
        this.seleccionado = r;
        this.cdr.markForCheck();
      },
      error: (e) => {
        this.error =
          e?.error?.mensaje ?? e?.error?.message ?? 'No fue posible consultar el usuario.';
        this.cdr.markForCheck();
      },
    });
  }
  cerrarDetalle(): void {
    this.seleccionado = null;
  }
  cerrarFormulario(): void {
    this.mostrarFormulario = false;
    this.error = '';
  }
  etiquetaRol(roles: string[]): string {
    return roles?.join(', ') || 'Sin roles';
  }
  logout(): void {
    this.auth.logout();
    location.assign('/login');
  }
}
