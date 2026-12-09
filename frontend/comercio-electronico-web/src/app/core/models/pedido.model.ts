export interface LineaPedidoSolicitud {
  productoId: number;
  cantidad: number;
}

export interface CrearPedidoSolicitud {
  destinatario: string;
  telefono: string;
  direccion: string;
  complemento: string;
  ciudad: string;
  departamento: string;
  codigoPostal: string;
  pais: string;
  productos: LineaPedidoSolicitud[];
}

export interface DetallePedido {
  id: number;
  productoId: number;
  sku: string;
  nombre: string;
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
  total: number;
}

export interface Pedido {
  id: number;
  numero: string;
  estado: string;
  clienteId: number;
  destinatario: string;
  direccion: string;
  ciudad: string;
  departamento: string;
  subtotal: number;
  descuentoTotal: number;
  total: number;
  fechaCreacion: string;
  fechaActualizacion: string;
  detalles: DetallePedido[];
}

export interface ProductoSeleccion {
  id: number;
  sku: string;
  nombre: string;
  precioVenta: number;
  estado: string;
}
