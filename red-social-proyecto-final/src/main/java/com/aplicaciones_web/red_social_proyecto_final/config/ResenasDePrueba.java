package com.aplicaciones_web.red_social_proyecto_final.config;

import Dominio.EstadoResenia;
import com.aplicaciones_web.red_social_proyecto_final.model.CuentaUsuario;
import com.aplicaciones_web.red_social_proyecto_final.model.Lugar;
import com.aplicaciones_web.red_social_proyecto_final.model.Resena;
import com.aplicaciones_web.red_social_proyecto_final.repository.LugarRepository;
import com.aplicaciones_web.red_social_proyecto_final.repository.ResenaRepository;
import com.aplicaciones_web.red_social_proyecto_final.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Siembra reseñas de ejemplo para que la página de detalle del lugar y el feed no aparezcan vacíos.
 * Corre después de DatosIniciales (usuarios) y LugaresDePrueba (lugares), y es idempotente:
 * una persona solo tiene una reseña por lugar, igual que en la regla de negocio.
 */
@Component
@Order(3)
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.datos-prueba.habilitados", havingValue = "true")
public class ResenasDePrueba implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ResenasDePrueba.class);

    private record Demo(String lugar, String username, int calificacion, String texto, int diasAtras) {
    }

    private static final List<Demo> RESENAS = List.of(
            new Demo("AOME", "regiiniita", 5,
                    "Un lugar elegante e impresionante, ideal para disfrutar de diferentes opciones gastronómicas. El espacio es sofisticado y cuenta con una decoración impecable.", 12),
            new Demo("AOME", "Yisus0714", 4,
                    "El café de especialidad está muy bueno y el ambiente es tranquilo. Los precios son algo elevados, pero vale la pena.", 7),
            new Demo("Museo Sonora", "regiiniita", 5,
                    "Las salas están muy bien cuidadas y el taller para niños fue lo mejor. Muy recomendable para ir en familia.", 20),
            new Demo("Museo Sonora", "Yisus0714", 4,
                    "Buena exposición temporal; las visitas guiadas ayudan mucho a entender el contexto.", 3),
            new Demo("Los Pioneros", "regiiniita", 4,
                    "Muy buen parque para caminar por la tarde. Faltan algunas bancas, pero las áreas verdes están limpias.", 15),
            new Demo("La Cantera", "Yisus0714", 5,
                    "La machaca con tortillas de harina recién hechas es de lo mejor que he probado. La terraza con música en vivo es un plus.", 9),
            new Demo("El Faro", "regiiniita", 3,
                    "Buena coctelería y ambiente para platicar, aunque el servicio fue lento el sábado.", 5));

    private final LugarRepository lugares;
    private final UsuarioRepository usuarios;
    private final ResenaRepository resenas;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        int creadas = 0;
        for (Demo d : RESENAS) {
            Lugar lugar = lugares.findAll().stream()
                    .filter(l -> l.getNombre().equalsIgnoreCase(d.lugar()))
                    .findFirst().orElse(null);
            CuentaUsuario autor = usuarios.findByUsernameIgnoreCase(d.username()).orElse(null);
            if (lugar == null || autor == null || !autor.isActivo()) continue;
            boolean yaExiste = resenas.findByLugar(lugar).stream()
                    .anyMatch(r -> r.getAutor().getId().equals(autor.getId()));
            if (yaExiste) continue;

            Resena r = new Resena();
            r.setFecha(LocalDate.now().minusDays(d.diasAtras()));
            r.setAutor(autor);
            r.setLugar(lugar);
            r.setCalificacion(d.calificacion());
            r.setTexto(d.texto());
            r.setEstado(EstadoResenia.PUBLICADA);
            resenas.save(r);
            autor.setTotalResenas(autor.getTotalResenas() + 1);
            usuarios.save(autor);
            creadas++;
        }
        if (creadas > 0) log.info("Reseñas de prueba creadas: {}", creadas);
    }
}