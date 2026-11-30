package com.aplicaciones_web.red_social_proyecto_final.dto.api;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Datos que envía la opción Editar de una reseña propia a PATCH /api/resenas/{id}.
 * Los dos campos son opcionales porque PATCH solo cambia lo que se envía, pero debe venir al menos uno.
 */
@Data
public class EditarResenaRequest {

    @Min(value = 1, message = "La calificación mínima es 1")
    @Max(value = 5, message = "La calificación máxima es 5")
    private Integer calificacion;

    @Size(max = 1000, message = "El comentario no puede pasar de 1000 caracteres")
    @Pattern(regexp = ".*\\S.*", message = "El comentario no puede estar vacío")
    private String texto;

    @AssertTrue(message = "Envía la calificación, el comentario o ambos")
    private boolean isAlgunCampo() {
        return calificacion != null || texto != null;
    }
}