package co.com.comercioelectronico.aplicacion.comun.puerto.salida;

public interface AuditoriaPort {
    void registrar(Long usuarioActorId, String accion, String entidad,
                   Long registroId, String detalle);
}
