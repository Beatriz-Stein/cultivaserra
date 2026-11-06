package br.com.cultivaserra.entity;

import br.com.cultivaserra.enums.StatusPlantioEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "plantios")
public class Plantio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "talhao_id", nullable = false)
    private Talhao talhao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cultura_id", nullable = false)
    private Cultura cultura;

    @Column(nullable = false)
    private LocalDate dataInicio;

    private LocalDate dataPrevisaoColheita;

    private LocalDate dataFim;

    @Column(precision = 12, scale = 2)
    private BigDecimal areaPlantada;

    @Column(precision = 12, scale = 2)
    private BigDecimal produtividade;

    /** Quanto o produtor espera colher: sacas/ha no café, t/ha na banana (adubação de produção do Manual). */
    @Column(precision = 10, scale = 2)
    private BigDecimal produtividadeEsperada;

    @Column(precision = 14, scale = 2)
    private BigDecimal custoEstimado;

    @Column(precision = 14, scale = 2)
    private BigDecimal receitaEstimada;

    @Column(length = 80)
    @Enumerated(EnumType.STRING)
    private StatusPlantioEnum status;

    @Column(columnDefinition = "TEXT")
    private String observacoes;
}
