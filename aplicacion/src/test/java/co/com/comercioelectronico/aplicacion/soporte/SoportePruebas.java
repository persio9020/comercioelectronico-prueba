package co.com.comercioelectronico.aplicacion.soporte;

import co.com.comercioelectronico.aplicacion.comun.modelo.Pagina;
import co.com.comercioelectronico.aplicacion.comun.puerto.salida.AuditoriaPort;
import co.com.comercioelectronico.aplicacion.usuario.modelo.FiltroUsuarios;
import co.com.comercioelectronico.aplicacion.usuario.puerto.salida.*;
import co.com.comercioelectronico.aplicacion.autenticacion.puerto.salida.TokenPort;
import co.com.comercioelectronico.dominio.modelo.*;
import java.util.*;

public final class SoportePruebas {
    private SoportePruebas() {}

    public static final class UsuariosMemoria implements UsuarioRepositorioPort {
        public final Map<Long, Usuario> datos = new LinkedHashMap<>();
        public boolean correoExisteForzado;
        private long secuencia = 100L;

        @Override public boolean existePorCorreo(String correo) {
            return correoExisteForzado || datos.values().stream()
                    .anyMatch(u -> u.getCorreoElectronico() != null
                            && u.getCorreoElectronico().equalsIgnoreCase(correo));
        }
        @Override public Optional<Usuario> buscarPorId(Long id) {
            return Optional.ofNullable(datos.get(id));
        }
        @Override public Optional<Usuario> buscarPorCorreo(String correo) {
            return datos.values().stream()
                    .filter(u -> u.getCorreoElectronico() != null
                            && u.getCorreoElectronico().equalsIgnoreCase(correo)).findFirst();
        }
        @Override public Usuario guardar(Usuario usuario) {
            if (usuario.getId() == null) usuario.setId(++secuencia);
            datos.put(usuario.getId(), usuario);
            return usuario;
        }
        @Override public Pagina<Usuario> listar(FiltroUsuarios filtro) {
            List<Usuario> todos = new ArrayList<>(datos.values());
            int inicio = Math.min(filtro.pagina() * filtro.tamano(), todos.size());
            int fin = Math.min(inicio + filtro.tamano(), todos.size());
            return new Pagina<>(todos.subList(inicio, fin), filtro.pagina(),
                    filtro.tamano(), todos.size());
        }
    }

    public static final class RolesMemoria implements RolRepositorioPort {
        public final Map<String, Rol> datos = new HashMap<>();
        @Override public Optional<Rol> buscarPorNombre(String nombre) {
            return Optional.ofNullable(datos.get(nombre.toUpperCase(Locale.ROOT)));
        }
        public void agregar(Rol rol) { datos.put(rol.getNombre().toUpperCase(Locale.ROOT), rol); }
    }

    public static final class EstadosMemoria implements EstadoUsuarioRepositorioPort {
        public final Map<String, EstadoUsuario> datos = new HashMap<>();
        @Override public Optional<EstadoUsuario> buscarPorCodigo(String codigo) {
            return Optional.ofNullable(datos.get(codigo.toUpperCase(Locale.ROOT)));
        }
        public void agregar(EstadoUsuario estado) {
            datos.put(estado.getCodigo().toUpperCase(Locale.ROOT), estado);
        }
    }

    public static final class CodificadorFalso implements CodificadorContrasenaPort {
        public String ultimaContrasena;
        @Override public String codificar(String contrasena) {
            ultimaContrasena = contrasena;
            return "HASH-" + contrasena;
        }
        @Override public boolean coincide(String contrasena, String hash) {
            return Objects.equals("HASH-" + contrasena, hash);
        }
    }

    public static final class AuditoriaFalsa implements AuditoriaPort {
        public int cantidad;
        public String ultimaAccion;
        @Override public void registrar(Long actor, String accion, String entidad,
                                        Long id, String detalle) {
            cantidad++;
            ultimaAccion = accion;
        }
    }

    public static final class TokenFalso implements TokenPort {
        public int cantidad;
        public Long ultimoUsuarioId;
        public List<String> ultimosRoles;
        @Override public TokenGenerado generar(Long id, String correo, List<String> roles) {
            cantidad++;
            ultimoUsuarioId = id;
            ultimosRoles = List.copyOf(roles);
            return new TokenGenerado("token-prueba", 3600);
        }
    }

    public static EstadoUsuario estado(String codigo) {
        return EstadoUsuario.builder().id((long) codigo.hashCode()).codigo(codigo)
                .nombre(codigo).descripcion(codigo).build();
    }
    public static Rol rol(String nombre) {
        return Rol.builder().id((long) nombre.hashCode()).nombre(nombre)
                .descripcion(nombre).build();
    }
    public static Usuario usuario(Long id, String correo, String estado,
                                   List<Rol> roles, String hash) {
        return Usuario.builder().id(id).nombre("Ana").apellido("Pérez")
                .correoElectronico(correo).contrasenaHash(hash)
                .estado(estado(estado)).roles(roles).build();
    }
}
