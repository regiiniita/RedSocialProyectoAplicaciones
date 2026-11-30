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

@RestController
@RequestMapping("/api/resenas")
public class ResenaRestController {

    @Autowired
    private ResenaService resenaService;

    /**
     * El feed Tu comunidad consulta GET /api/resenas?seguidoPor={username} para mostrar las reseñas
     * de los usuarios que sigue la persona. La pestaña Reseñas de Mi Perfil y de Perfil público
     * consulta GET /api/resenas?autor={username}. Se usa GET porque solo se consultan datos.
     * Es pública: no necesita token. No incluye las reseñas ocultas por moderación.
     */
    @GetMapping
    public List<ResenaResponse> listar(@Valid @ModelAttribute FiltroResenas filtro) {
        return resenaService.consultarPublicas(filtro.getAutor(), filtro.getSeguidoPor());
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
}