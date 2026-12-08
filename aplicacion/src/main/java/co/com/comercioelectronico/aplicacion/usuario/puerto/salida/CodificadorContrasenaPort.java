package co.com.comercioelectronico.aplicacion.usuario.puerto.salida;

public interface CodificadorContrasenaPort {
    String codificar(String contrasena);
    boolean coincide(String contrasena, String hash);
}
