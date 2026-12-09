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
  template: `
    <div class="app-shell">
      <aside class="sidebar">
        <a class="sidebar-brand" routerLink="/dashboard"><span class="brand-mark">C</span><span>Comercio<span class="brand-light">Pro</span></span></a>
        <div class="nav-caption">MENÚ PRINCIPAL</div>
        <nav class="main-nav">
          <a class="nav-link" routerLink="/dashboard"><span>▦</span> Resumen</a>
          <a class="nav-link active" routerLink="/productos"><span>▣</span> Productos</a>
          <a class="nav-link" routerLink="/inventario"><span>▤</span> Inventario</a>
          <a class="nav-link" routerLink="/pedidos"><span>▧</span> Pedidos</a>
          @if (auth.isAdministrator()) { <a class="nav-link" routerLink="/usuarios"><span>♙</span> Usuarios</a> }
        </nav>
        <div class="sidebar-bottom">
          <div class="help-card"><span class="help-icon">?</span><strong>¿Necesitas ayuda?</strong><p>Consulta la documentación de la plataforma.</p></div>
          <button class="logout-button" (click)="logout()">↪ &nbsp; Cerrar sesión</button>
        </div>
      </aside>

      <main class="workspace">
        <header class="topbar">
          <div class="breadcrumb"><a routerLink="/dashboard">Principal</a><span>/</span><strong>Productos</strong></div>
          <div class="topbar-user"><div class="avatar">{{ initials }}</div><div><strong>{{ auth.session()?.nombre }}</strong><small>{{ auth.isAdministrator() ? 'Administrador' : 'Cliente' }}</small></div></div>
        </header>

        <section class="page-content products-page">
          <div class="products-heading">
            <div><span class="eyebrow">CATÁLOGO COMERCIAL</span><h1>Productos</h1><p class="module-description">Consulta y encuentra fácilmente los productos registrados.</p></div>
            <div class="products-count"><strong>{{ totalElementos }}</strong><span>productos encontrados</span></div>
          </div>

          @if (catalogosError) { <div class="catalog-warning">{{ catalogosError }}</div> }
          <section class="products-filter-card" aria-label="Filtros de productos">
            <form (ngSubmit)="aplicarFiltros()">
              <div class="product-search-field"><label for="textoProducto">Buscar producto</label><div class="search-input"><span>⌕</span><input id="textoProducto" name="texto" [(ngModel)]="filtros.texto" placeholder="Nombre, SKU o descripción..."><button type="submit" aria-label="Buscar">Buscar</button></div></div>
              <div class="product-filter-grid">
                <div class="filter-field"><label for="categoria">Categoría</label><select id="categoria" name="categoria" [(ngModel)]="filtros.categoriaId"><option [ngValue]="undefined">Todas las categorías</option>@for (categoria of categorias; track categoria.id) { <option [ngValue]="categoria.id">{{ categoria.nombre }}</option> }</select></div>
                <div class="filter-field"><label for="marca">Marca</label><select id="marca" name="marca" [(ngModel)]="filtros.marcaId"><option [ngValue]="undefined">Todas las marcas</option>@for (marca of marcas; track marca.id) { <option [ngValue]="marca.id">{{ marca.nombre }}</option> }</select></div>
                <div class="filter-field"><label for="precioMinimo">Precio mínimo</label><input id="precioMinimo" name="precioMinimo" type="number" min="0" step="0.01" [(ngModel)]="filtros.precioMinimo" placeholder="$ 0"></div>
                <div class="filter-field"><label for="precioMaximo">Precio máximo</label><input id="precioMaximo" name="precioMaximo" type="number" min="0" step="0.01" [(ngModel)]="filtros.precioMaximo" placeholder="Sin límite"></div>
              </div>
              <div class="filter-actions"><button class="text-button" type="button" (click)="limpiarFiltros()">Limpiar filtros</button><button class="filter-submit" type="submit">Aplicar filtros</button></div>
            </form>
          </section>

          <section class="products-table-card">
            <div class="table-toolbar"><div><h2>Listado de productos</h2><p>Visualiza los productos disponibles en el catálogo.</p></div><div class="sort-control"><label for="orden">Ordenar por</label><select id="orden" name="orden" [(ngModel)]="filtros.orden" (ngModelChange)="aplicarFiltros()"><option value="nombre">Nombre</option><option value="sku">SKU</option><option value="precio">Precio</option><option value="fecha">Fecha de creación</option></select><button class="sort-direction" type="button" (click)="cambiarDireccion()" [attr.aria-label]="filtros.direccion === 'asc' ? 'Orden ascendente' : 'Orden descendente'">{{ filtros.direccion === 'asc' ? '↑' : '↓' }}</button></div></div>

            @if (cargando) {
              <div class="products-state"><span class="loading-spinner"></span><strong>Cargando productos...</strong><p>Estamos consultando el catálogo.</p></div>
            } @else if (error) {
              <div class="products-state products-error"><span>!</span><strong>No pudimos cargar los productos</strong><p>{{ error }}</p><button class="filter-submit" type="button" (click)="cargarProductos()">Intentar de nuevo</button></div>
            } @else if (productos.length === 0) {
              <div class="products-state"><span class="empty-products-icon">⌕</span><strong>No encontramos productos</strong><p>Prueba cambiando los filtros o el texto de búsqueda.</p><button class="text-button" type="button" (click)="limpiarFiltros()">Limpiar búsqueda</button></div>
            } @else {
              <div class="products-table-wrap"><table class="products-table"><thead><tr><th>PRODUCTO</th><th>SKU</th><th>CATEGORÍA</th><th>MARCA</th><th>PRECIO</th><th>ESTADO</th><th>CREACIÓN</th><th></th></tr></thead><tbody>
                @for (producto of productos; track producto.id) {
                  <tr><td><div class="product-name-cell"><span class="product-placeholder-icon">▣</span><div><strong>{{ producto.nombre }}</strong><small>{{ producto.descripcion || 'Sin descripción' }}</small></div></div></td><td><span class="sku-chip">{{ producto.sku }}</span></td><td>{{ producto.categoria || '—' }}</td><td>{{ producto.marca || '—' }}</td><td class="price-cell">{{ producto.precioVenta | currency:'COP':'symbol-narrow':'1.0-0':'es-CO' }}</td><td><span class="status-pill" [class.status-inactive]="producto.estado !== 'ACTIVO'">{{ producto.estado || '—' }}</span></td><td class="date-cell">{{ producto.fechaCreacion | date:'dd/MM/yyyy':'':'es-CO' }}</td><td><button class="row-action" type="button" (click)="verDetalle(producto)" [attr.aria-label]="'Ver producto ' + producto.nombre" title="Ver detalle">⋯</button></td></tr>
                }
              </tbody></table></div>
              <div class="products-pagination"><span>Mostrando <strong>{{ desde }}–{{ hasta }}</strong> de <strong>{{ totalElementos }}</strong> productos</span><div class="pagination-controls"><button type="button" [disabled]="filtros.pagina === 0" (click)="cambiarPagina(-1)">Anterior</button><span>Página {{ filtros.pagina + 1 }} de {{ totalPaginas }}</span><button type="button" [disabled]="filtros.pagina + 1 >= totalPaginas" (click)="cambiarPagina(1)">Siguiente</button></div></div>
            }
          </section>

          @if (productoSeleccionado) {
            <div class="product-detail-backdrop" (click)="cerrarDetalle()">
              <section class="product-detail-panel" role="dialog" aria-modal="true" aria-labelledby="detailTitle" (click)="$event.stopPropagation()">
                <div class="detail-header"><div><span class="eyebrow">DETALLE DEL CATÁLOGO</span><h2 id="detailTitle">{{ productoSeleccionado.nombre }}</h2></div><button type="button" class="detail-close" (click)="cerrarDetalle()" aria-label="Cerrar">×</button></div>
                <div class="detail-price">{{ productoSeleccionado.precioVenta | currency:'COP':'symbol-narrow':'1.0-0':'es-CO' }}</div>
                <div class="detail-grid"><div><small>SKU</small><strong>{{ productoSeleccionado.sku }}</strong></div><div><small>Estado</small><strong>{{ productoSeleccionado.estado }}</strong></div><div><small>Categoría</small><strong>{{ productoSeleccionado.categoria }}</strong></div><div><small>Marca</small><strong>{{ productoSeleccionado.marca }}</strong></div><div><small>Creación</small><strong>{{ productoSeleccionado.fechaCreacion | date:'dd/MM/yyyy HH:mm':'':'es-CO' }}</strong></div></div>
                <div class="detail-description"><small>DESCRIPCIÓN</small><p>{{ productoSeleccionado.descripcion || 'Este producto no tiene descripción registrada.' }}</p></div>
                <button class="filter-submit detail-done" type="button" (click)="cerrarDetalle()">Cerrar</button>
              </section>
            </div>
          }
        </section>
      </main>
    </div>
  `
})
export class ProductosComponent implements OnInit {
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
    texto: '', orden: 'nombre', direccion: 'asc', pagina: 0, tamano: 10
  };

  ngOnInit(): void {
    forkJoin({ categorias: this.productoService.listarCategorias(), marcas: this.productoService.listarMarcas() })
      .subscribe({
        next: catalogos => { this.categorias = catalogos.categorias; this.marcas = catalogos.marcas; },
        error: () => { this.catalogosError = 'No fue posible cargar categorías y marcas. Los filtros de catálogo estarán temporalmente vacíos.'; }
      });
    this.cargarProductos();
  }

  get totalPaginas(): number { return Math.max(1, Math.ceil(this.totalElementos / this.filtros.tamano)); }
  get desde(): number { return this.totalElementos === 0 ? 0 : this.filtros.pagina * this.filtros.tamano + 1; }
  get hasta(): number { return Math.min((this.filtros.pagina + 1) * this.filtros.tamano, this.totalElementos); }
  get initials(): string { return (this.auth.session()?.nombre ?? 'U').split(' ').slice(0, 2).map(part => part[0]).join('').toUpperCase(); }

  cargarProductos(): void {
    if (this.filtros.precioMinimo !== undefined && this.filtros.precioMaximo !== undefined && this.filtros.precioMinimo > this.filtros.precioMaximo) {
      this.error = 'El precio mínimo no puede ser mayor que el precio máximo.';
      this.productos = [];
      this.totalElementos = 0;
      return;
    }
    this.cargando = true;
    this.error = '';
    this.productoService.buscar(this.filtros).subscribe({
      next: pagina => { this.productos = pagina.contenido; this.totalElementos = pagina.totalElementos; this.cargando = false; },
      error: err => { this.error = err?.error?.mensaje ?? err?.error?.message ?? 'Verifica que el backend esté disponible y que tu sesión siga activa.'; this.cargando = false; }
    });
  }

  aplicarFiltros(): void { this.filtros.pagina = 0; this.cargarProductos(); }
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
  cambiarPagina(delta: number): void { this.filtros.pagina += delta; this.cargarProductos(); }
  cambiarDireccion(): void { this.filtros.direccion = this.filtros.direccion === 'asc' ? 'desc' : 'asc'; this.aplicarFiltros(); }
  verDetalle(producto: Producto): void { this.productoSeleccionado = producto; }
  cerrarDetalle(): void { this.productoSeleccionado = null; }
  logout(): void { this.auth.logout(); location.assign('/login'); }
}
