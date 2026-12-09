export interface Usuario {
  id: number;
  nombre: string;
  apellido: string;
  correoElectronico: string;
  codigoEstado: string;
  roles: string[];
  fechaCreacion: string;
}
export interface PaginaUsuarios {
  contenido: Usuario[];
  pagina: number;
  tamano: number;
  totalElementos: number;
}
export interface RegistroUsuarioSolicitud {
  nombre: string;
  apellido: string;
  correoElectronico: string;
  contrasena: string;
}
export interface ActualizacionUsuarioSolicitud {
  nombre: string;
  apellido: string;
  correoElectronico: string;
}
