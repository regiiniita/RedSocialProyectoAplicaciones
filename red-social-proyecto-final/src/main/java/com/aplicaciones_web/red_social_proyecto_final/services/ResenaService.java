package com.aplicaciones_web.red_social_proyecto_final.services;

import Dominio.EstadoReporte;
import Dominio.EstadoResenia;
import com.aplicaciones_web.red_social_proyecto_final.dto.CategoriaVista;
import com.aplicaciones_web.red_social_proyecto_final.dto.LugarVista;
import com.aplicaciones_web.red_social_proyecto_final.dto.ResenaVista;
import com.aplicaciones_web.red_social_proyecto_final.dto.UsuarioVista;
import com.aplicaciones_web.red_social_proyecto_final.model.Resena;
import com.aplicaciones_web.red_social_proyecto_final.repository.ReporteRepository;
import com.aplicaciones_web.red_social_proyecto_final.repository.ResenaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import Dominio.Excepciones.AccesoDenegadoException;
import Dominio.Excepciones.RecursoNoEncontradoException;
import Dominio.Excepciones.ReglaNegocioException;
import com.aplicaciones_web.red_social_proyecto_final.dto.api.CrearResenaRequest;
import com.aplicaciones_web.red_social_proyecto_final.dto.api.EditarResenaRequest;
import com.aplicaciones_web.red_social_proyecto_final.dto.api.ResenaResponse;
import com.aplicaciones_web.red_social_proyecto_final.model.CuentaUsuario;
import com.aplicaciones_web.red_social_proyecto_final.repository.LugarRepository;
import com.aplicaciones_web.red_social_proyecto_final.repository.UsuarioRepository;
import java.time.LocalDate;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;

/**
 * Contiene las consultas y las reglas para moderar reseñas.
 */
@Service
@RequiredArgsConstructor
public class ResenaService {
    private final ResenaRepository repositorio;
    private final ReporteRepository reportes;
    private final UsuarioRepository usuarios;
    private final LugarRepository lugares;

    /**
     * Busca coincidencias en el usuario o en el lugar reseñado.
     *
     * @param busqueda texto escrito en el formulario; vacío para mostrar todas
     * @return reseñas que coinciden con la búsqueda
     */
    @Transactional(readOnly = true)
    public List<ResenaVista> consultar(String busqueda) {
        String filtro = busqueda == null ? "" : busqueda.strip();
        var resenas = filtro.isEmpty()
                ? repositorio.findAllByOrderByFechaDescIdDesc()
                : repositorio.findByAutorUsernameContainingIgnoreCaseOrLugarNombreContainingIgnoreCaseOrderByFechaDescIdDesc(
                filtro, filtro);
        return resenas.stream().map(ResenaService::aVista).toList();
    }

    /**
     * Oculta una reseña y resuelve los reportes que seguían pendientes sobre ella.
     *
     * @param id identificador de la reseña seleccionada
     * @throws IllegalArgumentException si la reseña no existe o ya está oculta
     */
    @Transactional
    public void ocultar(long id) {
        var resena = repositorio.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("La reseña no existe."));
        if (resena.getEstado() == EstadoResenia.OCULTA) {
            throw new IllegalArgumentException("La reseña ya está oculta.");
        }
        // La reseña se conserva en la base de datos; solo deja de mostrarse a la comunidad.
        resena.setEstado(EstadoResenia.OCULTA);
        repositorio.save(resena);
        reportes.findByResenaAndEstado(resena, EstadoReporte.PENDIENTE)
                .forEach(r -> r.setEstado(EstadoReporte.REVISADO));
    }

    @Transactional(readOnly = true)
    public List<ResenaResponse> consultarPublicas(String autor, String seguidoPor) {
        return consultarPublicas(autor, seguidoPor, null);
    }

    /**
     * Igual que la anterior, y además puede limitarse a las reseñas de un lugar (página de detalle).
     *
     * @param lugarId lugar del que se quieren las reseñas; null para no filtrar por lugar
     * @throws RecursoNoEncontradoException si el lugar, o alguno de los usuarios, no existe o está inactivo
     */
    @Transactional(readOnly = true)
    public List<ResenaResponse> consultarPublicas(String autor, String seguidoPor, Long lugarId) {
        Long autorId = autor == null || autor.isBlank() ? null : buscarUsuarioActivo(autor).getId();
        Long seguidorId = seguidoPor == null || seguidoPor.isBlank() ? null : buscarUsuarioActivo(seguidoPor).getId();
        if (lugarId != null && !lugares.existsById(lugarId)) {
            throw new RecursoNoEncontradoException("El lugar no existe");
        }
        return repositorio.buscarPublicas(EstadoResenia.OCULTA, autorId, seguidorId, lugarId).stream()
                .map(ResenaService::aRespuesta)
                .toList();
    }

    /**
     * Publica una reseña a nombre del usuario autenticado. Queda visible desde el primer momento
     * y se suma al contador de reseñas de su autor.
     *
     * @throws RecursoNoEncontradoException si el usuario o el lugar no existen
     * @throws ReglaNegocioException si el usuario ya tiene una reseña en ese lugar
     */
    @Transactional
    public ResenaResponse publicar(String username, CrearResenaRequest solicitud) {
        CuentaUsuario autor = buscarUsuarioActivo(username);
        var lugar = lugares.findById(solicitud.getLugarId())
                .orElseThrow(() -> new RecursoNoEncontradoException("El lugar no existe"));
        // Regla: solo una reseña por persona en cada lugar (editarla sí está permitido).
        if (repositorio.existsByAutorAndLugar(autor, lugar)) {
            throw new ReglaNegocioException("Ya dejaste una reseña en este lugar; edítala");
        }

        Resena resena = new Resena();
        resena.setFecha(LocalDate.now());
        resena.setAutor(autor);
        resena.setLugar(lugar);
        resena.setCalificacion(solicitud.getCalificacion());
        resena.setTexto(solicitud.getTexto().strip());
        resena.setEstado(EstadoResenia.PUBLICADA);
        Resena guardada;
        try {
            guardada = repositorio.save(resena);
        } catch (DataIntegrityViolationException ex) {
            // Respaldo: si dos peticiones llegan a la vez, la restricción única lo detiene.
            throw new ReglaNegocioException("Ya dejaste una reseña en este lugar; edítala");
        }

        autor.setTotalResenas(autor.getTotalResenas() + 1);
        usuarios.save(autor);
        return aRespuesta(guardada);
    }

    /**
     * Cambia la calificación y/o el comentario de una reseña del usuario autenticado.
     * Solo se modifican los campos que se envían.
     *
     * @throws RecursoNoEncontradoException si la reseña no existe
     * @throws AccesoDenegadoException si la reseña es de otro usuario
     * @throws ReglaNegocioException si la reseña fue ocultada por moderación
     */
    @Transactional
    public ResenaResponse editar(String username, long id, EditarResenaRequest solicitud) {
        Resena resena = buscarPropia(username, id);
        // Editarla no debe servir para volver a publicar algo que el administrador ocultó.
        if (resena.getEstado() == EstadoResenia.OCULTA) {
            throw new ReglaNegocioException("La reseña fue ocultada por moderación y no se puede editar");
        }
        if (solicitud.getCalificacion() != null) {
            resena.setCalificacion(solicitud.getCalificacion());
        }
        if (solicitud.getTexto() != null) {
            resena.setTexto(solicitud.getTexto().strip());
        }
        return aRespuesta(repositorio.save(resena));
    }

    /**
     * Borra una reseña del usuario autenticado junto con sus reportes y la descuenta del contador del autor.
     *
     * @throws RecursoNoEncontradoException si la reseña no existe
     * @throws AccesoDenegadoException si la reseña es de otro usuario
     */
    @Transactional
    public void eliminar(String username, long id) {
        Resena resena = buscarPropia(username, id);
        CuentaUsuario autor = resena.getAutor();
        // Primero los reportes, porque apuntan a la reseña (llave foránea).
        reportes.eliminarPorResena(resena);
        repositorio.deleteById(resena.getId());
        autor.setTotalResenas(Math.max(0, autor.getTotalResenas() - 1));
        usuarios.save(autor);
    }

    /** Busca la reseña y comprueba que su autor sea el usuario del token. */
    private Resena buscarPropia(String username, long id) {
        Resena resena = repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La reseña no existe"));
        if (!resena.getAutor().getUsername().equalsIgnoreCase(username)) {
            throw new AccesoDenegadoException("Solo el autor puede modificar o eliminar esta reseña");
        }
        return resena;
    }

    private CuentaUsuario buscarUsuarioActivo(String username) {
        return usuarios.findByUsernameIgnoreCase(username.strip())
                .filter(CuentaUsuario::isActivo)
                .orElseThrow(() -> new RecursoNoEncontradoException("El usuario no existe"));
    }

    /** Convierte la entidad en el JSON que consumen el feed y los perfiles. */
    private static ResenaResponse aRespuesta(Resena r) {
        var autor = new ResenaResponse.AutorResumen(r.getAutor().getUsername(), r.getAutor().getNombre(),r.getAutor().getFotoPerfil());
        var l = r.getLugar();
        var lugar = new ResenaResponse.LugarResumen(l.getId(), l.getNombre(), l.getCategoria().getNombre(),
                l.getDireccion(), l.getImagen());
        return new ResenaResponse(r.getId(), r.getFecha(), r.getCalificacion(), r.getTexto(), r.getImagen(),
                autor, lugar);
    }

    /** Convierte la entidad en los datos que necesitan las plantillas. */
    static ResenaVista aVista(Resena r) {
        var autor = r.getAutor();
        var usuario = new UsuarioVista(autor.getId(), autor.getNombre(), autor.getUsername(), autor.getEmail(),
                autor.getTotalResenas(), autor.isActivo() ? "Activo" : "Inactivo", autor.esAdministrador(),autor.getFotoPerfil());
        var l = r.getLugar();
        var c = l.getCategoria();
        var categoria = new CategoriaVista(c.getId(), c.getNombre(), c.getDescripcion(), c.getTotalLugares());
        var lugar = new LugarVista(l.getId(), l.getNombre(), categoria, l.getDireccion(), 0, 0,
                l.getDescripcion() == null ? "" : l.getDescripcion());
        return new ResenaVista(r.getId(), r.getFecha(), usuario, lugar, r.getCalificacion(),
                etiqueta(r.getEstado()), r.getTexto(), r.getImagen());
    }

    private static String etiqueta(EstadoResenia estado) {
        return switch (estado) {
            case PUBLICADA -> "Publicado";
            case REPORTADA -> "Reportado";
            case OCULTA -> "Oculto";
        };
    }
}