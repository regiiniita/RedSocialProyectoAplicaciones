package Dominio;

import Dominio.Excepciones.ReglaNegocioException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Lugar {

    private Long id;
    private String nombre;
    private Direccion direccion;
    private String descripcion;
    private Categoria categoria;
    private String imagen;
    private String horario;
    private String telefono;
    private RangoPrecios rangoPrecios;
    // Mismos datos que la entidad persistida: precios en pesos por persona (opcionales).
    private Integer precioMinimo;
    private Integer precioMaximo;
    // Identificador de la imagen en Cloudinary; sirve para reemplazarla o borrarla.
    private String imagenPublicId;
    private final List<Resenia> resenias = new ArrayList<>();

    public Lugar() {
    }

    /** Constructor original: se conserva para no romper el código que ya lo usa. */
    public Lugar(Long id, String nombre, Direccion direccion, String descripcion, Categoria categoria,
                 String imagen, String horario, String telefono, RangoPrecios rangoPrecios) {
        this.id = id;
        this.nombre = nombre;
        this.direccion = direccion;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.imagen = imagen;
        this.horario = horario;
        this.telefono = telefono;
        this.rangoPrecios = rangoPrecios;
    }

    /** Constructor completo, con los mismos datos que la entidad persistida. */
    public Lugar(Long id, String nombre, Direccion direccion, String descripcion, Categoria categoria,
                 String imagen, String horario, String telefono, Integer precioMinimo, Integer precioMaximo,
                 String imagenPublicId) {
        this(id, nombre, direccion, descripcion, categoria, imagen, horario, telefono, (RangoPrecios) null);
        this.precioMinimo = precioMinimo;
        this.precioMaximo = precioMaximo;
        this.imagenPublicId = imagenPublicId;
        validarPrecios();
    }

    private void validarPrecios() {
        if ((precioMinimo != null && precioMinimo < 0) || (precioMaximo != null && precioMaximo < 0)) {
            throw new ReglaNegocioException("Los precios no pueden ser negativos.");
        }
        if (precioMinimo != null && precioMaximo != null && precioMinimo > precioMaximo) {
            throw new ReglaNegocioException("El precio mínimo no puede ser mayor al máximo.");
        }
    }

    /** Rango listo para mostrar ("$60-200"), o null si no se capturó. */
    public String getRangoPreciosTexto() {
        if (precioMinimo == null && precioMaximo == null) return null;
        if (precioMinimo != null && precioMaximo != null) return "$" + precioMinimo + "-" + precioMaximo;
        return precioMinimo != null ? "Desde $" + precioMinimo : "Hasta $" + precioMaximo;
    }

    /**
     * Nivel ($, $$, $$$). Si se asignó explícitamente se respeta; si no, se calcula a partir
     * del precio máximo (o mínimo). Devuelve null si no hay ningún dato de precios.
     */
    public RangoPrecios getRangoPrecios() {
        if (rangoPrecios != null) return rangoPrecios;
        Integer referencia = precioMaximo != null ? precioMaximo : precioMinimo;
        if (referencia == null) return null;
        if (referencia < 100) return RangoPrecios.ECONOMICO;
        if (referencia < 250) return RangoPrecios.MODERADO;
        if (referencia < 500) return RangoPrecios.ALTO;
        return RangoPrecios.MUY_ALTO;
    }

    public void setRangoPrecios(RangoPrecios rangoPrecios) { this.rangoPrecios = rangoPrecios; }

    public void agregarResenia(Resenia resenia) {
        if (resenia == null || resenia.getLugar() != this) {
            throw new ReglaNegocioException("La reseña no pertenece a este lugar.");
        }
        for (Resenia existente : resenias) {
            if (existente.getAutor().esMismoUsuario(resenia.getAutor())) {
                throw new ReglaNegocioException("Ya dejaste una reseña en este lugar; edítala en lugar de crear otra.");
            }
        }
        resenias.add(resenia);
    }

    public double getPromedioCalificacion() {
        return resenias.stream()
                .filter(r -> r.getEstado() != EstadoResenia.OCULTA)
                .mapToInt(Resenia::getCalificacion)
                .average()
                .orElse(0.0);
    }

    public List<Resenia> getResenias() { return Collections.unmodifiableList(resenias); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Direccion getDireccion() { return direccion; }
    public void setDireccion(Direccion direccion) { this.direccion = direccion; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public String getHorario() { return horario; }
    public void setHorario(String horario) { this.horario = horario; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public Integer getPrecioMinimo() { return precioMinimo; }
    public void setPrecioMinimo(Integer precioMinimo) { this.precioMinimo = precioMinimo; }
    public Integer getPrecioMaximo() { return precioMaximo; }
    public void setPrecioMaximo(Integer precioMaximo) { this.precioMaximo = precioMaximo; }
    public String getImagenPublicId() { return imagenPublicId; }
    public void setImagenPublicId(String imagenPublicId) { this.imagenPublicId = imagenPublicId; }
}