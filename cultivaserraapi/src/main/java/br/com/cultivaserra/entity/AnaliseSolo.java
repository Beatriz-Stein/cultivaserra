package br.com.cultivaserra.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidade que representa a análise de solo.
 *
 * Autor: Vito Rodrigues Franzosi
 * Data: 2026-04-25
 */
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

    @Column(name = "data_analise", nullable = false)
    private LocalDate dataAnalise;

    // ===== QUÍMICA BÁSICA =====
    @Column(precision = 10, scale = 2)
    private BigDecimal ph;

    @Column(name = "materia_organica", precision = 10, scale = 2)
    private BigDecimal materiaOrganica;

    // ===== MACRONUTRIENTES =====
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

    // ===== ACIDEZ =====
    @Column(precision = 10, scale = 2)
    private BigDecimal aluminio;

    @Column(name = "h_al", precision = 10, scale = 2)
    private BigDecimal hAl;

    // ===== BASES ADICIONAIS =====
    @Column(precision = 10, scale = 2)
    private BigDecimal sodio;

    // ===== AUXILIARES IMPORTANTES =====
    @Column(name = "p_rem", precision = 10, scale = 2)
    private BigDecimal pRem;

    @Column(name = "ctc_total", precision = 10, scale = 2)
    private BigDecimal ctcTotal;

    @Column(name = "ctc_efetiva", precision = 10, scale = 2)
    private BigDecimal ctcEfetiva;

    // ===== CLASSIFICAÇÃO =====
    @Column(length = 120)
    private String textura;

    @Column(length = 20)
    private String profundidade; // Ex: "0-20", "20-40"

    // ===== METADADOS =====
    @Column(columnDefinition = "TEXT")
    private String observacoes;

    @Column(name = "arquivo_laudo", length = 255)
    private String arquivoLaudo;
}