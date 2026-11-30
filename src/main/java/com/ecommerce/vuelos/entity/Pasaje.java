package com.ecommerce.vuelos.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

// El asiento va como texto, no como relación
@Entity
@Table(name = "pasajes", uniqueConstraints = @UniqueConstraint(name = "uk_pasaje_codigo", columnNames = "codigo_embarque"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pasaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_orden_id", nullable = false)
    private ItemOrden itemOrden;

    @Column(nullable = false, length = 40)
    private String nombre;

    @Column(nullable = false, length = 40)
    private String apellido;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoDocumento tipoDocumento;

    @Column(nullable = false, length = 12)
    private String documento;

    @Column(nullable = false)
    private LocalDate fechaNacimiento;

    // Los bebes viajan a upa: no tienen asiento propio
    @Column(length = 5)
    private String asiento;

    @Column(name = "codigo_embarque", nullable = false, length = 12)
    private String codigoEmbarque;

    // Se completa cuando el pasajero embarca (vista "Validar embarque" del administrador)
    @Column
    private LocalDateTime embarcadoEn;
}
