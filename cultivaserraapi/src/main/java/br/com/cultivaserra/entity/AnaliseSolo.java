package br.com.cultivaserra.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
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

    @Column(length = 80)
    private String registro;

    @Column(length = 150)
    private String cliente;

    @Column(length = 150)
    private String propriedade;

    @Column(length = 120)
    private String municipio;

    @Column(precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(name = "referencia_laboratorio", length = 80)
    private String referenciaLaboratorio;

    @Column(name = "referencia_cliente", length = 120)
    private String referenciaCliente;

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

    @Column(name = "soma_bases", precision = 10, scale = 2)
    private BigDecimal somaBases;

    @Column(name = "saturacao_bases", precision = 10, scale = 2)
    private BigDecimal saturacaoBases;

    @Column(name = "saturacao_aluminio", precision = 10, scale = 2)
    private BigDecimal saturacaoAluminio;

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

    @Column(name = "arquivo_pdf_caminho", length = 500)
    private String arquivoPdfCaminho;

    @Column(name = "arquivo_pdf_nome_original", length = 255)
    private String arquivoPdfNomeOriginal;

    @Column(name = "arquivo_pdf_nome_salvo", length = 255)
    private String arquivoPdfNomeSalvo;

    @Column(name = "data_importacao", nullable = false)
    private LocalDateTime dataImportacao;
}
