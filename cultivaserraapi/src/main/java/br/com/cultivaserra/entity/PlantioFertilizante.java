package br.com.cultivaserra.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "plantios_fertilizantes")
public class PlantioFertilizante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plantio_id", nullable = false)
    private Plantio plantio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fertilizante_id", nullable = false)
    private Fertilizante fertilizante;

    @Column(nullable = false)
    private LocalDate dataAplicacao;

    @Column(precision = 12, scale = 2)
    private BigDecimal quantidade;

    @Column(length = 50)
    private String unidadeMedida;

    @Column(length = 120)
    private String finalidade;

    @Column(columnDefinition = "TEXT")
    private String observacoes;
}
