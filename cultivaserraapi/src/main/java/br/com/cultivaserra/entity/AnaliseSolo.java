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
@Table(name = "analises_solo")
public class AnaliseSolo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "talhao_id", nullable = false)
    private Talhao talhao;

    @Column(nullable = false)
    private LocalDate dataAnalise;

    @Column(precision = 10, scale = 2)
    private BigDecimal ph;

    @Column(precision = 10, scale = 2)
    private BigDecimal materiaOrganica;

    @Column(precision = 10, scale = 2)
    private BigDecimal nitrogenio;

    @Column(precision = 10, scale = 2)
    private BigDecimal fosforo;

    @Column(precision = 10, scale = 2)
    private BigDecimal potassio;

    @Column(precision = 10, scale = 2)
    private BigDecimal calcio;

    @Column(precision = 10, scale = 2)
    private BigDecimal magnesio;

    @Column(precision = 10, scale = 2)
    private BigDecimal enxofre;

    @Column(precision = 10, scale = 2)
    private BigDecimal aluminio;

    @Column(precision = 10, scale = 2)
    private BigDecimal saturacaoBases;

    @Column(length = 120)
    private String textura;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    @Column(length = 255)
    private String arquivoLaudo;
}
