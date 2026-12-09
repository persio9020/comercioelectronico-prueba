export interface Producto {
  id: number;
  sku: string;
  nombre: string;
  descripcion: string | null;
  precioVenta: number;
  categoriaId: number;
  categoria: string;
  marcaId: number;
  marca: string;
  estado: string;
  fechaCreacion: string;
  fechaActualizacion: string | null;
}

export interface ProductoPagina {
  contenido: Producto[];
  pagina: number;
  tamano: number;
  totalElementos: number;
}

export interface Categoria {
  id: number;
  nombre: string;
  descripcion: string | null;
  estadoId: number | null;
  estadoCodigo: string | null;
  estadoNombre: string | null;
}

export interface Marca {
  id: number;
  nombre: string;
  descripcion: string | null;
  activa: boolean;
}

export interface FiltroProducto {
  texto?: string;
  categoriaId?: number;
  marcaId?: number;
  precioMinimo?: number;
  precioMaximo?: number;
  orden: 'nombre' | 'sku' | 'precio' | 'fecha';
  direccion: 'asc' | 'desc';
  pagina: number;
  tamano: number;
}


/** Datos que el frontend envía al backend para crear o actualizar un producto. */
export interface ProductoSolicitud {
  sku: string;
  nombre: string;
  descripcion: string | null;
  precioVenta: number;
  categoriaId: number;
  marcaId: number;
}
