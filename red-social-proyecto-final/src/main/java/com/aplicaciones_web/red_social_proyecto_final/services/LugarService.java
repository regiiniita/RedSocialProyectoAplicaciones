package com.aplicaciones_web.red_social_proyecto_final.services;


import Dominio.EstadoResenia;
import com.aplicaciones_web.red_social_proyecto_final.dto.CategoriaVista;
import com.aplicaciones_web.red_social_proyecto_final.dto.LugarVista;
import com.aplicaciones_web.red_social_proyecto_final.model.Categoria;
import com.aplicaciones_web.red_social_proyecto_final.model.Lugar;
import com.aplicaciones_web.red_social_proyecto_final.model.Resena;
import com.aplicaciones_web.red_social_proyecto_final.repository.CategoriaRepository;
import com.aplicaciones_web.red_social_proyecto_final.repository.LugarRepository;
import com.aplicaciones_web.red_social_proyecto_final.repository.ReporteRepository;
import com.aplicaciones_web.red_social_proyecto_final.repository.ResenaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import Dominio.Excepciones.RecursoNoEncontradoException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Contiene las consultas y las reglas para administrar lugares.
 */
@Service
@RequiredArgsConstructor
public class LugarService {

    private static final String RUTA_LOCAL = "/uploads/lugares/";
    private static final String SUBCARPETA_CLOUDINARY = "lugares";

    private final LugarRepository repositorio;
    private final CategoriaRepository categorias;
    private final ResenaRepository resenas;
    private final ReporteRepository reportes;
    private final CloudinaryService cloudinary;

    // Solo para borrar imágenes antiguas que todavía viven en la carpeta local (antes de migrarlas a Cloudinary).
    @Value("${app.uploads.dir:src/main/resources/static/uploads}")
    private String directorioUploads;

    /**
     * Busca coincidencias en el nombre, la dirección o el ID de los lugares.
     * @param busqueda texto escrito en el formulario; vacío para mostrar todos
     * @return lugares que coinciden, con su número de reseñas y su promedio
     */
    @Transactional(readOnly = true)
    public List<LugarVista> consultar(String busqueda) {
        String filtro = busqueda == null ? "" : busqueda.strip();
        // Permite escribir el ID como aparece en la tabla (#1284).
        if (filtro.startsWith("#")) filtro = filtro.substring(1).strip();
        var lugares = filtro.isEmpty() ? repositorio.findAllByOrderByIdDesc() : repositorio.buscar(filtro);
        Map<Long, ResenaRepository.ResumenLugar> resumen = resenas.resumenPorLugar(EstadoResenia.OCULTA).stream()
                .collect(Collectors.toMap(ResenaRepository.ResumenLugar::getLugarId, Function.identity()));
        return lugares.stream().map(l -> aVista(l, resumen.get(l.getId()))).toList();
    }

    /** Aplica los filtros y el orden de la pantalla de catálogo. */
    @Transactional(readOnly = true)
    public List<LugarVista> consultarCatalogo(
            String query, String categoria, String orden) {

        List<LugarVista> resultados = new ArrayList<>();

        for (LugarVista lugar : consultar(query)) {
            if (categoria == null || categoria.isBlank()
                    || lugar.getCategoria().getNombre().equalsIgnoreCase(categoria)) {
                resultados.add(lugar);
            }
        }

        boolean ordenarPorPromedio = "mejor_valorado".equals(orden);

        // Compara lugares vecinos y coloca primero el mayor valor.
        if (ordenarPorPromedio || "mas_resenados".equals(orden)) {
            for (int i = 0; i < resultados.size() - 1; i++) {
                for (int j = 0; j < resultados.size() - 1 - i; j++) {
                    LugarVista primero = resultados.get(j);
                    LugarVista segundo = resultados.get(j + 1);

                    boolean intercambiar;

                    if (ordenarPorPromedio) {
                        intercambiar = primero.getPromedio() < segundo.getPromedio();
                    } else {
                        intercambiar = primero.getTotalResenas() < segundo.getTotalResenas();
                    }

                    if (intercambiar) {
                        resultados.set(j, segundo);
                        resultados.set(j + 1, primero);
                    }
                }
            }
        }

        return resultados;
    }

    /** Datos de un lugar para la página de detalle. */
    @Transactional(readOnly = true)
    public LugarVista detalle(long id) {
        var lugar = repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El lugar no existe"));
        return aVista(lugar, resenas.resumenDeLugar(id, EstadoResenia.OCULTA).orElse(null));
    }

    /**
     * Registra un lugar nuevo después de validar sus datos y subir la imagen a Cloudinary.
     * @throws IllegalArgumentException si algún dato no es válido o el lugar ya existe
     */
    @Transactional
    public void guardar(String nombre, Long idCategoria, String direccion, String descripcion,
                        String horario, String telefono, Integer precioMinimo, Integer precioMaximo,
                        MultipartFile imagen) {
        String n = validarNombre(nombre);
        String dir = validarDireccion(direccion);
        String desc = validarDescripcion(descripcion);
        String hor = validarHorario(horario);
        String tel = validarTelefono(telefono);
        validarPrecios(precioMinimo, precioMaximo);
        Categoria categoria = buscarCategoria(idCategoria);
        if (repositorio.existsByNombreIgnoreCaseAndDireccionIgnoreCase(n, dir)) {
            throw new IllegalArgumentException("Ya existe un lugar con ese nombre y esa dirección.");
        }
        var subida = cloudinary.subir(imagen, SUBCARPETA_CLOUDINARY);
        try {
            Lugar lugar = new Lugar();
            lugar.setNombre(n);
            lugar.setCategoria(categoria);
            lugar.setDireccion(dir);
            lugar.setDescripcion(desc);
            lugar.setHorario(hor);
            lugar.setTelefono(tel);
            lugar.setPrecioMinimo(precioMinimo);
            lugar.setPrecioMaximo(precioMaximo);
            lugar.setImagen(subida.url());
            lugar.setImagenPublicId(subida.publicId());
            repositorio.save(lugar);
            actualizarTotal(categoria);
        } catch (RuntimeException ex) {
            cloudinary.borrar(subida.publicId());
            throw ex;
        }
    }

    /**
     * Modifica los datos de un lugar. Si llega una imagen nueva reemplaza a la anterior;
     * si no llega, la imagen se conserva.
     * @throws IllegalArgumentException si el lugar o la categoría no existen o los datos no son válidos
     */
    @Transactional
    public void actualizar(long id, String nombre, Long idCategoria, String direccion, String descripcion,
                           String horario, String telefono, Integer precioMinimo, Integer precioMaximo,
                           MultipartFile imagenNueva) {
        var lugar = repositorio.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El lugar no existe."));
        String n = validarNombre(nombre);
        String dir = validarDireccion(direccion);
        String desc = validarDescripcion(descripcion);
        String hor = validarHorario(horario);
        String tel = validarTelefono(telefono);
        validarPrecios(precioMinimo, precioMaximo);
        Categoria nueva = buscarCategoria(idCategoria);
        // Se excluye el propio lugar para permitir guardar sin cambiar nombre ni dirección.
        if (repositorio.existsByNombreIgnoreCaseAndDireccionIgnoreCaseAndIdNot(n, dir, id)) {
            throw new IllegalArgumentException("Ya existe otro lugar con ese nombre y esa dirección.");
        }
        Categoria anterior = lugar.getCategoria();
        String publicIdAnterior = lugar.getImagenPublicId();
        String rutaAnterior = lugar.getImagen();

        boolean cambiaImagen = imagenNueva != null && !imagenNueva.isEmpty();
        CloudinaryService.ImagenSubida subida = cambiaImagen ? cloudinary.subir(imagenNueva, SUBCARPETA_CLOUDINARY) : null;
        try {
            lugar.setNombre(n);
            lugar.setDireccion(dir);
            lugar.setDescripcion(desc);
            lugar.setHorario(hor);
            lugar.setTelefono(tel);
            lugar.setPrecioMinimo(precioMinimo);
            lugar.setPrecioMaximo(precioMaximo);
            lugar.setCategoria(nueva);
            if (subida != null) {
                lugar.setImagen(subida.url());
                lugar.setImagenPublicId(subida.publicId());
            }
            repositorio.save(lugar);
            if (!anterior.getId().equals(nueva.getId())) {
                actualizarTotal(anterior);
                actualizarTotal(nueva);
            }
        } catch (RuntimeException ex) {
            if (subida != null) cloudinary.borrar(subida.publicId());
            throw ex;
        }
        // La imagen anterior se borra hasta que lo nuevo quedó guardado.
        if (subida != null) {
            cloudinary.borrar(publicIdAnterior);
            borrarImagenLocal(rutaAnterior);
        }
    }

    /**
     * Elimina un lugar junto con sus reseñas, los reportes de esas reseñas y su imagen.
     * @throws IllegalArgumentException si el lugar no existe
     */
    @Transactional
    public void eliminar(long id) {
        var lugar = repositorio.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El lugar no existe."));
        Long idCategoria = lugar.getCategoria().getId();
        String publicId = lugar.getImagenPublicId();
        String rutaLocal = lugar.getImagen();

        // Cada autor pierde una reseña en su contador.
        for (Resena r : resenas.findByLugar(lugar)) {
            var autor = r.getAutor();
            autor.setTotalResenas(Math.max(0, autor.getTotalResenas() - 1));
        }
        // Orden obligatorio: reportes, luego reseñas y al final el lugar (llaves foráneas).
        reportes.eliminarPorLugar(lugar);
        resenas.eliminarPorLugar(lugar);
        repositorio.deleteById(id);

        categorias.findById(idCategoria).ifPresent(this::actualizarTotal);
        cloudinary.borrar(publicId);
        borrarImagenLocal(rutaLocal);
    }

    // El total de la categoría se calcula con una consulta para que siempre coincida con la realidad.
    private void actualizarTotal(Categoria categoria) {
        categoria.setTotalLugares((int) repositorio.countByCategoria(categoria));
        categorias.save(categoria);
    }

    private Categoria buscarCategoria(Long id) {
        if (id == null) throw new IllegalArgumentException("Selecciona una categoría.");
        return categorias.findById(id).orElseThrow(() -> new IllegalArgumentException("La categoría no existe."));
    }

    private static String validarNombre(String nombre) {
        String n = nombre == null ? "" : nombre.strip();
        if (n.isEmpty()) throw new IllegalArgumentException("El nombre es obligatorio.");
        if (n.length() > 150) throw new IllegalArgumentException("El nombre no puede pasar de 150 caracteres.");
        return n;
    }

    private static String validarDireccion(String direccion) {
        String d = direccion == null ? "" : direccion.strip();
        if (d.isEmpty()) throw new IllegalArgumentException("La dirección es obligatoria.");
        if (d.length() > 255) throw new IllegalArgumentException("La dirección no puede pasar de 255 caracteres.");
        return d;
    }

    // La descripción es opcional.
    private static String validarDescripcion(String descripcion) {
        String d = descripcion == null ? "" : descripcion.strip();
        if (d.length() > 500) throw new IllegalArgumentException("La descripción no puede pasar de 500 caracteres.");
        return d;
    }

    // El horario es opcional; vacío se guarda como null.
    private static String validarHorario(String horario) {
        String h = horario == null ? "" : horario.strip();
        if (h.length() > 200) throw new IllegalArgumentException("El horario no puede pasar de 200 caracteres.");
        return h.isEmpty() ? null : h;
    }

    // El teléfono es opcional: dígitos, espacios y + - ( ).
    private static String validarTelefono(String telefono) {
        String t = telefono == null ? "" : telefono.strip();
        if (t.isEmpty()) return null;
        if (t.length() > 30 || !t.matches("[0-9+()\\-\\s]+")) {
            throw new IllegalArgumentException("El teléfono solo puede llevar números, espacios y los signos + - ( ).");
        }
        return t;
    }

    // Los precios son opcionales; si vienen los dos, el mínimo no puede ser mayor al máximo.
    private static void validarPrecios(Integer minimo, Integer maximo) {
        if ((minimo != null && minimo < 0) || (maximo != null && maximo < 0)) {
            throw new IllegalArgumentException("Los precios no pueden ser negativos.");
        }
        if (minimo != null && maximo != null && minimo > maximo) {
            throw new IllegalArgumentException("El precio mínimo no puede ser mayor al máximo.");
        }
    }

    /** Borra una imagen antigua de la carpeta local. Las URL de Cloudinary se ignoran aquí. */
    private void borrarImagenLocal(String ruta) {
        if (ruta == null || !ruta.startsWith(RUTA_LOCAL)) return;
        try {
            Files.deleteIfExists(Paths.get(directorioUploads, "lugares", ruta.substring(RUTA_LOCAL.length())));
        } catch (IOException ignorada) {
            // Un archivo huérfano no debe impedir la operación.
        }
    }

    /** Prepara los datos del lugar para las vistas y la API, incluida la ruta de su foto. */
    private static LugarVista aVista(Lugar l, ResenaRepository.ResumenLugar resumen) {
        var c = l.getCategoria();
        var categoria = new CategoriaVista(c.getId(), c.getNombre(), c.getDescripcion(), c.getTotalLugares());
        int total = resumen == null ? 0 : resumen.getTotal().intValue();
        double promedio = resumen == null || resumen.getPromedio() == null
                ? 0 : Math.round(resumen.getPromedio() * 10.0) / 10.0;
        return new LugarVista(l.getId(), l.getNombre(), categoria, l.getDireccion(), total, promedio,
                l.getDescripcion() == null ? "" : l.getDescripcion(), l.getImagen(),
                l.getHorario(), l.getTelefono(), l.getPrecioMinimo(), l.getPrecioMaximo());
    }
}