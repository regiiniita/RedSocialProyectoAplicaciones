package com.aplicaciones_web.red_social_proyecto_final.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/** Información del lugar que se muestra en el listado y sus formularios. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LugarVista {
    private long id;
    private String nombre;
    private CategoriaVista categoria;
    private String direccion;
    private int totalResenas;
    private double promedio;
    private String descripcion;
    private String imagen;
    private String horario;
    private String telefono;
    private Integer precioMinimo;
    private Integer precioMaximo;

    /** Permite crear vistas de lugares que no incluyen una foto. */
    public LugarVista(long id, String nombre, CategoriaVista categoria,
                     String direccion, int totalResenas, double promedio,
                     String descripcion) {
        this(id, nombre, categoria, direccion, totalResenas, promedio, descripcion, null);
    }

    /** Vista con foto pero sin datos de contacto (la usan las reseñas). */
    public LugarVista(long id, String nombre, CategoriaVista categoria,
                      String direccion, int totalResenas, double promedio,
                      String descripcion, String imagen) {
        this(id, nombre, categoria, direccion, totalResenas, promedio, descripcion,
                imagen, null, null, null, null);
    }

    /** Rango de precios listo para mostrar ("$60-200"), o null si no se capturó. */
    public String getRangoPrecios() {
        if (precioMinimo == null && precioMaximo == null) return null;
        if (precioMinimo != null && precioMaximo != null) return "$" + precioMinimo + "-" + precioMaximo;
        return precioMinimo != null ? "Desde $" + precioMinimo : "Hasta $" + precioMaximo;
    }
}
