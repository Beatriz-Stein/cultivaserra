package br.com.cultivaserra.entity;

import br.com.cultivaserra.enums.ExposicaoSolarEnum;
import br.com.cultivaserra.enums.RiscoDeErosaoEnum;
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
@Table(name = "talhoes")
public class Talhao extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "propriedade_id", nullable = false)
    private Propriedade propriedade;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(precision = 12, scale = 2)
    private BigDecimal area;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_solo_id")
    private TipoSolo tipoSolo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_irrigacao_id")
    private TipoIrrigacao tipoIrrigacao;

    @Column(precision = 10, scale = 2)
    private BigDecimal altitude;

    @Column(precision = 10, scale = 2)
    private BigDecimal declividade;

    @Column(length = 120)
    @Enumerated(EnumType.STRING)
    private ExposicaoSolarEnum exposicaoSolar;

    @Column(length = 120)
    @Enumerated(EnumType.STRING)
    private RiscoDeErosaoEnum riscoErosao;

    @Column(columnDefinition = "TEXT")
    private String observacoes;
}
