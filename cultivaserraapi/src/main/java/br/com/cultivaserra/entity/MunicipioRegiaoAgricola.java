package br.com.cultivaserra.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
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
@Table(name = "municipio_regiao_agricola")
public class MunicipioRegiaoAgricola extends BaseTimeEntity {

    @EmbeddedId
    private MunicipioRegiaoAgricolaId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("municipioId")
    @JoinColumn(name = "municipio_id", nullable = false)
    private Municipio municipio;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("regiaoAgricolaId")
    @JoinColumn(name = "regiao_agricola_id", nullable = false)
    private RegiaoAgricola regiaoAgricola;

    @Column(nullable = false)
    private Boolean ativo;
}
