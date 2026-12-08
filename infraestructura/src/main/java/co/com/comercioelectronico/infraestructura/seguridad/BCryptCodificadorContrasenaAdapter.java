package co.com.comercioelectronico.infraestructura.seguridad;

import co.com.comercioelectronico.aplicacion.usuario.puerto.salida.CodificadorContrasenaPort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BCryptCodificadorContrasenaAdapter implements CodificadorContrasenaPort {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    public String codificar(String contrasena) {
        return encoder.encode(contrasena);
    }

    public boolean coincide(String contrasena, String hash) {
        return hash != null && encoder.matches(contrasena, hash);
    }
}
