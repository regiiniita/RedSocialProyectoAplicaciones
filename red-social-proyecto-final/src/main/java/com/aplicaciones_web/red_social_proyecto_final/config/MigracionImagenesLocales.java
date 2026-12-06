package com.aplicaciones_web.red_social_proyecto_final.config;

import com.aplicaciones_web.red_social_proyecto_final.model.Lugar;
import com.aplicaciones_web.red_social_proyecto_final.repository.LugarRepository;
import com.aplicaciones_web.red_social_proyecto_final.services.CloudinaryService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
@Order(1)
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.cloudinary.migrar-imagenes-locales", havingValue = "true", matchIfMissing = true)
public class MigracionImagenesLocales implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(MigracionImagenesLocales.class);
    private static final String PREFIJO_LOCAL = "/uploads/";

    private final LugarRepository lugares;
    private final CloudinaryService cloudinary;

    @Value("${app.uploads.dir:src/main/resources/static/uploads}")
    private String directorioUploads;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        var pendientes = lugares.findAll().stream()
                .filter(l -> l.getImagen() != null && l.getImagen().startsWith(PREFIJO_LOCAL))
                .toList();
        if (pendientes.isEmpty()) return;

        if (!cloudinary.estaConfigurado()) {
            log.warn("Hay {} lugar(es) con imagen local pero Cloudinary no está configurado; no se migraron.",
                    pendientes.size());
            return;
        }
        int migrados = 0;
        for (Lugar lugar : pendientes) {
            if (migrar(lugar)) migrados++;
        }
        log.info("Migración de imágenes a Cloudinary: {} de {} lugar(es).", migrados, pendientes.size());
    }

    private boolean migrar(Lugar lugar) {
        // /uploads/lugares/x.jpg -> <directorioUploads>/lugares/x.jpg
        Path archivo = Paths.get(directorioUploads, lugar.getImagen().substring(PREFIJO_LOCAL.length()));
        if (!Files.isRegularFile(archivo)) {
            log.warn("Lugar {} ({}): no existe el archivo {}; se deja sin migrar.",
                    lugar.getId(), lugar.getNombre(), archivo);
            return false;
        }
        try {
            // Nombre fijo por lugar: si la migración se repite, reemplaza en vez de duplicar.
            var subida = cloudinary.subir(Files.readAllBytes(archivo), "lugares", "lugar-" + lugar.getId());
            lugar.setImagen(subida.url());
            lugar.setImagenPublicId(subida.publicId());
            lugares.save(lugar);
            return true;
        } catch (IOException | IllegalArgumentException ex) {
            log.warn("Lugar {} ({}): no se pudo migrar la imagen: {}", lugar.getId(), lugar.getNombre(), ex.getMessage());
            return false;
        }
    }

}
