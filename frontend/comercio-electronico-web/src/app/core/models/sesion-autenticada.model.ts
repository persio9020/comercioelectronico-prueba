export interface SesionAutenticada {
  usuarioId: number;
  nombre: string;
  correoElectronico: string;
  roles: string[];
  token: string;
  expiraEnSegundos: number;
}

export interface LoginRequest {
  correoElectronico: string;
  contrasena: string;
}
