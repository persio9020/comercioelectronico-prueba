import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule, registerLocaleData } from '@angular/common';
import localeEsCo from '@angular/common/locales/es-CO';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { AuthService } from '../../core/services/auth.service';
import { ProductoService } from '../../core/services/producto.service';
import { Categoria, FiltroProducto, Marca, Producto } from '../../core/models/producto.model';

registerLocaleData(localeEsCo);

@Component({
  selector: 'app-productos',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './productos.component.html',
})
export class ProductosComponent implements OnInit {
  readonly auth = inject(AuthService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly productoService = inject(ProductoService);

  productos: Producto[] = [];
  categorias: Categoria[] = [];
  marcas: Marca[] = [];
  productoSeleccionado: Producto | null = null;
  cargando = false;
  error = '';
  catalogosError = '';
  totalElementos = 0;
  readonly filtros: FiltroProducto = {
    texto: '',
    orden: 'nombre',
    direccion: 'asc',
    pagina: 0,
    tamano: 10,
  };

  ngOnInit(): void {
    forkJoin({
      categorias: this.productoService.listarCategorias(),
      marcas: this.productoService.listarMarcas(),
    }).subscribe({
      next: (catalogos) => {
        this.categorias = catalogos.categorias;
        this.marcas = catalogos.marcas;
        this.cdr.markForCheck();
      },
      error: () => {
        this.catalogosError =
          'No fue posible cargar categorías y marcas. Los filtros de catálogo estarán temporalmente vacíos.';
        this.cdr.markForCheck();
      },
    });
    this.cargarProductos();
  }

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.totalElementos / this.filtros.tamano));
  }
  get desde(): number {
    return this.totalElementos === 0 ? 0 : this.filtros.pagina * this.filtros.tamano + 1;
  }
  get hasta(): number {
    return Math.min((this.filtros.pagina + 1) * this.filtros.tamano, this.totalElementos);
  }
  get initials(): string {
    return (this.auth.session()?.nombre ?? 'U')
      .split(' ')
      .slice(0, 2)
      .map((part) => part[0])
      .join('')
      .toUpperCase();
  }

  cargarProductos(): void {
    if (
      this.filtros.precioMinimo !== undefined &&
      this.filtros.precioMaximo !== undefined &&
      this.filtros.precioMinimo > this.filtros.precioMaximo
    ) {
      this.error = 'El precio mínimo no puede ser mayor que el precio máximo.';
      this.productos = [];
      this.totalElementos = 0;
      return;
    }
    this.cargando = true;
    this.error = '';
    this.productoService.buscar(this.filtros).subscribe({
      next: (pagina) => {
        this.productos = pagina.contenido;
        this.totalElementos = pagina.totalElementos;
        this.cargando = false;
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.error =
          err?.error?.mensaje ??
          err?.error?.message ??
          'Verifica que el backend esté disponible y que tu sesión siga activa.';
        this.cargando = false;
        this.cdr.markForCheck();
      },
    });
  }

  aplicarFiltros(): void {
    this.filtros.pagina = 0;
    this.cargarProductos();
  }
  limpiarFiltros(): void {
    this.filtros.texto = '';
    this.filtros.categoriaId = undefined;
    this.filtros.marcaId = undefined;
    this.filtros.precioMinimo = undefined;
    this.filtros.precioMaximo = undefined;
    this.filtros.orden = 'nombre';
    this.filtros.direccion = 'asc';
    this.filtros.pagina = 0;
    this.cargarProductos();
  }
  cambiarPagina(delta: number): void {
    this.filtros.pagina += delta;
    this.cargarProductos();
  }
  cambiarDireccion(): void {
    this.filtros.direccion = this.filtros.direccion === 'asc' ? 'desc' : 'asc';
    this.aplicarFiltros();
  }
  verDetalle(producto: Producto): void {
    this.productoSeleccionado = producto;
  }
  cerrarDetalle(): void {
    this.productoSeleccionado = null;
  }
  logout(): void {
    this.auth.logout();
    location.assign('/login');
  }
}
