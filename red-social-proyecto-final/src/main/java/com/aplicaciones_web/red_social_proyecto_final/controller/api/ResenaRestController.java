package com.aplicaciones_web.red_social_proyecto_final.controller.api;

import com.aplicaciones_web.red_social_proyecto_final.dto.api.CrearResenaRequest;
import com.aplicaciones_web.red_social_proyecto_final.dto.api.EditarResenaRequest;
import com.aplicaciones_web.red_social_proyecto_final.dto.api.FiltroResenas;
import com.aplicaciones_web.red_social_proyecto_final.dto.api.ResenaResponse;
import com.aplicaciones_web.red_social_proyecto_final.services.ResenaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.aplicaciones_web.red_social_proyecto_final.dto.api.ReportarResenaRequest;
import com.aplicaciones_web.red_social_proyecto_final.services.ReporteService;

@RestController
@RequestMapping("/api/resenas")
public class ResenaRestController {

    @Autowired
    private ResenaService resenaService;

    @Autowired
    private ReporteService reporteService;

    /**
     * El feed Tu comunidad consulta GET /api/resenas?seguidoPor={username} para mostrar las reseñas
     * de los usuarios que sigue la persona. La pestaña Reseñas de Mi Perfil y de Perfil público
     * consulta GET /api/resenas?autor={username}. Se usa GET porque solo se consultan datos.
     * Es pública: no necesita token. No incluye las reseñas ocultas por moderación.
     */
    @GetMapping
    public List<ResenaResponse> listar(@Valid @ModelAttribute FiltroResenas filtro) {
        return resenaService.consultarPublicas(filtro.getAutor(), filtro.getSeguidoPor(), filtro.getLugarId());
    }

    /**
     * El botón Publicar de Compartir reseña envía el lugar, la calificación de 1 a 5 y el comentario
     * a POST /api/resenas. Se usa POST porque se crea una reseña. El autor es el usuario del token.
     * Requiere JWT. Responde 201 con la reseña creada.
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ResenaResponse> publicar(Authentication autenticacion,
                                                   @Valid @RequestBody CrearResenaRequest solicitud) {
        ResenaResponse creada = resenaService.publicar(autenticacion.getName(), solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    /**
     * La opción Editar de una reseña propia, en la pestaña Reseñas de Mi Perfil, envía la nueva
     * calificación y/o el comentario a PATCH /api/resenas/{id}. Se usa PATCH porque solo cambia lo que se envía.
     * Requiere JWT y que la reseña sea del usuario del token: si es de otro responde 403.
     * Responde 200 con la reseña actualizada.
     */
    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResenaResponse editar(Authentication autenticacion, @PathVariable long id,
                                 @Valid @RequestBody EditarResenaRequest solicitud) {
        return resenaService.editar(autenticacion.getName(), id, solicitud);
    }

    /**
     * La opción Eliminar de una reseña propia, en la pestaña Reseñas de Mi Perfil, llama a
     * DELETE /api/resenas/{id}. Requiere JWT y que la reseña sea del usuario del token: si es de otro
     * responde 403. Responde 204 sin cuerpo.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(Authentication autenticacion, @PathVariable long id) {
        resenaService.eliminar(autenticacion.getName(), id);
        return ResponseEntity.noContent().build();
    }

    /**
     * El botón Reportar del modal Reportar reseña envía el motivo y los detalles a
     * POST /api/resenas/{id}/reportes. Se usa POST porque se crea un reporte. Requiere JWT.
     * El reporte es anónimo para la comunidad; solo lo ve el administrador. Responde 201 sin cuerpo.
     * 404 si la reseña no existe, 422 si es propia, ya está oculta o ya la reportaste.
     */
    @PostMapping(value = "/{id}/reportes", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> reportar(Authentication autenticacion, @PathVariable long id,
                                         @Valid @RequestBody ReportarResenaRequest solicitud) {
        reporteService.reportar(autenticacion.getName(), id, solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}