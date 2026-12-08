package co.com.comercioelectronico.aplicacion.autenticacion.puerto.entrada;

import co.com.comercioelectronico.aplicacion.autenticacion.modelo.CredencialesAcceso;
import co.com.comercioelectronico.aplicacion.autenticacion.modelo.SesionAutenticada;

public interface AutenticarUsuarioUseCase {
    SesionAutenticada ejecutar(CredencialesAcceso credenciales);
}
