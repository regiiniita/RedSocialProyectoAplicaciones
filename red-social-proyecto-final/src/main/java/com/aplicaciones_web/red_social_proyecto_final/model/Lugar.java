package com.aplicaciones_web.red_social_proyecto_final.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/** Lugar almacenado en la tabla lugares. */
@Entity
@Table(name = "lugares")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Lugar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @ToString.Exclude
    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(nullable = false, length = 255)
    private String direccion;

    @Column(length = 500)
    private String descripcion;

    // Ruta pública de la imagen, por ejemplo /uploads/lugares/<uuid>.png
    @Column(length = 255)
    private String imagen;

    // Identificador de la imagen en Cloudinary; sirve para reemplazarla o borrarla.
    @Column(name = "imagen_public_id", length = 255)
    private String imagenPublicId;

    // Texto libre, por ejemplo "Lun-Vie 8:00-22:00, Sáb-Dom 9:00-23:00".
    @Column(length = 200)
    private String horario;

    @Column(length = 30)
    private String telefono;

    // Rango de precios en pesos por persona; se muestra como "$60-200". Ambos son opcionales.
    @Column(name = "precio_minimo")
    private Integer precioMinimo;

    @Column(name = "precio_maximo")
    private Integer precioMaximo;
}
