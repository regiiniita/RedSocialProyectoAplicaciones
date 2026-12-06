package com.aplicaciones_web.red_social_proyecto_final.model;
import Dominio.Excepciones.ReglaNegocioException;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "seguimientos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SeguimientoUsuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seguidor_id", nullable = false)
    private CuentaUsuario seguidor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seguido_id", nullable = false)
    private CuentaUsuario seguido;

    @Column(name = "fecha_seguimiento", nullable = false)
    private LocalDateTime fechaSeguimiento = LocalDateTime.now();

    /** Crea el seguimiento validando la regla: un usuario no puede seguirse a sí mismo. */
    public SeguimientoUsuario(CuentaUsuario seguidor, CuentaUsuario seguido) {
        validarRelacion(seguidor, seguido);
        this.seguidor = seguidor;
        this.seguido = seguido;
    }

    public void setSeguidor(CuentaUsuario seguidor) {
        validarRelacion(seguidor, this.seguido);
        this.seguidor = seguidor;
    }

    public void setSeguido(CuentaUsuario seguido) {
        validarRelacion(this.seguidor, seguido);
        this.seguido = seguido;
    }

    private static void validarRelacion(CuentaUsuario seguidor, CuentaUsuario seguido) {
        if (seguidor == null || seguido == null) {
            return; // al asignar uno por uno, el otro puede seguir vacío
        }
        boolean mismo = seguidor == seguido
                || (seguidor.getId() != null && seguidor.getId().equals(seguido.getId()));
        if (mismo) {
            throw new ReglaNegocioException("Un usuario no puede seguirse a si mismo");
        }
    }
}
