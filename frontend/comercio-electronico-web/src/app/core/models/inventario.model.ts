export type TipoMovimientoInventario =
  | 'ENTRADA'
  | 'SALIDA'
  | 'AJUSTE_POSITIVO'
  | 'AJUSTE_NEGATIVO';

export interface Inventario {
  productoId: number;
  stockActual: number;
  stockReservado: number;
  stockDisponible: number;
  fechaActualizacion: string | null;
}

export interface AjusteInventarioSolicitud {
  tipoMovimiento: TipoMovimientoInventario;
  cantidad: number;
  motivo: string | null;
}

export interface MovimientoInventario {
  id: number;
  productoId: number;
  usuarioResponsableId: number | null;
  tipoMovimiento: string;
  cantidad: number;
  stockFisicoAnterior: number;
  stockFisicoPosterior: number;
  stockReservadoAnterior: number;
  stockReservadoPosterior: number;
  motivo: string | null;
  fechaMovimiento: string;
}
