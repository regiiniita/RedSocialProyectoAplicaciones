package com.aplicaciones_web.red_social_proyecto_final.config;

import com.aplicaciones_web.red_social_proyecto_final.model.Categoria;
import com.aplicaciones_web.red_social_proyecto_final.model.Lugar;
import com.aplicaciones_web.red_social_proyecto_final.repository.CategoriaRepository;
import com.aplicaciones_web.red_social_proyecto_final.repository.LugarRepository;
import com.aplicaciones_web.red_social_proyecto_final.services.CloudinaryService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Component
@Order(2)
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.datos-prueba.habilitados", havingValue = "true")
public class LugaresDePrueba implements ApplicationRunner{

    private static final Logger log = LoggerFactory.getLogger(LugaresDePrueba.class);

    private record Demo(String nombre, String categoria, String direccion, String descripcion,
                        String horario, String telefono, Integer precioMinimo, Integer precioMaximo,
                        String archivo) {
    }

    private static final List<Demo> LUGARES = List.of(
            new Demo("AOME", "Cafetería",
                    "C. Veracruz 1050, Norte, Cajeme, 85840 Cdad. Obregón, Son.",
                    "Un lugar elegante y acogedor, ideal para disfrutar de diferentes opciones gastronómicas. Café de especialidad, repostería y desayunos todo el día.",
                    "Lun-Dom 8:00-22:00", "644 555 0101", 60, 200, "aome.jpg"),
            new Demo("Museo Sonora", "Museo",
                    "Av. Sonora 120, Centro, 85000 Cdad. Obregón, Son.",
                    "Recorrido por la historia y el arte de la región, con salas de exposiciones temporales y talleres para toda la familia.",
                    "Mar-Dom 9:00-18:00", "644 555 0102", 0, 80, "museo-sonora.jpg"),
            new Demo("Los Pioneros", "Parque",
                    "Blvd. Ramón Corral y Calle Náinari, Centro, 85000 Cdad. Obregón, Son.",
                    "Parque con áreas verdes, andadores y juegos infantiles. Perfecto para caminar, hacer ejercicio o pasar la tarde en familia.",
                    "Lun-Dom 6:00-21:00", null, null, null, "los-pioneros.jpg"),
            new Demo("La Cantera", "Restaurante",
                    "Calle Hidalgo 340, Centro, 85000 Cdad. Obregón, Son.",
                    "Cocina sonorense con carne asada, machaca y tortillas de harina hechas al momento. Terraza con música en vivo los fines de semana.",
                    "Mar-Dom 13:00-23:00", "644 555 0104", 150, 350, "la-cantera.jpg"),
            new Demo("El Faro", "Bar",
                    "Calle Guerrero 215, Centro, 85000 Cdad. Obregón, Son.",
                    "Bar con coctelería de autor, cervezas artesanales y botanas para compartir. Ambiente tranquilo para platicar.",
                    "Mié-Sáb 18:00-02:00", "644 555 0105", 80, 220, "el-faro.jpg"));

    private final LugarRepository lugares;
    private final CategoriaRepository categorias;
    private final CloudinaryService cloudinary;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        var faltantes = LUGARES.stream()
                // Se compara solo por nombre: si ya existe AOME aunque con otra dirección no se duplica
                .filter(d -> !lugares.existsByNombreIgnoreCase(d.nombre()))
                .toList();
        if (faltantes.isEmpty()) return;

        if (!cloudinary.estaConfigurado()) {
            log.warn("Lugares de prueba omitidos: Cloudinary no está configurado "
                    + "(CLOUDINARY_CLOUD_NAME, CLOUDINARY_API_KEY y CLOUDINARY_API_SECRET).");
            return;
        }
        for (Demo d : faltantes) {
            try {
                crear(d);
            } catch (IOException | RuntimeException ex) {
                log.warn("No se pudo crear el lugar de prueba {}: {}", d.nombre(), ex.getMessage());
            }
        }
    }

    private void crear(Demo d) throws IOException {
        Categoria categoria = categorias.findByNombreIgnoreCase(d.categoria()).orElseGet(() -> {
            Categoria nueva = new Categoria();
            nueva.setNombre(d.categoria());
            nueva.setDescripcion("Lugares de la categoría " + d.categoria().toLowerCase() + ".");
            return categorias.save(nueva);
        });

        byte[] bytes;
        try (InputStream in = new ClassPathResource("dummy/lugares/" + d.archivo()).getInputStream()) {
            bytes = in.readAllBytes();
        }
        var subida = cloudinary.subir(bytes, "lugares-demo", d.archivo().replaceFirst("\\.[^.]+$", ""));

        Lugar lugar = new Lugar();
        lugar.setNombre(d.nombre());
        lugar.setCategoria(categoria);
        lugar.setDireccion(d.direccion());
        lugar.setDescripcion(d.descripcion());
        lugar.setHorario(d.horario());
        lugar.setTelefono(d.telefono());
        lugar.setPrecioMinimo(d.precioMinimo());
        lugar.setPrecioMaximo(d.precioMaximo());
        lugar.setImagen(subida.url());
        lugar.setImagenPublicId(subida.publicId());
        lugares.save(lugar);

        categoria.setTotalLugares((int) lugares.countByCategoria(categoria));
        categorias.save(categoria);
        log.info("Lugar de prueba creado: {}", d.nombre());
    }

}
