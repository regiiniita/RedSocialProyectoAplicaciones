package Dominio.Excepciones;

/**
 * Excepción lanzada cuando el usuario autenticado intenta modificar un recurso que no le pertenece.
 */
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}