import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule, registerLocaleData } from '@angular/common';
import localeEsCo from '@angular/common/locales/es-CO';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { AuthService } from '../../core/services/auth.service';
import { ProductoService } from '../../core/services/producto.service';
import { PedidoService } from '../../core/services/pedido.service';
import { CrearPedidoSolicitud, Pedido, ProductoSeleccion } from '../../core/models/pedido.model';

registerLocaleData(localeEsCo);

@Component({
  selector: 'app-pedidos',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './pedidos.component.html',
  styleUrl: './pedidos.component.css',
})
export class PedidosComponent implements OnInit {
  readonly auth = inject(AuthService);
  private readonly pedidoService = inject(PedidoService);
  private readonly productoService = inject(ProductoService);
  private readonly cdr = inject(ChangeDetectorRef);

  pedidos: Pedido[] = [];
  productos: ProductoSeleccion[] = [];
  seleccionado: Pedido | null = null;
  cargando = false;
  guardando = false;
  error = '';
  mensaje = '';
  mostrarFormulario = false;
  textoBusqueda = '';
  productoId: number | null = null;
  cantidad = 1;
  lineas: { productoId: number; cantidad: number; nombre: string; precio: number }[] = [];
  formulario = {
    destinatario: '',
    telefono: '',
    direccion: '',
    complemento: '',
    ciudad: '',
    departamento: '',
    codigoPostal: '',
    pais: 'Colombia',
  };

  get esAdmin(): boolean {
    return this.auth.isAdministrator();
  }
  get iniciales(): string {
    return (this.auth.session()?.nombre ?? 'U')
      .split(' ')
      .slice(0, 2)
      .map((x) => x[0])
      .join('')
      .toUpperCase();
  }
  get productosFiltrados(): ProductoSeleccion[] {
    const q = this.textoBusqueda.trim().toLowerCase();
    return this.productos.filter(
      (p) => p.estado === 'ACTIVO' && (!q || `${p.nombre} ${p.sku}`.toLowerCase().includes(q)),
    );
  }

  ngOnInit(): void {
    this.cargarPedidos();
    this.productoService
      .buscar({
        orden: 'nombre',
        direccion: 'asc',
        pagina: 0,
        tamano: 100,
      })
      .subscribe({
        next: (pagina) => {
          this.productos = pagina.contenido.map((p) => ({
            id: p.id,
            sku: p.sku,
            nombre: p.nombre,
            precioVenta: p.precioVenta,
            estado: p.estado,
          }));
          this.cdr.markForCheck();
        },
        error: () => {
          this.error = 'No fue posible consultar el catálogo de productos.';
          this.cdr.markForCheck();
        },
      });
  }

  cargarPedidos(): void {
    this.cargando = true;
    this.error = '';
    this.pedidoService.listar().subscribe({
      next: (data) => {
        this.pedidos = data;
        this.cargando = false;
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.error =
          err?.error?.mensaje ?? err?.error?.message ?? 'No fue posible cargar los pedidos.';
        this.cargando = false;
        this.cdr.markForCheck();
      },
    });
  }

  abrirFormulario(): void {
    this.mensaje = '';
    this.error = '';
    this.lineas = [];
    this.formulario = {
      destinatario: this.auth.session()?.nombre ?? '',
      telefono: '',
      direccion: '',
      complemento: '',
      ciudad: '',
      departamento: '',
      codigoPostal: '',
      pais: 'Colombia',
    };
    this.mostrarFormulario = true;
  }

  agregarProducto(): void {
    const producto = this.productos.find((p) => p.id === Number(this.productoId));
    if (!producto || this.cantidad < 1 || !Number.isInteger(this.cantidad)) return;
    const existente = this.lineas.find((l) => l.productoId === producto.id);
    if (existente) existente.cantidad += this.cantidad;
    else
      this.lineas.push({
        productoId: producto.id,
        cantidad: this.cantidad,
        nombre: producto.nombre,
        precio: producto.precioVenta,
      });
    this.productoId = null;
    this.cantidad = 1;
  }

  quitarLinea(id: number): void {
    this.lineas = this.lineas.filter((l) => l.productoId !== id);
  }
  get subtotalEstimado(): number {
    return this.lineas.reduce((s, l) => s + l.precio * l.cantidad, 0);
  }

  /**
   * Escenarios informativos: el backend decide el descuento real al registrar
   * el pedido. El 10 % y el 50 % son descuentos principales excluyentes.
   * El 5 % frecuente se calcula sobre el saldo después del descuento principal.
   */
  get descuentoPromocionalEstimado(): number {
    return this.redondear(this.subtotalEstimado * 0.10);
  }

  get totalPromocionalEstimado(): number {
    return this.subtotalEstimado - this.descuentoPromocionalEstimado;
  }

  get descuentoAleatorioEstimado(): number {
    return this.redondear(this.subtotalEstimado * 0.50);
  }

  get totalAleatorioEstimado(): number {
    return this.subtotalEstimado - this.descuentoAleatorioEstimado;
  }

  get descuentoFrecuenteSobrePromocion(): number {
    return this.redondear(this.totalPromocionalEstimado * 0.05);
  }

  get totalConPromocionYFrecuente(): number {
    return this.totalPromocionalEstimado - this.descuentoFrecuenteSobrePromocion;
  }

  get descuentoFrecuenteSobreAleatorio(): number {
    return this.redondear(this.totalAleatorioEstimado * 0.05);
  }

  get totalConAleatorioYFrecuente(): number {
    return this.totalAleatorioEstimado - this.descuentoFrecuenteSobreAleatorio;
  }

  private redondear(valor: number): number {
    return Math.round((valor + Number.EPSILON) * 100) / 100;
  }

  crearPedido(): void {
    if (!this.lineas.length) {
      this.error = 'Agrega al menos un producto al pedido.';
      return;
    }
    const solicitud: CrearPedidoSolicitud = {
      ...this.formulario,
      productos: this.lineas.map((l) => ({ productoId: l.productoId, cantidad: l.cantidad })),
    };
    this.guardando = true;
    this.error = '';
    this.mensaje = '';
    this.pedidoService.crear(solicitud).subscribe({
      next: (pedido) => {
        this.guardando = false;
        this.mostrarFormulario = false;
        const formatoCOP = (valor: number) =>
          valor.toLocaleString('es-CO', {
            style: 'currency',
            currency: 'COP',
            maximumFractionDigits: 0,
          });
        const porcentajeAplicado = pedido.subtotal > 0
          ? (pedido.descuentoTotal / pedido.subtotal) * 100
          : 0;
        const porcentajeTexto = new Intl.NumberFormat('es-CO', {
          maximumFractionDigits: 2,
        }).format(porcentajeAplicado);

        this.mensaje = pedido.descuentoTotal > 0
          ? `Pedido ${pedido.numero} creado correctamente. Descuento aplicado: ${porcentajeTexto}% (${formatoCOP(pedido.descuentoTotal)}). Total: ${formatoCOP(pedido.total)}. Se reservaron las existencias.`
          : `Pedido ${pedido.numero} creado correctamente. En esta compra no se aplicó descuento. Total: ${formatoCOP(pedido.total)}. Se reservaron las existencias.`;
        this.cargarPedidos();
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.guardando = false;
        this.error =
          err?.error?.mensaje ??
          err?.error?.message ??
          'No fue posible crear el pedido. Verifica los datos y las existencias.';
        this.cdr.markForCheck();
      },
    });
  }

  verDetalle(pedido: Pedido): void {
    this.pedidoService.consultar(pedido.id).subscribe({
      next: (data) => {
        this.seleccionado = data;
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.error = err?.error?.mensaje ?? 'No fue posible consultar el detalle.';
        this.cdr.markForCheck();
      },
    });
  }

  cerrarDetalle(): void {
    this.seleccionado = null;
  }

  ejecutarAccion(
    pedido: Pedido,
    accion: 'confirmar' | 'preparar' | 'completar' | 'cancelar',
  ): void {
    const etiquetas = {
      confirmar: 'confirmar',
      preparar: 'pasar a preparación',
      completar: 'completar',
      cancelar: 'cancelar',
    };
    if (!confirm(`¿Estás seguro de ${etiquetas[accion]} el pedido ${pedido.numero}?`)) return;
    this.guardando = true;
    this.error = '';
    this.mensaje = '';
    const llamadas = {
      confirmar: () => this.pedidoService.confirmar(pedido.id),
      preparar: () => this.pedidoService.preparar(pedido.id),
      completar: () => this.pedidoService.completar(pedido.id),
      cancelar: () => this.pedidoService.cancelar(pedido.id),
    };
    llamadas[accion]().subscribe({
      next: (actualizado) => {
        this.guardando = false;
        this.mensaje = `El pedido ${actualizado.numero} ahora está ${this.etiquetaEstado(actualizado.estado)}.`;
        this.seleccionado = actualizado;
        this.cargarPedidos();
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.guardando = false;
        this.error =
          err?.error?.mensaje ??
          err?.error?.message ??
          'No fue posible actualizar el estado del pedido.';
        this.cdr.markForCheck();
      },
    });
  }

  etiquetaEstado(estado: string): string {
    return (estado ?? '').replaceAll('_', ' ').toLowerCase();
  }
  puedeConfirmar(p: Pedido): boolean {
    return this.esAdmin && p.estado === 'PENDIENTE';
  }
  puedePreparar(p: Pedido): boolean {
    return this.esAdmin && p.estado === 'CONFIRMADA';
  }
  puedeCompletar(p: Pedido): boolean {
    return this.esAdmin && p.estado === 'EN_PREPARACION';
  }
  puedeCancelar(p: Pedido): boolean {
    return p.estado === 'PENDIENTE' || (this.esAdmin && p.estado === 'CONFIRMADA');
  }
  cerrarFormulario(): void {
    this.mostrarFormulario = false;
    this.error = '';
  }
  logout(): void {
    this.auth.logout();
    location.assign('/login');
  }
}
