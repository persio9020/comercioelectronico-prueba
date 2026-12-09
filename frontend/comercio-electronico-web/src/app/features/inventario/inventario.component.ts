import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule, registerLocaleData } from '@angular/common';
import localeEsCo from '@angular/common/locales/es-CO';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { AuthService } from '../../core/services/auth.service';
import { ProductoService } from '../../core/services/producto.service';
import { InventarioService } from '../../core/services/inventario.service';
import { Producto } from '../../core/models/producto.model';
import { AjusteInventarioSolicitud, Inventario, MovimientoInventario, TipoMovimientoInventario } from '../../core/models/inventario.model';

registerLocaleData(localeEsCo);

@Component({
  selector: 'app-inventario',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './inventario.component.html',
  styleUrl: './inventario.component.css'
})
export class InventarioComponent implements OnInit {
  readonly auth = inject(AuthService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly productoService = inject(ProductoService);
  private readonly inventarioService = inject(InventarioService);

  productos: Producto[] = [];
  productoId: number | null = null;
  inventario: Inventario | null = null;
  movimientos: MovimientoInventario[] = [];
  cargandoProductos = false;
  cargandoInventario = false;
  guardandoAjuste = false;
  error = '';
  mensaje = '';
  mostrarFormulario = false;

  ajuste: AjusteInventarioSolicitud = this.nuevoAjuste();
  readonly tiposMovimiento: { valor: TipoMovimientoInventario; etiqueta: string; ayuda: string }[] = [
    { valor: 'ENTRADA', etiqueta: 'Entrada', ayuda: 'Incrementa el stock físico.' },
    { valor: 'SALIDA', etiqueta: 'Salida', ayuda: 'Disminuye el stock físico sin afectar unidades reservadas.' },
    { valor: 'AJUSTE_POSITIVO', etiqueta: 'Ajuste positivo', ayuda: 'Corrige el stock físico incrementándolo.' },
    { valor: 'AJUSTE_NEGATIVO', etiqueta: 'Ajuste negativo', ayuda: 'Corrige el stock físico disminuyéndolo.' }
  ];

  ngOnInit(): void { this.cargarProductos(); }

  get initials(): string {
    return (this.auth.session()?.nombre ?? 'U').split(' ').slice(0, 2).map(p => p[0]).join('').toUpperCase();
  }

  get productoSeleccionado(): Producto | undefined {
    return this.productos.find(p => p.id === this.productoId);
  }

  cargarProductos(): void {
    this.cargandoProductos = true;
    this.error = '';
    this.productoService.buscar({ orden: 'nombre', direccion: 'asc', pagina: 0, tamano: 100 }).subscribe({
      next: pagina => {
        this.productos = pagina.contenido.filter(p => p.estado === 'ACTIVO');
        this.cargandoProductos = false;
        if (this.productos.length && this.productoId === null) {
          this.productoId = this.productos[0].id;
          this.cargarDetalleInventario();
        }
        this.cdr.markForCheck();
      },
      error: err => {
        this.error = this.mensajeError(err, 'No fue posible cargar el catálogo de productos.');
        this.cargandoProductos = false;
        this.cdr.markForCheck();
      }
    });
  }

  seleccionarProducto(): void {
    this.mensaje = '';
    this.error = '';
    this.inventario = null;
    this.movimientos = [];
    if (this.productoId !== null) this.cargarDetalleInventario();
  }

  cargarDetalleInventario(): void {
    if (this.productoId === null) return;
    this.cargandoInventario = true;
    this.error = '';
    forkJoin({
      inventario: this.inventarioService.consultar(this.productoId),
      movimientos: this.inventarioService.listarMovimientos(this.productoId)
    }).subscribe({
      next: resultado => {
        this.inventario = resultado.inventario;
        this.movimientos = resultado.movimientos;
        this.cargandoInventario = false;
        this.cdr.markForCheck();
      },
      error: err => {
        this.error = this.mensajeError(err, 'No fue posible consultar el inventario del producto seleccionado.');
        this.cargandoInventario = false;
        this.cdr.markForCheck();
      }
    });
  }

  abrirAjuste(): void {
    this.ajuste = this.nuevoAjuste();
    this.mensaje = '';
    this.error = '';
    this.mostrarFormulario = true;
  }

  cerrarAjuste(): void { if (!this.guardandoAjuste) this.mostrarFormulario = false; }

  registrarAjuste(): void {
    if (this.productoId === null) return;
    if (!Number.isInteger(this.ajuste.cantidad) || this.ajuste.cantidad <= 0) {
      this.error = 'La cantidad debe ser un número entero mayor que cero.';
      return;
    }
    if (this.ajuste.motivo && this.ajuste.motivo.length > 255) {
      this.error = 'El motivo no puede superar los 255 caracteres.';
      return;
    }
    const solicitud: AjusteInventarioSolicitud = {
      tipoMovimiento: this.ajuste.tipoMovimiento,
      cantidad: this.ajuste.cantidad,
      motivo: this.ajuste.motivo?.trim() || null
    };
    this.guardandoAjuste = true;
    this.error = '';
    this.mensaje = '';
    this.inventarioService.ajustar(this.productoId, solicitud).subscribe({
      next: inventario => {
        this.inventario = inventario;
        this.mostrarFormulario = false;
        this.guardandoAjuste = false;
        this.mensaje = 'El movimiento de inventario se registró correctamente.';
        this.cargarDetalleInventario();
        this.cdr.markForCheck();
      },
      error: err => {
        this.error = this.mensajeError(err, 'No fue posible registrar el movimiento. Verifica las existencias y vuelve a intentarlo.');
        this.guardandoAjuste = false;
        this.cdr.markForCheck();
      }
    });
  }

  etiquetaMovimiento(tipo: string): string {
    const etiquetas: Record<string, string> = {
      ENTRADA: 'Entrada', SALIDA: 'Salida', RESERVA: 'Reserva', LIBERACION: 'Liberación',
      AJUSTE_POSITIVO: 'Ajuste positivo', AJUSTE_NEGATIVO: 'Ajuste negativo'
    };
    return etiquetas[tipo] ?? tipo;
  }

  private nuevoAjuste(): AjusteInventarioSolicitud {
    return { tipoMovimiento: 'ENTRADA', cantidad: 1, motivo: '' };
  }

  private mensajeError(err: any, predeterminado: string): string {
    return err?.error?.mensaje ?? err?.error?.message ?? err?.error?.detail ?? predeterminado;
  }

  logout(): void { this.auth.logout(); location.assign('/login'); }
}
