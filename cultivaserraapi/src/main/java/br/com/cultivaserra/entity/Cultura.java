package br.com.cultivaserra.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
@Table(name = "culturas")
public class Cultura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(length = 180)
    private String nomeCientifico;

    private Integer cicloDias;

    @Column(length = 120)
    private String exigenciaHidrica;

    @Column(length = 120)
    private String exigenciaNutricional;

    @Column(length = 120)
    private String impactoSolo;

    @Column(length = 120)
    private String familiaBotanica;

    @Column(precision = 12, scale = 2)
    private BigDecimal rentabilidadeMedia;

    @Column(columnDefinition = "TEXT")
    private String descricao;
}
