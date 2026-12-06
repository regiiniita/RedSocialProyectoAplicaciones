package com.aplicaciones_web.red_social_proyecto_final.dto.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ReportarResenaRequest {

    @NotBlank(message = "Selecciona el motivo del reporte")
    @Size(max = 100, message = "El motivo no puede pasar de 100 caracteres")
    @Pattern(regexp = "Spam|Contenido ofensivo|Información falsa",
            message = "El motivo debe ser Spam, Contenido ofensivo o Información falsa")
    private String motivo;

    @Size(max = 500, message = "Los detalles no pueden pasar de 500 caracteres")
    private String comentario;

}
