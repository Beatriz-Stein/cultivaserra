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
@Table(name = "propriedades")
public class Propriedade extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "municipio_id", nullable = false)
    private Municipio municipio;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(length = 255)
    private String localizacao;

    @Column(precision = 12, scale = 2)
    private BigDecimal areaTotal;

    @Column(precision = 12, scale = 2)
    private BigDecimal areaCultivavel;

    @Column(precision = 10, scale = 2)
    private BigDecimal altitude;

    @Column(precision = 10, scale = 2)
    private BigDecimal declividade;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    /** "sugerida:<chave>" ou data URL da foto enviada pelo produtor. */
    @Column(columnDefinition = "MEDIUMTEXT")
    private String foto;
}
