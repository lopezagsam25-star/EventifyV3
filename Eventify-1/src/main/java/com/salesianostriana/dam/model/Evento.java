package com.salesianostriana.dam.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Evento {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false)
    private String nombre;
    
    @NotNull(message = "La fecha es obligatoria")
    @Future(message = "La fecha debe ser futura")
    @Column(nullable = false)
    private LocalDateTime fecha;
    
    @NotBlank(message = "La ubicación es obligatoria")
    private String ubicacion;
    
    @Min(value = 1, message = "El aforo máximo debe ser al menos 1")
    @Column(nullable = false)
    private int aforoMaximo;
    
    @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor que 0")
    @Column(nullable = false)
    private double precioEntrada;
    
    @ManyToOne
    @JoinColumn(name = "organizador_id")
    private Organizador organizador;
    
    @OneToMany(mappedBy = "evento", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<InscripcionEvento> inscripciones = new ArrayList<>();
    
    // Método para calcular aforo disponible
    public int getAforoDisponible() {
        long confirmadas = inscripciones.stream()
                .filter(i -> i.getEstado() == EstadoInscripcion.CONFIRMADA)
                .count();
        return aforoMaximo - (int) confirmadas;
    }
    
    public boolean hayAforoDisponible() {
        return getAforoDisponible() > 0;
    }
}