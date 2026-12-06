package com.aplicaciones_web.red_social_proyecto_final.services;

import Dominio.EstadoReporte;
import Dominio.EstadoResenia;
import Dominio.Excepciones.RecursoNoEncontradoException;
import Dominio.Excepciones.ReglaNegocioException;
import com.aplicaciones_web.red_social_proyecto_final.dto.api.ReportarResenaRequest;
import com.aplicaciones_web.red_social_proyecto_final.model.ReporteResena;
import com.aplicaciones_web.red_social_proyecto_final.repository.ReporteRepository;
import com.aplicaciones_web.red_social_proyecto_final.repository.ResenaRepository;
import com.aplicaciones_web.red_social_proyecto_final.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final ReporteRepository reportes;
    private final ResenaRepository resenas;
    private final UsuarioRepository usuarios;

    /**
     * Registra un reporte pendiente y marca la reseña como reportada para que el administrador la revise.
     *
     * @throws RecursoNoEncontradoException si el usuario o la reseña no existen
     * @throws ReglaNegocioException si la reseña es del propio usuario, ya fue ocultada
     *                               o el usuario ya la tiene reportada sin resolver
     */
    @Transactional
    public void reportar(String username, long idResena, ReportarResenaRequest solicitud) {
        var reportante = usuarios.findByUsernameIgnoreCase(username.strip())
                .filter(u -> u.isActivo())
                .orElseThrow(() -> new RecursoNoEncontradoException("El usuario no existe"));
        var resena = resenas.findById(idResena)
                .orElseThrow(() -> new RecursoNoEncontradoException("La reseña no existe"));

        if (resena.getAutor().getId().equals(reportante.getId())) {
            throw new ReglaNegocioException("No puedes reportar tu propia reseña");
        }
        if (resena.getEstado() == EstadoResenia.OCULTA) {
            throw new ReglaNegocioException("Esta reseña ya fue ocultada por moderación");
        }
        boolean yaReportada = reportes.findByResenaAndEstado(resena, EstadoReporte.PENDIENTE).stream()
                .anyMatch(r -> r.getReportante().getId().equals(reportante.getId()));
        if (yaReportada) {
            throw new ReglaNegocioException("Ya reportaste esta reseña; el administrador la está revisando");
        }

        ReporteResena reporte = new ReporteResena();
        reporte.setFecha(LocalDate.now());
        reporte.setReportante(reportante);
        reporte.setResena(resena);
        reporte.setMotivo(solicitud.getMotivo().strip());
        String detalle = solicitud.getComentario() == null ? "" : solicitud.getComentario().strip();
        reporte.setComentario(detalle.isEmpty() ? null : detalle);
        reporte.setEstado(EstadoReporte.PENDIENTE);
        reportes.save(reporte);

        if (resena.getEstado() == EstadoResenia.PUBLICADA) {
            resena.setEstado(EstadoResenia.REPORTADA);
            resenas.save(resena);
        }
    }

}
